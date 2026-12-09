package com.mcstudio.weaponspirit.util;

import net.minecraftforge.fml.loading.FMLEnvironment;

import java.util.Locale;

/**
 * 文本语言层：**按玩家使用的 Minecraft 语言**取中文或英文。
 *
 * <p>判定顺序：</p>
 * <ol>
 *   <li>当前线程有没有"正在为某个玩家产出文本"的上下文（{@link #push}）——服务端用玩家的客户端语言；</li>
 *   <li>客户端线程：直接用客户端的语言设置；</li>
 *   <li>都没有：中文（原行为）。</li>
 * </ol>
 *
 * <p>语言规则：语言码以 {@code zh} 开头（zh_cn / zh_tw / zh_hk）→ 中文，其余一律英文。</p>
 */
public final class WsText {

    public enum Lang {
        ZH,
        EN
    }

    /** 服务端"当前玩家"的语言上下文（线程局部，避免多线程串味）。 */
    private static final ThreadLocal<Lang> CONTEXT = new ThreadLocal<>();

    private WsText() {
    }

    /** 把语言码（如 {@code zh_cn} / {@code en_us}）转成语言枚举。 */
    public static Lang ofCode(String code) {
        if (code == null || code.isEmpty()) {
            return Lang.EN;
        }
        return code.toLowerCase(Locale.ROOT).startsWith("zh") ? Lang.ZH : Lang.EN;
    }

    /** 玩家语言偏好存在这里的 PlayerPersisted 里，死亡/重进都不会丢。 */
    private static final String PREF_KEY = "ws_lang";

    /**
     * 玩家使用的语言。
     *
     * <p><b>不能用 {@code ServerPlayer#getLanguage()} 当唯一依据</b>：死亡重生会换一个新的
     * {@link net.minecraft.server.level.ServerPlayer} 实例，它的 language 字段回到默认的
     * {@code en_us}，中文玩家会在重生后被切成英文（用户报的“偶尔自动切语言，尤其是死亡后”）。</p>
     *
     * <p>所以以客户端主动上报并存进 PlayerPersisted 的值为准；只有从来没上报过（第一次进服）
     * 才退回 {@code getLanguage()}，并立刻记下来。</p>
     */
    public static Lang of(net.minecraft.world.entity.player.Player player) {
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            String stored = storedCode(player);
            if (stored != null) {
                return ofCode(stored);
            }
            String live = serverPlayer.getLanguage();
            if (live != null && !live.isEmpty()) {
                rememberLanguage(player, live);
            }
            return ofCode(live);
        }
        return current();
    }

    /** 客户端把语言码报上来（进服 / 改语言后），存进 PlayerPersisted。 */
    public static void rememberLanguage(net.minecraft.world.entity.player.Player player, String code) {
        if (player == null || code == null || code.isEmpty() || code.length() > 16) {
            return;
        }
        LifeHelper.prefs(player).putString(PREF_KEY, code.toLowerCase(Locale.ROOT));
    }

    /** 已记住的语言码，没有则 null。 */
    public static String storedCode(net.minecraft.world.entity.player.Player player) {
        if (player == null) {
            return null;
        }
        var bag = LifeHelper.prefs(player);
        return bag.contains(PREF_KEY) ? bag.getString(PREF_KEY) : null;
    }

    /**
     * 设置线程上下文（不配对弹出）：用于“方法一开始就知道该用哪种语言”的场景，
     * 由服务端 tick 结束时统一清空。
     */
    public static void setContext(net.minecraft.world.entity.player.Player player) {
        CONTEXT.set(of(player));
    }

    public static void setContext(net.minecraft.commands.CommandSourceStack source) {
        if (source.getEntity() instanceof net.minecraft.world.entity.player.Player player) {
            CONTEXT.set(of(player));
        }
    }

    /** tick 结束清空，避免上下文串到别的玩家身上。 */
    public static void clearContext() {
        CONTEXT.remove();
    }

    /** 进入一段"为这个玩家产文本"的代码，务必配对 {@link #pop()}（或用 try-with-resources）。 */
    public static void push(Lang lang) {
        CONTEXT.set(lang);
    }

    public static void pop() {
        CONTEXT.remove();
    }

    public static Scope with(net.minecraft.world.entity.player.Player player) {
        Lang previous = CONTEXT.get();
        CONTEXT.set(of(player));
        return new Scope(previous);
    }

    /** 自动关闭的上下文作用域。 */
    public static final class Scope implements AutoCloseable {
        private final Lang previous;

        private Scope(Lang previous) {
            this.previous = previous;
        }

        @Override
        public void close() {
            if (previous == null) {
                CONTEXT.remove();
            } else {
                CONTEXT.set(previous);
            }
        }
    }

    /** 当前应使用的语言。 */
    public static Lang current() {
        Lang context = CONTEXT.get();
        if (context != null) {
            return context;
        }
        // 单测环境里 FMLEnvironment.dist 是 null，这里必须容错（否则类初始化就炸）
        try {
            if (FMLEnvironment.dist != null && FMLEnvironment.dist.isClient()) {
                return WsTextClient.clientLang();
            }
        } catch (Throwable ignored) {
            // 非 Forge 运行环境（单元测试）：退回中文
        }
        return Lang.ZH;
    }

    /** 按 id 取当前语言的文本，并用 {@code args} 套 {@link String#format}。 */
    public static String get(String id, Object... args) {
        return get(current(), id, args);
    }

    public static String get(Lang lang, String id, Object... args) {
        if (id == null || id.isEmpty()) {
            return "";
        }
        String[] row = WsTextData.find(id);
        if (row == null) {
            // 漏翻/写错 id 时把 id 显出来，方便定位，而不是静默变成空白
            return "[" + id + "]";
        }
        String text = lang == Lang.EN ? row[2] : row[1];
        if (text == null || text.isEmpty()) {
            text = row[1];
        }
        return args.length == 0 ? text : String.format(Locale.ROOT, text, args);
    }

    /** 调试用：总共收录多少条。 */
    public static int size() {
        return WsTextData.size();
    }
}
