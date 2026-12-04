package com.donutgambler;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;

/** Client-side particle auras. Only you see them; nothing is sent to the server. */
public final class Aura {
    /** Set by Tracker on a win: how many burst particles are still to spawn. */
    public static int burst;

    private static int tick;

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(Aura::onTick);
    }

    private static void onTick(Minecraft mc) {
        LocalPlayer p = mc.player;
        ClientLevel lvl = mc.level;
        if (p == null || lvl == null || mc.isPaused()) return;

        tick++;
        Cfg c = Cfg.INSTANCE;

        if (c.aura) shape(c, p, lvl);

        if (burst > 0) {
            for (int i = 0; i < 3 && burst > 0; i++, burst--) {
                double a = Math.random() * Math.PI * 2;
                lvl.addParticle(ParticleTypes.TOTEM_OF_UNDYING,
                        p.getX(), p.getY() + 1.0, p.getZ(),
                        Math.cos(a) * 0.25, 0.2 + Math.random() * 0.2, Math.sin(a) * 0.25);
            }
        }
    }

    private static void shape(Cfg c, LocalPlayer p, ClientLevel lvl) {
        SimpleParticleType type = (c.auraReactive && c.sessionNet < 0)
                ? ParticleTypes.SOUL_FIRE_FLAME
                : Opt.particle(c.auraParticle);
        double rs = new double[]{0.6, 0.9, 1.3}[Opt.clamp(c.auraSize, 3)];
        double x = p.getX(), y = p.getY(), z = p.getZ();
        double bh = p.getBbHeight();
        double t = tick * 0.15;

        switch (c.auraShape) {
            case 0 -> { // Ring: two sparks circling while rising
                double rise = (tick % 40) / 40.0 * bh;
                for (int i = 0; i < 2; i++) {
                    double a = t * 2 + i * Math.PI;
                    lvl.addParticle(type, x + Math.cos(a) * rs, y + rise, z + Math.sin(a) * rs, 0, 0.01, 0);
                }
            }
            case 1 -> { // Spiral: three-strand helix
                for (int i = 0; i < 3; i++) {
                    double f = ((tick + i * 10) % 30) / 30.0;
                    double a = tick * 0.5 + i * 2.09;
                    lvl.addParticle(type, x + Math.cos(a) * rs, y + f * bh * 1.2, z + Math.sin(a) * rs, 0, 0, 0);
                }
            }
            case 2 -> { // Halo above the head
                for (int i = 0; i < 3; i++) {
                    double a = t * 2 + i * 2.09;
                    double r = 0.35 * rs + 0.15;
                    lvl.addParticle(type, x + Math.cos(a) * r, y + bh + 0.3, z + Math.sin(a) * r, 0, 0, 0);
                }
            }
            case 3 -> { // Orbit: three orbs at different heights and speeds
                for (int i = 0; i < 3; i++) {
                    double a = t * (1.5 + i * 0.5) + i * 2.1;
                    double hy = bh * (0.25 + 0.35 * i);
                    lvl.addParticle(type, x + Math.cos(a) * rs, y + hy, z + Math.sin(a) * rs, 0, 0, 0);
                }
            }
            case 4 -> { // Tornado: cone that widens upward
                for (int i = 0; i < 3; i++) {
                    double f = ((tick * 2 + i * 13) % 40) / 40.0;
                    double r = rs * (0.3 + f);
                    double a = tick * 0.6 + i * 2.1;
                    lvl.addParticle(type, x + Math.cos(a) * r, y + f * bh * 1.3, z + Math.sin(a) * r, 0, 0.02, 0);
                }
            }
            case 5 -> { // Wings behind your back, flapping
                double yaw = Math.toRadians(p.getYRot());
                double bx = Math.sin(yaw), bz = -Math.cos(yaw);   // backwards
                double sx = -Math.cos(yaw), sz = -Math.sin(yaw);  // sideways
                double flap = 0.85 + 0.15 * Math.sin(tick * 0.25);
                for (int side = -1; side <= 1; side += 2) {
                    for (int k = 0; k < 2; k++) {
                        double u = Math.random();
                        double lat = side * (0.25 + u * 1.1 * rs) * flap;
                        double up = 1.0 + Math.sin(u * Math.PI) * 0.6 - u * 0.25;
                        double back = 0.3 + u * 0.2;
                        lvl.addParticle(type,
                                x + bx * back + sx * lat,
                                y + up * bh / 1.8,
                                z + bz * back + sz * lat,
                                0, 0, 0);
                    }
                }
            }
            case 6 -> { // Rain falling from above your head
                for (int i = 0; i < 3; i++) {
                    double a = Math.random() * Math.PI * 2;
                    double r = Math.random() * rs * 1.2;
                    lvl.addParticle(type, x + Math.cos(a) * r, y + bh + 1.5, z + Math.sin(a) * r, 0, -0.2, 0);
                }
            }
            default -> { // Fountain from your feet
                for (int i = 0; i < 2; i++) {
                    double a = Math.random() * Math.PI * 2;
                    lvl.addParticle(type, x, y + 0.1, z, Math.cos(a) * 0.1 * rs, 0.25, Math.sin(a) * 0.1 * rs);
                }
            }
        }
    }

    private Aura() {}
}
