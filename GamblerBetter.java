package com.gamblerbetter;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import java.util.*;

public class GamblerBetter implements ClientModInitializer {
    public static Config cfg;
    public static Tracker tracker;
    static String pending = null;   // /pay awaiting confirmation
    static boolean bypass = false;  // lets our own confirmed command through

    static void msg(String s) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.sendSystemMessage(Component.literal("[GB] " + s));
    }

    @Override
    public void onInitializeClient() {
        cfg = Config.load();
        tracker = new Tracker(cfg);

        // 1) Read chat
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) tracker.onChat(message.getString());
        });

        // 2) Guard outgoing /pay
        ClientSendMessageEvents.ALLOW_COMMAND.register(command -> {
            if (bypass) { bypass = false; return true; }
            String[] p = command.trim().split("\\s+");
            if (p.length < 3 || !p[0].equalsIgnoreCase("pay")) return true;
            double amt;
            try { amt = Tracker.parseAmount(p[2]); } catch (Exception e) { return true; }

            if (cfg.lossLimit > 0 && tracker.sessionNet() <= -cfg.lossLimit) {
                msg("Loss limit hit (" + Tracker.fmt(cfg.lossLimit) + "). /pay blocked. Use /gb reset to start a new session.");
                return false;
            }
            long now = System.currentTimeMillis();
            if (cfg.cooldownMs > 0 && now - tracker.lastPay < cfg.cooldownMs) {
                msg("Slow down. Cooldown active.");
                return false;
            }
            if (amt >= cfg.confirmAbove) {
                pending = command;
                msg("Large pay: " + p[1] + " <- " + Tracker.fmt(amt) + ". Type /gb yes to send, /gb no to cancel.");
                return false;
            }
            tracker.lastPay = now;
            return true;
        });

        // 3) Commands
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, ctx) -> dispatcher.register(
            ClientCommands.literal("gb")
                .then(ClientCommands.literal("yes").executes(c -> {
                    if (pending == null) { msg("Nothing pending."); return 0; }
                    String cmd = pending; pending = null; bypass = true; tracker.lastPay = System.currentTimeMillis();
                    Minecraft.getInstance().player.connection.sendCommand(cmd);
                    return 1; }))
                .then(ClientCommands.literal("no").executes(c -> { pending = null; msg("Cancelled."); return 1; }))
                .then(ClientCommands.literal("stats").executes(c -> {
                    msg("Session: " + Tracker.fmt(tracker.sessionNet()) + " (in " + Tracker.fmt(tracker.sessionIn)
                        + " / out " + Tracker.fmt(tracker.sessionOut) + ") streak " + tracker.streak);
                    msg("All-time net: " + Tracker.fmt(tracker.data.allTimeNet));
                    return 1; }))
                .then(ClientCommands.literal("top").executes(c -> {
                    List<Map.Entry<String, Double>> l = new ArrayList<>(tracker.data.ledger.entrySet());
                    l.sort(Map.Entry.comparingByValue());
                    msg("Biggest losses to / wins from players:");
                    for (int i = 0; i < Math.min(5, l.size()); i++) msg(l.get(i).getKey() + ": " + Tracker.fmt(l.get(i).getValue()));
                    int n = l.size();
                    msg("Top winners:");
                    for (int i = n - 1; i >= Math.max(0, n - 5); i--) msg(l.get(i).getKey() + ": " + Tracker.fmt(l.get(i).getValue()));
                    return 1; }))
                .then(ClientCommands.literal("reset").executes(c -> { tracker.resetSession(); msg("Session reset."); return 1; }))
                .then(ClientCommands.literal("export").executes(c -> {
                    try { msg("Saved " + tracker.exportCsv()); } catch (Exception e) { msg("Export failed: " + e.getMessage()); }
                    return 1; }))
                .then(ClientCommands.literal("limit").then(ClientCommands.argument("amount", DoubleArgumentType.doubleArg(0))
                    .executes(c -> { cfg.lossLimit = DoubleArgumentType.getDouble(c, "amount"); cfg.save();
                        msg("Loss limit: " + (cfg.lossLimit == 0 ? "off" : Tracker.fmt(cfg.lossLimit))); return 1; })))
                .then(ClientCommands.literal("confirm").then(ClientCommands.argument("amount", DoubleArgumentType.doubleArg(0))
                    .executes(c -> { cfg.confirmAbove = DoubleArgumentType.getDouble(c, "amount"); cfg.save();
                        msg("Confirm above: " + Tracker.fmt(cfg.confirmAbove)); return 1; })))
                .then(ClientCommands.literal("hud").executes(c -> { cfg.hud = !cfg.hud; cfg.save(); msg("HUD " + (cfg.hud ? "on" : "off")); return 1; }))
                .then(ClientCommands.literal("reload").executes(c -> { cfg = Config.load(); tracker.compile(); msg("Config reloaded."); return 1; }))
        ));

        // 4) HUD
        HudElementRegistry.attachElementAfter(VanillaHudElements.CHAT,
            Identifier.fromNamespaceAndPath("gamblerbetter", "hud"), (graphics, tickCounter) -> {
                if (!cfg.hud) return;
                Minecraft mc = Minecraft.getInstance();
                double net = tracker.sessionNet();
                int color = net >= 0 ? 0xFF55FF55 : 0xFFFF5555;
                String limit = cfg.lossLimit > 0 ? "  limit " + Tracker.fmt(Math.max(0, cfg.lossLimit + net)) + " left" : "";
                graphics.drawString(mc.font, "Session " + Tracker.fmt(net) + "  streak " + tracker.streak + limit, cfg.hudX, cfg.hudY, color);
                graphics.drawString(mc.font, "In " + Tracker.fmt(tracker.sessionIn) + "  Out " + Tracker.fmt(tracker.sessionOut)
                    + "  All-time " + Tracker.fmt(tracker.data.allTimeNet), cfg.hudX, cfg.hudY + 10, 0xFFAAAAAA);
            });
    }
}
