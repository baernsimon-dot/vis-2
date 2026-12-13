package dev.pvpvisuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class VisualsConfig {
    public static VisualsConfig INSTANCE = new VisualsConfig();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public enum CrosshairStyle {
        CROSS("Kreuz"), CROSS_DOT("Kreuz + Punkt"), DOT("Punkt"), CIRCLE("Kreis"), N("N-Logo");
        public final String label;
        CrosshairStyle(String l) { label = l; }
    }

    public enum JumpShape {
        N("Blaues N"), CIRCLE("Kreis");
        public final String label;
        JumpShape(String l) { label = l; }
    }

    public enum ParticleChoice {
        DUST("Farbiger Staub (Farbe einstellbar)", "dust"),
        CRIT("Crit", "crit"),
        ENCHANTED_HIT("Verzauberter Treffer", "enchanted_hit"),
        HEART("Herzen", "heart"),
        TOTEM("Totem", "totem_of_undying"),
        FLAME("Flamme", "flame"),
        SOUL_FIRE("Seelenfeuer", "soul_fire_flame"),
        END_ROD("End Rod", "end_rod"),
        ELECTRIC("Elektrisch", "electric_spark"),
        GLOW("Glühen", "glow"),
        SNOWFLAKE("Schnee", "snowflake"),
        HAPPY("Grüne Funken", "happy_villager");
        public final String label, id;
        ParticleChoice(String l, String i) { label = l; id = i; }
    }

    public enum SoundChoice {
        NONE("Kein Sound", null),
        XP("XP-Orb", "minecraft:entity.experience_orb.pickup"),
        ARROW("Pfeil-Treffer", "minecraft:entity.arrow.hit_player"),
        CRIT("Crit", "minecraft:entity.player.attack.crit"),
        LEVELUP("Level-Up", "minecraft:entity.player.levelup"),
        BELL("Glocke", "minecraft:block.bell.use");
        public final String label, id;
        SoundChoice(String l, String i) { label = l; id = i; }
    }

    public boolean masterEnabled = true;
    public int cornerRadius = 6;

    // Crosshair
    public boolean crosshairEnabled = true;
    public CrosshairStyle crosshairStyle = CrosshairStyle.CROSS;
    public int crosshairSize = 5, crosshairGap = 3, crosshairThickness = 1, crosshairAlpha = 100, crosshairGapExpand = 4;
    public int crosshairColor = 0xFFFFFF, crosshairEnemyColor = 0xFF3B3B;
    public boolean crosshairOutline = true, crosshairDynamic = true;

    // Target HUD
    public boolean targetHudEnabled = true, targetHudHead = true, targetHudCrosshair = true, targetHudDynamicColor = true, targetHudDistance = true;
    public int targetHudSeconds = 5, targetHudOffsetX = 40, targetHudOffsetY = 30, targetHudBgAlpha = 55;
    public int targetHudBgColor = 0x101018, targetHudBarColor = 0xFF4D6D;

    // Hit-Effekte
    public boolean hitEnabled = true;
    public ParticleChoice hitParticle = ParticleChoice.DUST;
    public int hitColor = 0xFF2A55, hitCount = 12, hitSpeed = 30, hitScale = 12;
    public SoundChoice hitSound = SoundChoice.XP;
    public int hitVolume = 60, hitPitch = 120;

    // Combo
    public boolean comboEnabled = true, comboResetOnHurt = true;
    public int comboSeconds = 3, comboOffsetY = 40, comboColor = 0xFFD166;

    // Damage-Flash + Low-Health
    public boolean flashEnabled = true, lowHealthEnabled = true;
    public int flashColor = 0xFF0000, flashAlpha = 35;
    public int lowHealthHearts = 4, lowHealthColor = 0xFF0000, lowHealthAlpha = 55, vignetteSize = 25;

    // Jump Circle
    public boolean jumpEnabled = true;
    public JumpShape jumpShape = JumpShape.N;
    public ParticleChoice jumpParticle = ParticleChoice.DUST;
    public int jumpShapeColor = 0x2D7BFF, jumpRadius = 20, jumpScale = 10;

    // Trail
    public boolean trailEnabled = false, trailOnlyGround = true;
    public ParticleChoice trailParticle = ParticleChoice.DUST;
    public int trailColor = 0x00E5FF, trailDensity = 2, trailScale = 10;

    // World Particles
    public boolean worldEnabled = false;
    public ParticleChoice worldParticle = ParticleChoice.END_ROD;
    public int worldColor = 0xFFFFFF, worldDensity = 3, worldRadius = 14, worldScale = 10;

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("pvpvisuals.json");
    }

    public static void load() {
        try {
            Path p = path();
            if (Files.exists(p)) {
                try (Reader r = Files.newBufferedReader(p)) {
                    VisualsConfig c = GSON.fromJson(r, VisualsConfig.class);
                    if (c != null) INSTANCE = c;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        save();
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(path())) {
            GSON.toJson(INSTANCE, w);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
