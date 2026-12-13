package dev.pvpvisuals;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.function.Consumer;
import java.util.function.Function;

import dev.pvpvisuals.VisualsConfig.CrosshairStyle;
import dev.pvpvisuals.VisualsConfig.JumpShape;
import dev.pvpvisuals.VisualsConfig.ParticleChoice;
import dev.pvpvisuals.VisualsConfig.SoundChoice;

public final class ConfigScreen {
    private ConfigScreen() {}

    private static ConfigEntryBuilder eb;
    private static ConfigCategory cat;

    public static Screen build(Screen parent) {
        VisualsConfig c = VisualsConfig.INSTANCE;
        ConfigBuilder b = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.literal("PvP Visuals"))
                .setSavingRunnable(VisualsConfig::save);
        eb = b.entryBuilder();

        cat = b.getOrCreateCategory(Text.literal("Allgemein"));
        bool("Alle Visuals an/aus", c.masterEnabled, true, v -> c.masterEnabled = v);
        slider("Rundung der HUD-Elemente", c.cornerRadius, 6, 0, 10, v -> c.cornerRadius = v);

        cat = b.getOrCreateCategory(Text.literal("Fadenkreuz"));
        bool("Eigenes Fadenkreuz", c.crosshairEnabled, true, v -> c.crosshairEnabled = v);
        choice("Stil", CrosshairStyle.class, c.crosshairStyle, CrosshairStyle.CROSS, v -> c.crosshairStyle = v, e -> e.label);
        slider("Größe", c.crosshairSize, 5, 1, 20, v -> c.crosshairSize = v);
        slider("Lücke in der Mitte", c.crosshairGap, 3, 0, 15, v -> c.crosshairGap = v);
        slider("Dicke", c.crosshairThickness, 1, 1, 5, v -> c.crosshairThickness = v);
        slider("Deckkraft %", c.crosshairAlpha, 100, 10, 100, v -> c.crosshairAlpha = v);
        color("Farbe", c.crosshairColor, 0xFFFFFF, v -> c.crosshairColor = v);
        color("Farbe auf Gegner", c.crosshairEnemyColor, 0xFF3B3B, v -> c.crosshairEnemyColor = v);
        bool("Schwarzer Rand", c.crosshairOutline, true, v -> c.crosshairOutline = v);
        bool("Dynamische Lücke (Attack-Cooldown)", c.crosshairDynamic, true, v -> c.crosshairDynamic = v);
        slider("Lücken-Erweiterung", c.crosshairGapExpand, 4, 0, 10, v -> c.crosshairGapExpand = v);

        cat = b.getOrCreateCategory(Text.literal("Target HUD"));
        bool("Target HUD", c.targetHudEnabled, true, v -> c.targetHudEnabled = v);
        bool("Spieler-Skin anzeigen", c.targetHudHead, true, v -> c.targetHudHead = v);
        bool("Auch Ziel unter dem Fadenkreuz anzeigen", c.targetHudCrosshair, true, v -> c.targetHudCrosshair = v);
        slider("Anzeigedauer nach Treffer (Sek.)", c.targetHudSeconds, 5, 1, 15, v -> c.targetHudSeconds = v);
        slider("Position X (zur Bildmitte)", c.targetHudOffsetX, 40, -400, 400, v -> c.targetHudOffsetX = v);
        slider("Position Y (zur Bildmitte)", c.targetHudOffsetY, 30, -300, 300, v -> c.targetHudOffsetY = v);
        slider("Hintergrund-Deckkraft %", c.targetHudBgAlpha, 55, 0, 100, v -> c.targetHudBgAlpha = v);
        color("Hintergrundfarbe", c.targetHudBgColor, 0x101018, v -> c.targetHudBgColor = v);
        color("Akzent-/Balkenfarbe", c.targetHudBarColor, 0xFF4D6D, v -> c.targetHudBarColor = v);
        bool("Balken grün→rot nach Leben", c.targetHudDynamicColor, true, v -> c.targetHudDynamicColor = v);
        bool("Distanz anzeigen", c.targetHudDistance, true, v -> c.targetHudDistance = v);

        cat = b.getOrCreateCategory(Text.literal("Hit-Effekte"));
        bool("Hit-Effekte", c.hitEnabled, true, v -> c.hitEnabled = v);
        choice("Partikel", ParticleChoice.class, c.hitParticle, ParticleChoice.DUST, v -> c.hitParticle = v, e -> e.label);
        color("Partikel-Farbe (nur Staub)", c.hitColor, 0xFF2A55, v -> c.hitColor = v);
        slider("Anzahl", c.hitCount, 12, 0, 40, v -> c.hitCount = v);
        slider("Geschwindigkeit", c.hitSpeed, 30, 0, 100, v -> c.hitSpeed = v);
        slider("Größe (Staub, x0.1)", c.hitScale, 12, 3, 40, v -> c.hitScale = v);
        choice("Hit-Sound", SoundChoice.class, c.hitSound, SoundChoice.XP, v -> c.hitSound = v, e -> e.label);
        slider("Lautstärke %", c.hitVolume, 60, 0, 100, v -> c.hitVolume = v);
        slider("Tonhöhe %", c.hitPitch, 120, 50, 200, v -> c.hitPitch = v);

