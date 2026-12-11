package it.bacchetta.spell;

import net.minecraft.particle.DefaultParticleType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Formatting;
import org.joml.Vector3f;

public enum Spell {
    // ---------- incantesimi lanciati (proiettili) ----------
    EXPELLIARMUS("Expelliarmus", "Disarma il bersaglio", true, 20, 0xFF2A1A, 0xFFC060, Formatting.RED, ParticleTypes.CRIT),
    STUPEFY("Stupeficium", "Stordisce e rallenta", true, 30, 0xE01030, 0x5A0010, Formatting.DARK_RED, ParticleTypes.CRIMSON_SPORE),
    WINGARDIUM_LEVIOSA("Wingardium Leviosa", "Fa levitare il bersaglio", true, 25, 0x80D8FF, 0xFFFFFF, Formatting.AQUA, ParticleTypes.END_ROD),
    LEVICORPUS("Levicorpus", "Solleva di colpo il bersaglio in aria", true, 40, 0xC89BFF, 0xFFFFFF, Formatting.LIGHT_PURPLE, ParticleTypes.WITCH),
    PETRIFICUS_TOTALUS("Petrificus Totalus", "Pietrifica: il bersaglio non si muove", true, 40, 0xA8B8C8, 0x506070, Formatting.GRAY, ParticleTypes.POOF),
    IMPEDIMENTA("Impedimenta", "Rallenta molto il bersaglio", true, 25, 0x7FA8FF, 0x2040A0, Formatting.BLUE, ParticleTypes.CLOUD),
    INCARCEROUS("Incarceramus", "Lega il bersaglio con delle corde", true, 40, 0xC8A060, 0x604020, Formatting.GOLD, ParticleTypes.ASH),
    FLIPENDO("Flipendo", "Ribalta e sbalza via", true, 20, 0x7CFFB0, 0xFFFFFF, Formatting.GREEN, ParticleTypes.CLOUD),
    DEPULSO("Depulso", "Respinge con grande forza", true, 25, 0xFFF080, 0xFF9020, Formatting.YELLOW, ParticleTypes.FIREWORK),
    RICTUSEMPRA("Rictusempra", "Fa il solletico, confonde", true, 20, 0xFF8CE0, 0xFFE0F6, Formatting.LIGHT_PURPLE, ParticleTypes.NOTE),
    SILENCIO("Silencio", "Rende muta una creatura", true, 30, 0x9090A0, 0x303040, Formatting.DARK_GRAY, ParticleTypes.SMOKE),
    OBLIVIATE("Oblivion", "Cancella la memoria: la creatura dimentica chi attaccava", true, 60, 0xE0F0FF, 0x80A0C0, Formatting.WHITE, ParticleTypes.POOF),
    INCENDIO("Incendio", "Appicca il fuoco", true, 30, 0xFF8C00, 0xFFF060, Formatting.GOLD, ParticleTypes.FLAME),
    AGUAMENTI("Aguamenti", "Crea acqua e spegne il fuoco", true, 20, 0x40A0FF, 0xD0F0FF, Formatting.BLUE, ParticleTypes.SPLASH),
    GLACIUS("Glacius", "Congela creature, acqua e lava", true, 40, 0xC0F0FF, 0x60B0FF, Formatting.AQUA, ParticleTypes.SNOWFLAKE),
    CONFRINGO("Confringo", "Esplosione infuocata", true, 80, 0xFF5000, 0xFFD000, Formatting.RED, ParticleTypes.LAVA),
    BOMBARDA("Bombarda", "Grande esplosione", true, 100, 0xFFB060, 0xFFFFFF, Formatting.GOLD, ParticleTypes.FIREWORK),
    REDUCTO("Reducto", "Distrugge il blocco colpito", true, 30, 0x80C0FF, 0xFFFFFF, Formatting.BLUE, ParticleTypes.ELECTRIC_SPARK),
    DIFFINDO("Diffindo", "Taglia foglie, vetro, lana e piante", true, 20, 0xFFFFA0, 0xC0C080, Formatting.YELLOW, ParticleTypes.ENCHANTED_HIT),
    ALOHOMORA("Alohomora", "Apre porte, botole e cancelli (anche di ferro)", true, 15, 0xFFE070, 0xFFFFFF, Formatting.YELLOW, ParticleTypes.WAX_OFF),
    COLLOPORTUS("Colloportus", "Chiude porte, botole e cancelli", true, 15, 0x806040, 0x402010, Formatting.GOLD, ParticleTypes.WAX_ON),
    SECTUMSEMPRA("Sectumsempra", "Ferite profonde che continuano a sanguinare", true, 60, 0xB00000, 0x300000, Formatting.DARK_RED, ParticleTypes.DAMAGE_INDICATOR),
    CRUCIO("Crucio", "Dolore continuo e paralizzante", true, 80, 0xC000FF, 0xFF2040, Formatting.DARK_PURPLE, ParticleTypes.WITCH),
    AVADA_KEDAVRA("Avada Kedavra", "Uccide all'istante (i boss subiscono solo danni)", true, 200, 0x20FF40, 0x005010, Formatting.GREEN, ParticleTypes.SOUL),
    TABULA_MORTEM("Tabula Mortem", "Scrive i nomi dei mostri vicini sulla Tavola della Morte", true, 160, 0x2A2030, 0x8040C0, Formatting.DARK_PURPLE, ParticleTypes.SOUL_FIRE_FLAME),

