package com.donutgambler;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.network.chat.Component;

public class DonutGambler implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Tracker.recompile();
        Feed.recompile();
        ClientReceiveMessageEvents.GAME.register(DonutGambler::onGame);
        ChatHook.init();
        Hud.init();
        Aura.init();
        Cmds.init();
    }

    private static void onGame(Component message, boolean overlay) {
        if (overlay) return;
        Tracker.onGameMessage(message, overlay);
        Feed.onMessage(message.getString(), false);
    }
}
