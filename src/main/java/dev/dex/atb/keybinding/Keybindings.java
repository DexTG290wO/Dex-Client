package dev.dex.atb.keybinding;

import com.mojang.blaze3d.platform.InputConstants;
import dev.dex.atb.DexAtb;
import dev.dex.atb.config.ConfigManager;
import dev.dex.atb.gui.DexGui;
import dev.dex.atb.logging.DexLogger;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/** Keybindings for Dex ATB: Right Shift opens the GUI and H toggles the HUD. */
public final class Keybindings {
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(DexAtb.MOD_ID, "main"));

    public static KeyMapping openGui;
    public static KeyMapping toggleHud;

    private Keybindings() {
    }

    public static void register() {
        openGui = new KeyMapping("key.dex_atb.open_gui", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY);
        toggleHud = new KeyMapping("key.dex_atb.toggle_hud", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_H, CATEGORY);

        KeyBindingHelper.registerKeyBinding(openGui);
        KeyBindingHelper.registerKeyBinding(toggleHud);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.consumeClick()) {
                DexGui.toggle();
            }
            while (toggleHud.consumeClick()) {
                var hud = ConfigManager.get().hud;
                hud.visible = !hud.visible;
                ConfigManager.save();
                DexLogger.info("HUD visibility set to %s", hud.visible);
            }
        });

        DexLogger.info("Keybindings registered (Right-Shift=GUI, H=HUD).");
    }
}