    // ---------- incantesimi su se stessi ----------
    LUMOS("Lumos", "Luce: visione notturna", false, 20, 0xFFFFD8, 0xFFE080, Formatting.YELLOW, ParticleTypes.END_ROD),
    NOX("Nox", "Spegne Lumos", false, 10, 0x404060, 0x101020, Formatting.DARK_GRAY, ParticleTypes.SMOKE),
    PROTEGO("Protego", "Scudo magico protettivo", false, 200, 0xC0D8FF, 0x4A80FF, Formatting.WHITE, ParticleTypes.GLOW),
    EPISKEY("Episkey", "Cura le ferite", false, 100, 0xFF80A0, 0xFFFFFF, Formatting.LIGHT_PURPLE, ParticleTypes.HEART),
    ACCIO("Accio", "Richiama a te oggetti e sfere di esperienza vicini", false, 40, 0xA0FFA0, 0x40C040, Formatting.GREEN, ParticleTypes.PORTAL),
    ASCENDIO("Ascendio", "Ti spinge in alto", false, 60, 0xFFFFFF, 0x80D8FF, Formatting.AQUA, ParticleTypes.CLOUD),
    REPARO("Reparo", "Ripara l'oggetto nell'altra mano (o l'armatura)", false, 100, 0xFFE0A0, 0xFFFFFF, Formatting.GOLD, ParticleTypes.WAX_OFF),
    FINITE_INCANTATEM("Finite Incantatem", "Annulla gli effetti negativi su di te", false, 60, 0xFFFFFF, 0xC0C0C0, Formatting.WHITE, ParticleTypes.ENCHANT),
    EXPECTO_PATRONUM("Expecto Patronum", "Un'onda d'argento respinge i mostri", false, 300, 0xE8F4FF, 0x9FC8FF, Formatting.AQUA, ParticleTypes.END_ROD);

    public final String displayName;
    public final String description;
    public final boolean projectile;
    public final int cooldown;
    public final Vector3f color1;
    public final Vector3f color2;
    public final Formatting textColor;
    public final DefaultParticleType spark;

    Spell(String displayName, String description, boolean projectile, int cooldown, int rgb1, int rgb2,
          Formatting textColor, DefaultParticleType spark) {
        this.displayName = displayName;
        this.description = description;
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

    public long bit() {
        return 1L << ordinal();
    }
}
