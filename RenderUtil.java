package dev.pvpvisuals;

import net.minecraft.client.gui.DrawContext;

public final class RenderUtil {
    private RenderUtil() {}

    /** Gefülltes Rechteck mit abgerundeten Ecken (Radius r in Pixeln). */
    public static void roundRect(DrawContext ctx, int x, int y, int w, int h, int r, int argb) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) { ctx.fill(x, y, x + w, y + h, argb); return; }
        for (int i = 0; i < h; i++) {
            int inset = 0;
            if (i < r) inset = cornerInset(r, r - i - 0.5);
            else if (i >= h - r) inset = cornerInset(r, i - (h - r) + 0.5);
            ctx.fill(x + inset, y + i, x + w - inset, y + i + 1, argb);
        }
    }

    private static int cornerInset(int r, double dy) {
        double dx = Math.sqrt(Math.max(0, r * (double) r - dy * dy));
        return (int) Math.round(r - dx);
    }
}
