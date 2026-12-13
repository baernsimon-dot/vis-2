package dev.pvpvisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public final class TargetHud {
    private TargetHud() {}

    private static LivingEntity shown;
    private static float displayed;

    private static LivingEntity pick(MinecraftClient mc, VisualsConfig c) {
        long now = System.currentTimeMillis();
        LivingEntity t = HitEffects.lastTarget;
        if (t != null && now - HitEffects.lastTargetTime < c.targetHudSeconds * 1000L
                && t.isAlive() && !t.isRemoved() && mc.player.distanceTo(t) < 64) return t;
        if (c.targetHudCrosshair && mc.targetedEntity instanceof LivingEntity le) return le;
        return null;
    }

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        VisualsConfig c = VisualsConfig.INSTANCE;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!c.masterEnabled || !c.targetHudEnabled || mc.player == null || mc.options.hudHidden) return;

        LivingEntity t = pick(mc, c);
        if (t == null) { shown = null; return; }
        if (t != shown) { shown = t; displayed = t.getHealth(); }

        float max = Math.max(1f, t.getMaxHealth());
        float hp = Math.max(0f, t.getHealth());
        displayed += (hp - displayed) * 0.15f;
        float pct = Math.max(0f, Math.min(1f, displayed / max));

        boolean head = c.targetHudHead && t instanceof PlayerEntity;
        int pad = 6, headSize = 32;
        int w = head ? 160 : 128, h = head ? 44 : 38;
        int x = ctx.getScaledWindowWidth() / 2 + c.targetHudOffsetX;
        int y = ctx.getScaledWindowHeight() / 2 + c.targetHudOffsetY;
        int bgA = Math.max(0, Math.min(255, c.targetHudBgAlpha * 255 / 100));
        int r = c.cornerRadius;

        int barRgb = c.targetHudBarColor;
        if (c.targetHudDynamicColor) {
            int rr = (int) (255 * (1f - pct)), gg = (int) (255 * pct);
            barRgb = (Math.min(255, rr * 2) << 16) | (Math.min(255, gg * 2) << 8) | 0x30;
        }

        // Panel (rund)
        RenderUtil.roundRect(ctx, x, y, w, h, r, (bgA << 24) | (c.targetHudBgColor & 0xFFFFFF));

        int tx = x + pad;
        if (head) {
            ClientPlayNetworkHandler nh = mc.getNetworkHandler();
            PlayerListEntry entry = nh != null ? nh.getPlayerListEntry(t.getUuid()) : null;
            if (entry != null) {
                PlayerSkinDrawer.draw(ctx, entry.getSkinTextures(), x + pad, y + (h - headSize) / 2, headSize);
            }
            tx = x + pad + headSize + 6;
        }

        String name = t.getName().getString();
        if (name.length() > 14) name = name.substring(0, 14);
        int top = head ? y + 7 : y + 5;
        ctx.drawText(mc.textRenderer, name, tx, top, 0xFFFFFFFF, true);

        if (c.targetHudDistance) {
            String d = String.format("%.1fm", mc.player.distanceTo(t));
            ctx.drawText(mc.textRenderer, d, x + w - pad - mc.textRenderer.getWidth(d), top, 0xFFB0B0B0, true);
        }

        int bx = tx, by = top + 12, bw = x + w - pad - tx, bh = 7;
        RenderUtil.roundRect(ctx, bx, by, bw, bh, 3, 0xAA000000);
        int fill = Math.round(bw * pct);
        if (fill > 0) RenderUtil.roundRect(ctx, bx, by, Math.max(fill, 4), bh, 3, 0xFF000000 | barRgb);

        String txt = String.format("%.1f / %.1f", hp, max);
        float abs = t.getAbsorptionAmount();
        if (abs > 0) txt += String.format("  +%.1f", abs);
        ctx.drawText(mc.textRenderer, txt, tx, by + 10, 0xFFE0E0E0, false);
    }
}
