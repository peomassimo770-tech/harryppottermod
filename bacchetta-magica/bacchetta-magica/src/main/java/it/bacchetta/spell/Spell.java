package it.bacchetta.spell;

import net.minecraft.particle.DefaultParticleType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Formatting;
import org.joml.Vector3f;

public enum Spell {
    //       id         proiettile cooldown colore1   colore2   testo               scintille
    EXARMO ("exarmo",  true,  20,  0xFF2A1A, 0xFFC060, Formatting.RED,      ParticleTypes.CRIT),
    TORPOR ("torpor",  true,  30,  0xE01030, 0x5A0010, Formatting.DARK_RED, ParticleTypes.CRIMSON_SPORE),
    ASCENDO("ascendo", true,  25,  0x80D8FF, 0xFFFFFF, Formatting.AQUA,     ParticleTypes.END_ROD),
    IGNIVO ("ignivo",  true,  30,  0xFF8C00, 0xFFF060, Formatting.GOLD,     ParticleTypes.FLAME),
    FULMEN ("fulmen",  true,  80,  0x9AA0FF, 0xF2F2FF, Formatting.BLUE,     ParticleTypes.ELECTRIC_SPARK),
    LUMEN  ("lumen",   false, 40,  0xFFFFD8, 0xFFE080, Formatting.YELLOW,   ParticleTypes.END_ROD),
    EGIDA  ("egida",   false, 200, 0xC0D8FF, 0x4A80FF, Formatting.WHITE,    ParticleTypes.GLOW);

    public final String id;
    public final boolean projectile;
    public final int cooldown;
    public final Vector3f color1;
    public final Vector3f color2;
    public final Formatting textColor;
    public final DefaultParticleType spark;

    Spell(String id, boolean projectile, int cooldown, int rgb1, int rgb2, Formatting textColor, DefaultParticleType spark) {
        this.id = id;
        this.projectile = projectile;
        this.cooldown = cooldown;
        this.color1 = rgb(rgb1);
        this.color2 = rgb(rgb2);
        this.textColor = textColor;
        this.spark = spark;
    }

    private static Vector3f rgb(int c) {
        return new Vector3f(((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f, (c & 255) / 255f);
    }

    public static Spell byIndex(int i) {
        Spell[] v = values();
        return v[Math.floorMod(i, v.length)];
    }

    public Spell next() {
        return byIndex(ordinal() + 1);
    }

    public String translationKey() {
        return "spell.bacchetta." + id;
    }
}
