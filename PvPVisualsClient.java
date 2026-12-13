package dev.pvpvisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.util.Identifier;

public class PvPVisualsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        VisualsConfig.load();
        HitEffects.init();
        ParticleVisuals.init();

        // Eigenes Fadenkreuz ersetzt das Vanilla-Fadenkreuz (wenn aktiv)
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, previous -> (ctx, tick) -> {
            VisualsConfig c = VisualsConfig.INSTANCE;
            if (c.masterEnabled && c.crosshairEnabled) CrosshairRenderer.render(ctx, tick);
            else previous.render(ctx, tick);
        });

        HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS,
                Identifier.of("pvpvisuals", "damage_flash"), DamageFlash::render);
        HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS,
                Identifier.of("pvpvisuals", "target_hud"), TargetHud::render);
        HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS,
                Identifier.of("pvpvisuals", "combo_hud"), ComboHud::render);
    }
}
