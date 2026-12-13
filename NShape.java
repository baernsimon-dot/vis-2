package dev.pvpvisuals;

import java.util.ArrayList;
import java.util.List;

/** Punkte eines "N" in lokalen Koordinaten (u = rechts, v = oben), jeweils von -1 bis 1. */
public final class NShape {
    private NShape() {}

    public static List<double[]> points(int perSegment) {
        List<double[]> l = new ArrayList<>();
        for (int i = 0; i <= perSegment; i++) {
            double s = i / (double) perSegment;
            l.add(new double[]{-0.6, -1 + 2 * s});          // linker Strich
            l.add(new double[]{0.6, -1 + 2 * s});           // rechter Strich
            l.add(new double[]{-0.6 + 1.2 * s, 1 - 2 * s}); // Diagonale von oben links nach unten rechts
        }
        return l;
    }
}
