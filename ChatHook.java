package com.donutgambler;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

/**
 * Feeds player chat into the on-screen chat feed (it is NOT used for gambling stats).
 * If the build ever fails in this file, delete this file and the ChatHook.init() line in DonutGambler.java.
 */
public final class ChatHook {
    public static void init() {
        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, receptionTimestamp) ->
                Feed.onMessage(message.getString(), true));
    }

    private ChatHook() {}
}
