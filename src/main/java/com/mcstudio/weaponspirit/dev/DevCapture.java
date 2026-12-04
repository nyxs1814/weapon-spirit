package com.mcstudio.weaponspirit.dev;

import com.mcstudio.weaponspirit.LifeEnchant;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 开发者自动截图器（仅客户端、仅在使用 {@code -Dvessel.capture=true} 启动时启用）。
 *
 * 目的：不依赖工坊探针，也能让「写代码的人」看到自己的画面。
 * 配合 {@link DevScenario} 的服务端布景，会自动跑一条
 * 「给武器 → 万杀 → 面板 → 八种大招（四性格 × 近战/远程）」的流程。
 *
 * **第 4 期改法**：截图不再靠固定 tick 猜时间。客户端进世界比服务端登录事件慢 100 tick 左右，
 * 按固定 tick 拍会全部错位（第一版重做就拍成了一堆“上一个性格”的画面）。
 * 现在由 {@link #markCast()} 在**大招真正开始的那一刻**排期，稳定拍到「本次大招」的 0.4s / 1.3s / 3s。
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, value = Dist.CLIENT)
public final class DevCapture {

    /** 是否启用（由启动参数或环境变量打开）。 */
    public static final boolean ENABLED =
            "true".equalsIgnoreCase(System.getProperty("vessel.capture", "false"));

    /** 面板两帧（固定 tick，此时还没有大招）。 */
    private static final int[] PANEL_TICKS = {80, 112};

    /** 每次大招之后要拍的时间点（tick，相对施法瞬间）。 */
    private static final int[] CAST_OFFSETS = {8, 26, 60};

    private static final List<Integer> PANEL_LIST = new ArrayList<>();
    /** 待拍：{captureAtElapsed, 名字编号} */
    private static final List<int[]> PENDING = new ArrayList<>();
    private static int elapsed;
    private static boolean armed;
    private static int shots;
    private static int castIndex;
    private static int quitAt = -1;

    /** 所有帧拍完后自动退出（否则 runClient 会一直挂着）。可用 -Dvessel.captureQuit=false 关掉。 */
    private static final boolean AUTO_QUIT =
            !"false".equalsIgnoreCase(System.getProperty("vessel.captureQuit", "true"));

    private DevCapture() {
    }

    /** 由大招客户端特效在“这次大招开始”的那一刻调用（每次大招三次）。 */
    public static void markCast() {
        if (!ENABLED) {
            return;
        }
        castIndex++;
        int index = castIndex;
        for (int offset : CAST_OFFSETS) {
            PENDING.add(new int[]{elapsed + offset, index * 1000 + offset});
        }
        LifeEnchant.LOGGER.info("[weapon_spirit] dev: capture armed for cast #{} at elapsed {}", index, elapsed);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (!ENABLED || event.phase != TickEvent.Phase.END) {
            return;
        }
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            armed = false;
            elapsed = 0;
            return;
        }
        if (!armed) {
            armed = true;
            elapsed = 0;
            // 自动截图要求游戏不停跑：窗口失焦时原版会暂停整个单人游戏，帧就停在第一帧了
            mc.options.pauseOnLostFocus = false;
            for (int t : PANEL_TICKS) {
                PANEL_LIST.add(t);
            }
            LifeEnchant.LOGGER.info("[weapon_spirit] 自动截图已启用：面板 {} 帧 + 每次大招 {} 帧",
                    PANEL_LIST.size(), CAST_OFFSETS.length);
        }
        elapsed++;

        if (quitAt > 0 && elapsed >= quitAt) {
            quitAt = -1;
            LifeEnchant.LOGGER.info("[weapon_spirit] 自动截图完毕（{} 张），关闭客户端", shots);
            mc.stop();
            return;
        }

        // 面板帧：保留界面；拍完立刻关掉，避免挡住后面的特效
        if (!PANEL_LIST.isEmpty() && elapsed >= PANEL_LIST.get(0)) {
            int tickPoint = PANEL_LIST.remove(0);
            grab(mc, String.format("panel-%03d", tickPoint));
            if (PANEL_LIST.isEmpty() && mc.screen != null) {
                mc.setScreen(null);
            }
        }

        // 大招帧：到点就拍（逆序删，避免边遍历边改）
        for (int i = PENDING.size() - 1; i >= 0; i--) {
            int[] pending = PENDING.get(i);
            if (elapsed < pending[0]) {
                continue;
            }
            PENDING.remove(i);
            if (mc.screen != null) {
                mc.setScreen(null);
            }
            grab(mc, String.format("cast-%04d", pending[1]));
        }

        if (AUTO_QUIT && quitAt < 0 && PANEL_LIST.isEmpty() && PENDING.isEmpty() && castIndex >= 8) {
            quitAt = elapsed + 60; // 留 3 秒给 Screenshot 的异步写盘
        }
    }

    /**
     * 把当前帧存成 PNG。
     * 注意别自己 glGetTexImage —— 那读到的是「当前绑定的贴图」，会得到一张材质图集。
     * 用原版 Screenshot.grab(游戏目录, 名字, 帧缓冲, 回调)，和 F2 完全同一条路径。
     *
     * 坑：1.20.1 的这个重载**不会自动补 `.png`**，名字给什么就是什么（第一版拍出来一堆无后缀文件）。
     * 所以这里自己带上扩展名，并且它会把文件放进 `<dir>/screenshots/` 下。
     */
    private static void grab(net.minecraft.client.Minecraft mc, String name) {
        try {
            File dir = new File("captures");
            if (!dir.exists() && !dir.mkdirs()) {
                LifeEnchant.LOGGER.warn("[weapon_spirit] 无法创建 captures 目录");
            }
            String fileName = name.endsWith(".png") ? name : name + ".png";
            net.minecraft.client.Screenshot.grab(dir, fileName, mc.getMainRenderTarget(),
                    component -> LifeEnchant.LOGGER.info("[weapon_spirit] 截图回调：{}", component.getString()));
            shots++;
            LifeEnchant.LOGGER.info("[weapon_spirit] 截图 {} → {}.png（screen={}）", shots, name,
                    mc.screen == null ? "无" : mc.screen.getClass().getSimpleName());
        } catch (Throwable throwable) {
            LifeEnchant.LOGGER.error("[weapon_spirit] 自动截图失败", throwable);
        }
    }
}
