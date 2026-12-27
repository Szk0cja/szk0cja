package pl.szkocja;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class SzkocjaClient implements ClientModInitializer {
    private static boolean openMenu = false;

    @Override
    public void onInitializeClient() {
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.szkocja.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "Szk0cja Kosmetyki"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) openMenu = true;
            if (openMenu && mc.screen == null) {
                openMenu = false;
                mc.setScreen(new MenuScreen());
            }
            Auras.tick(mc);
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(
                literal("szk0cja")
                        .then(literal("clickgui").executes(ctx -> {
                            openMenu = true;
                            return 1;
                        }))
                        .then(literal("bind").then(argument("klawisz", StringArgumentType.word()).executes(ctx -> {
                            String name = StringArgumentType.getString(ctx, "klawisz").toLowerCase();
                            if (name.equals("rshift")) name = "right.shift";
                            try {
                                open.setKey(InputConstants.getKey("key.keyboard." + name));
                                KeyMapping.resetMapping();
                                Minecraft.getInstance().options.save();
                                ctx.getSource().sendFeedback(Component.literal("Nowy klawisz: " + name));
                            } catch (IllegalArgumentException e) {
                                ctx.getSource().sendError(Component.literal("Nie znam klawisza: " + name));
                            }
                            return 1;
                        })))));
    }
}
