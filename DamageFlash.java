package dev.pvpvisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.network.ClientPlayerEntity;

public final class DamageFlash {
    private DamageFlash() {}

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        VisualsConfig c = VisualsConfig.INSTANCE;
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (!c.masterEnabled || p == null || mc.options.hudHidden) return;

        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();

        if (c.flashEnabled && p.hurtTime > 0) {
            float prog = Math.min(1f, p.hurtTime / 10f);
            int a = (int) (c.flashAlpha * 255 / 100f * prog);
            if (a > 0) ctx.fill(0, 0, w, h, (a << 24) | (c.flashColor & 0xFFFFFF));
        }

        if (c.lowHealthEnabled && p.isAlive() && (p.getHealth() + p.getAbsorptionAmount()) <= c.lowHealthHearts * 2f) {
            double pulse = 0.65 + 0.35 * Math.sin(System.currentTimeMillis() / 220.0);
            float maxA = (float) (c.lowHealthAlpha * 255 / 100f * pulse);
            int edge = Math.max(4, Math.min(w, h) * c.vignetteSize / 100);
            int n = 16;
            int step = Math.max(1, edge / n);
            int rgb = c.lowHealthColor & 0xFFFFFF;
            for (int i = 0; i < n; i++) {
                float f = 1f - i / (float) n;
                int a = (int) (maxA * f * f);
                if (a <= 0) continue;
                int col = (a << 24) | rgb;
                ctx.fill(0, i * step, w, (i + 1) * step, col);              // oben
                ctx.fill(0, h - (i + 1) * step, w, h - i * step, col);      // unten
                ctx.fill(i * step, 0, (i + 1) * step, h, col);              // links
                ctx.fill(w - (i + 1) * step, 0, w - i * step, h, col);      // rechts
            }
        }
    }
}
