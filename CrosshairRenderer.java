package dev.pvpvisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.ArrayList;
import java.util.List;

public final class CrosshairRenderer {
    private CrosshairRenderer() {}

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        VisualsConfig c = VisualsConfig.INSTANCE;
        MinecraftClient mc = MinecraftClient.getInstance();
        PlayerEntity p = mc.player;
        if (p == null || !mc.options.getPerspective().isFirstPerson()) return;

        int cx = ctx.getScaledWindowWidth() / 2;
        int cy = ctx.getScaledWindowHeight() / 2;
        boolean enemy = mc.targetedEntity instanceof LivingEntity;
        int a = Math.max(0, Math.min(255, c.crosshairAlpha * 255 / 100));
        int col = (a << 24) | ((enemy ? c.crosshairEnemyColor : c.crosshairColor) & 0xFFFFFF);
        int outCol = a << 24;

        int gap = c.crosshairGap;
        if (c.crosshairDynamic) {
            float prog = p.getAttackCooldownProgress(0.5f);
            gap += Math.round((1f - prog) * c.crosshairGapExpand);
        }
        int t = Math.max(1, c.crosshairThickness);
        int s = Math.max(1, c.crosshairSize);
        int h = t / 2;

        List<int[]> rects = new ArrayList<>();
        switch (c.crosshairStyle) {
            case CROSS, CROSS_DOT -> {
                rects.add(new int[]{cx - h, cy - gap - s, cx - h + t, cy - gap});      // oben
                rects.add(new int[]{cx - h, cy + gap, cx - h + t, cy + gap + s});      // unten
                rects.add(new int[]{cx - gap - s, cy - h, cx - gap, cy - h + t});      // links
                rects.add(new int[]{cx + gap, cy - h, cx + gap + s, cy - h + t});      // rechts
                if (c.crosshairStyle == VisualsConfig.CrosshairStyle.CROSS_DOT)
                    rects.add(new int[]{cx - h, cy - h, cx - h + t, cy - h + t});
            }
            case N -> {
                int H = Math.max(7, s * 2 + 1);
                int Wd = Math.max(5, Math.round(H * 0.75f));
                int x0 = cx - Wd / 2, y0 = cy - H / 2;
                rects.add(new int[]{x0, y0, x0 + t, y0 + H});
                rects.add(new int[]{x0 + Wd - t, y0, x0 + Wd, y0 + H});
                for (int i = 0; i < H; i++) {
                    int dx = Math.round(i * (Wd - t) / (float) (H - 1));
                    rects.add(new int[]{x0 + dx, y0 + i, x0 + dx + t, y0 + i + 1});
                }
            }
            case DOT -> rects.add(new int[]{cx - h - 1, cy - h - 1, cx - h + t + 1, cy - h + t + 1});
            case CIRCLE -> {
                int r = gap + s;
                int steps = Math.max(24, r * 8);
                for (int i = 0; i < steps; i++) {
                    double ang = 2 * Math.PI * i / steps;
                    int x = cx + (int) Math.round(Math.cos(ang) * r) - h;
                    int y = cy + (int) Math.round(Math.sin(ang) * r) - h;
                    rects.add(new int[]{x, y, x + t, y + t});
                }
            }
        }
        if (c.crosshairOutline) {
            for (int[] r : rects) ctx.fill(r[0] - 1, r[1] - 1, r[2] + 1, r[3] + 1, outCol);
        }
        for (int[] r : rects) ctx.fill(r[0], r[1], r[2], r[3], col);
    }
}
