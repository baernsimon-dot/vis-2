package dev.pvpvisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public final class ComboHud {
    private ComboHud() {}

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        VisualsConfig c = VisualsConfig.INSTANCE;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!c.masterEnabled || !c.comboEnabled || mc.player == null || mc.options.hudHidden) return;

        long left = c.comboSeconds * 1000L - (System.currentTimeMillis() - HitEffects.lastHitTime);
        if (HitEffects.combo < 2 || left <= 0) return;

        float fade = Math.min(1f, left / 400f);
        int a = Math.max(8, (int) (255 * fade));
        String txt = "x" + HitEffects.combo + " Combo";
        int tw = mc.textRenderer.getWidth(txt);
        int bw = tw + 14, bh = 16;
        int bx = ctx.getScaledWindowWidth() / 2 - bw / 2;
        int by = ctx.getScaledWindowHeight() / 2 + c.comboOffsetY - 4;

        RenderUtil.roundRect(ctx, bx, by, bw, bh, Math.min(c.cornerRadius, bh / 2), ((int) (a * 0.55f) << 24) | 0x101018);
        ctx.drawText(mc.textRenderer, txt, bx + 7, by + 4, (a << 24) | (c.comboColor & 0xFFFFFF), true);
    }
}
