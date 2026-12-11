package it.bacchetta.client;

import it.bacchetta.BacchettaMod;
import it.bacchetta.item.WandItem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.EmptyEntityRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

public class BacchettaClient implements ClientModInitializer {
    public static KeyBinding MENU_KEY;

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(BacchettaMod.SPELL, EmptyEntityRenderer::new);

        MENU_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bacchetta.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.bacchetta"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (MENU_KEY.wasPressed()) {
                if (client.player == null) return;
                if (client.player.getMainHandStack().getItem() instanceof WandItem) {
                    client.setScreen(new SpellMenuScreen());
                } else {
                    client.player.sendMessage(Text.literal("Tieni la bacchetta nella mano principale per aprire il menu")
                            .formatted(Formatting.GRAY), true);
                }
            }
        });
    }
}
