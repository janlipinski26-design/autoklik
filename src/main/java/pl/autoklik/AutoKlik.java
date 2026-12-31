package pl.autoklik;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

public class AutoKlik implements ClientModInitializer {
    // Ustawienia (20 tickow = 1 sekunda)
    private static final int CLICKS = 28;
    private static final int CLICK_DELAY = 48;               // 2,4 s miedzy kliknieciami
    private static final int PAUSE = (3 * 60 + 10) * 20;     // 3 min 10 s

    private boolean enabled = false;
    private int clicksDone = 0;
    private int wait = 0;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                ResourceLocation.fromNamespaceAndPath("autoklik", "main"));

        KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.autoklik.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) {
                enabled = !enabled;
                clicksDone = 0;
                wait = 0;
                message(client, enabled ? "AutoKlik: WLACZONY" : "AutoKlik: WYLACZONY");
            }
            if (enabled) tick(client);
        });

        // Po wyjsciu ze swiata/serwera mod sie wylacza
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> enabled = false);
    }

    private void tick(Minecraft client) {
        if (client.player == null) return;

        if (wait > 0) {
            wait--;
            return;
        }

        // Przy otwartym ekwipunku, czacie lub menu nie klikamy
        if (client.screen != null || client.getOverlay() != null) return;

        KeyMapping.click(KeyBindingHelper.getBoundKeyOf(client.options.keyAttack));
        clicksDone++;

        if (clicksDone >= CLICKS) {
            clicksDone = 0;
            wait = PAUSE;
            message(client, "AutoKlik: przerwa 3:10");
        } else {
            wait = CLICK_DELAY;
        }
    }

    private static void message(Minecraft client, String text) {
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal(text), true);
        }
    }
}
