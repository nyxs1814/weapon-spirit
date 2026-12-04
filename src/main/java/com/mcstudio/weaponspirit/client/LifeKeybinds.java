package com.mcstudio.weaponspirit.client;

import com.mcstudio.weaponspirit.LifeEnchant;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/**
 * 大招按键：默认 R，可在「选项 → 控制 → 按键绑定」里随便改（分类：生命附魔）。
 * Shift + 右键仍然保留作后备触发方式。
 */
@Mod.EventBusSubscriber(modid = LifeEnchant.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class LifeKeybinds {

    public static final String CATEGORY = "key.categories.weapon_spirit";
    public static final KeyMapping ULTIMATE = new KeyMapping(
            "key.weapon_spirit.ultimate", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);
    /** 千杀后的弓箭连发开关（默认关）。 */
    public static final KeyMapping RAPID_FIRE = new KeyMapping(
            "key.weapon_spirit.rapid_fire", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);

    /** 打开词条面板（主手拿着器灵武器时）。 */
    public static final KeyMapping PANEL = new KeyMapping(
            "key.weapon_spirit.panel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, CATEGORY);

    private LifeKeybinds() {
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(ULTIMATE);
        event.register(RAPID_FIRE);
        event.register(PANEL);
    }
}