        cat = b.getOrCreateCategory(Text.literal("Combo"));
        bool("Combo-Anzeige", c.comboEnabled, true, v -> c.comboEnabled = v);
        slider("Combo läuft ab nach (Sek.)", c.comboSeconds, 3, 1, 6, v -> c.comboSeconds = v);
        slider("Position Y (zur Bildmitte)", c.comboOffsetY, 40, -100, 200, v -> c.comboOffsetY = v);
        color("Farbe", c.comboColor, 0xFFD166, v -> c.comboColor = v);
        bool("Reset, wenn man selbst getroffen wird", c.comboResetOnHurt, true, v -> c.comboResetOnHurt = v);

        cat = b.getOrCreateCategory(Text.literal("Damage / Low HP"));
        bool("Damage-Flash", c.flashEnabled, true, v -> c.flashEnabled = v);
        color("Flash-Farbe", c.flashColor, 0xFF0000, v -> c.flashColor = v);
        slider("Flash-Stärke %", c.flashAlpha, 35, 0, 80, v -> c.flashAlpha = v);
        bool("Low-HP-Vignette", c.lowHealthEnabled, true, v -> c.lowHealthEnabled = v);
        slider("Ab Herzen", c.lowHealthHearts, 4, 1, 10, v -> c.lowHealthHearts = v);
        color("Vignette-Farbe", c.lowHealthColor, 0xFF0000, v -> c.lowHealthColor = v);
        slider("Vignette-Stärke %", c.lowHealthAlpha, 55, 0, 90, v -> c.lowHealthAlpha = v);
        slider("Vignette-Größe %", c.vignetteSize, 25, 5, 40, v -> c.vignetteSize = v);

        cat = b.getOrCreateCategory(Text.literal("Jump Circle"));
        bool("Jump Circle", c.jumpEnabled, true, v -> c.jumpEnabled = v);
        choice("Form", JumpShape.class, c.jumpShape, JumpShape.N, v -> c.jumpShape = v, e -> e.label);
        choice("Partikel", ParticleChoice.class, c.jumpParticle, ParticleChoice.DUST, v -> c.jumpParticle = v, e -> e.label);
        color("Farbe (nur Staub)", c.jumpShapeColor, 0x2D7BFF, v -> c.jumpShapeColor = v);
        slider("Größe (x0.1 Blöcke)", c.jumpRadius, 20, 10, 50, v -> c.jumpRadius = v);
        slider("Größe (Staub, x0.1)", c.jumpScale, 10, 3, 40, v -> c.jumpScale = v);

        cat = b.getOrCreateCategory(Text.literal("Trail"));
        bool("Trail beim Laufen", c.trailEnabled, false, v -> c.trailEnabled = v);
        bool("Nur am Boden", c.trailOnlyGround, true, v -> c.trailOnlyGround = v);
        choice("Partikel", ParticleChoice.class, c.trailParticle, ParticleChoice.DUST, v -> c.trailParticle = v, e -> e.label);
        color("Farbe (nur Staub)", c.trailColor, 0x00E5FF, v -> c.trailColor = v);
        slider("Dichte", c.trailDensity, 2, 1, 6, v -> c.trailDensity = v);
        slider("Größe (Staub, x0.1)", c.trailScale, 10, 3, 40, v -> c.trailScale = v);

        cat = b.getOrCreateCategory(Text.literal("World Particles"));
        bool("World Particles", c.worldEnabled, false, v -> c.worldEnabled = v);
        choice("Partikel", ParticleChoice.class, c.worldParticle, ParticleChoice.END_ROD, v -> c.worldParticle = v, e -> e.label);
        color("Farbe (nur Staub)", c.worldColor, 0xFFFFFF, v -> c.worldColor = v);
        slider("Dichte pro Tick", c.worldDensity, 3, 1, 10, v -> c.worldDensity = v);
        slider("Radius (Blöcke)", c.worldRadius, 14, 4, 32, v -> c.worldRadius = v);
        slider("Größe (Staub, x0.1)", c.worldScale, 10, 3, 40, v -> c.worldScale = v);

        return b.build();
    }

    private static void bool(String label, boolean cur, boolean def, Consumer<Boolean> set) {
        cat.addEntry(eb.startBooleanToggle(Text.literal(label), cur).setDefaultValue(def).setSaveConsumer(set).build());
    }

    private static void slider(String label, int cur, int def, int min, int max, Consumer<Integer> set) {
        cat.addEntry(eb.startIntSlider(Text.literal(label), cur, min, max).setDefaultValue(def).setSaveConsumer(set).build());
    }

    private static void color(String label, int cur, int def, Consumer<Integer> set) {
        cat.addEntry(eb.startColorField(Text.literal(label), cur & 0xFFFFFF).setDefaultValue(def).setSaveConsumer(set).build());
    }

    private static <E extends Enum<E>> void choice(String label, Class<E> cls, E cur, E def,
                                                    Consumer<E> set, Function<E, String> name) {
        cat.addEntry(eb.startEnumSelector(Text.literal(label), cls, cur)
                .setDefaultValue(def)
                .setSaveConsumer(set)
                .setEnumNameProvider(e -> Text.literal(name.apply(cls.cast(e))))
                .build());
    }
}
