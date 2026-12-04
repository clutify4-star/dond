package com.donutgambler;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;

/** The choices shown in the menu. */
public final class Opt {
    public static final String[] AURA_SHAPES = {"Ring", "Spiral", "Halo", "Orbit", "Tornado", "Wings", "Rain", "Fountain"};

    public static final String[] PARTICLES = {
            "End Rod", "Soul Fire", "Flame", "Enchant", "Hearts", "Notes", "Happy",
            "Witch", "Portal", "Snow", "Glow", "Sparks", "Crit", "Totem"
    };

    public static final String[] SKY = {"Off", "Glow", "Aurora", "Rainbow", "Pulse", "Stars", "Sunset", "Swing"};

    public static final String[] COLOR_NAMES = {"Purple", "Cyan", "Pink", "Gold", "Green", "Red", "Blue", "White"};
    public static final int[] COLORS = {0x7B2CFF, 0x00E5FF, 0xFF3EA5, 0xFFC107, 0x00E676, 0xFF3B3B, 0x3D7BFF, 0xFFFFFF};

    public static final String[] LEVELS = {"Low", "Medium", "High"};
    public static final String[] CORNERS = {"Top-left", "Top-right", "Bottom-left", "Bottom-right"};

    public static SimpleParticleType particle(int i) {
        return switch (Math.floorMod(i, PARTICLES.length)) {
            case 0 -> ParticleTypes.END_ROD;
            case 1 -> ParticleTypes.SOUL_FIRE_FLAME;
            case 2 -> ParticleTypes.FLAME;
            case 3 -> ParticleTypes.ENCHANT;
            case 4 -> ParticleTypes.HEART;
            case 5 -> ParticleTypes.NOTE;
            case 6 -> ParticleTypes.HAPPY_VILLAGER;
            case 7 -> ParticleTypes.WITCH;
            case 8 -> ParticleTypes.PORTAL;
            case 9 -> ParticleTypes.SNOWFLAKE;
            case 10 -> ParticleTypes.GLOW;
            case 11 -> ParticleTypes.ELECTRIC_SPARK;
            case 12 -> ParticleTypes.CRIT;
            default -> ParticleTypes.TOTEM_OF_UNDYING;
        };
    }

    public static int clamp(int v, int len) {
        return Math.max(0, Math.min(len - 1, v));
    }

    private Opt() {}
}
