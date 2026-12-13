package dev.pvpvisuals;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class ParticleVisuals {
    private ParticleVisuals() {}

    private static final int RING_LIFE = 10;
    private static final class Ring { Vec3d pos; int age; float yaw; }
    private static final List<Ring> rings = new ArrayList<>();
    private static boolean wasOnGround = true;
    private static int lastHurt = 0;

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(ParticleVisuals::tick);
    }

    private static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        VisualsConfig c = VisualsConfig.INSTANCE;
        if (p == null || mc.world == null) { rings.clear(); return; }
        if (mc.isPaused() || !c.masterEnabled) return;

        // Combo zurücksetzen, wenn man selbst getroffen wird
        if (c.comboResetOnHurt && p.hurtTime > lastHurt) HitEffects.combo = 0;
        lastHurt = p.hurtTime;

        ThreadLocalRandom r = ThreadLocalRandom.current();

        // Jump Circle
        boolean onGround = p.isOnGround();
        if (c.jumpEnabled && wasOnGround && !onGround && p.getVelocity().y > 0.1) {
            Ring ring = new Ring();
            ring.pos = new Vec3d(p.getX(), p.getY() + 0.05, p.getZ());
            ring.yaw = p.getYaw();
            rings.add(ring);
        }
        wasOnGround = onGround;

        for (Iterator<Ring> it = rings.iterator(); it.hasNext(); ) {
            Ring ring = it.next();
            if (c.jumpShape == VisualsConfig.JumpShape.N) {
                // N liegt flach auf dem Boden, "oben" am Buchstaben = Blickrichtung beim Absprung
                double yawRad = Math.toRadians(ring.yaw);
                double fx = -Math.sin(yawRad), fz = Math.cos(yawRad);
                double rx = -Math.cos(yawRad), rz = -Math.sin(yawRad);
                double size = c.jumpRadius / 10.0 * 0.6;
                if (ring.age < 8) {
                    for (double[] pt : NShape.points(10)) {
                        double u = pt[0] * size, v = pt[1] * size;
                        ParticleUtil.spawn(c.jumpParticle, c.jumpShapeColor, c.jumpScale,
                                ring.pos.x + u * rx + v * fx,
                                ring.pos.y + ring.age * 0.02,
                                ring.pos.z + u * rz + v * fz, 0, 0, 0);
                    }
                }
            } else {
                double maxR = c.jumpRadius / 10.0;
                double rad = 0.3 + (maxR - 0.3) * (ring.age / (double) RING_LIFE);
                int pts = 28;
                for (int i = 0; i < pts; i++) {
                    double a = 2 * Math.PI * i / pts;
                    ParticleUtil.spawn(c.jumpParticle, c.jumpShapeColor, c.jumpScale,
                            ring.pos.x + Math.cos(a) * rad, ring.pos.y, ring.pos.z + Math.sin(a) * rad, 0, 0, 0);
                }
            }
            if (++ring.age > RING_LIFE) it.remove();
        }

        // Trail
        if (c.trailEnabled) {
            Vec3d v = p.getVelocity();
            double speed = Math.sqrt(v.x * v.x + v.z * v.z);
            if (speed > 0.08 && (!c.trailOnlyGround || onGround)) {
                for (int i = 0; i < c.trailDensity; i++) {
                    ParticleUtil.spawn(c.trailParticle, c.trailColor, c.trailScale,
                            p.getX() + (r.nextDouble() - 0.5) * 0.4, p.getY() + 0.05,
                            p.getZ() + (r.nextDouble() - 0.5) * 0.4, 0, 0.01, 0);
                }
            }
        }

        // World Particles
        if (c.worldEnabled) {
            double R = c.worldRadius;
            for (int i = 0; i < c.worldDensity; i++) {
                ParticleUtil.spawn(c.worldParticle, c.worldColor, c.worldScale,
                        p.getX() + (r.nextDouble() * 2 - 1) * R,
                        p.getY() + r.nextDouble() * R * 0.6 - 1,
                        p.getZ() + (r.nextDouble() * 2 - 1) * R,
                        (r.nextDouble() - 0.5) * 0.02, (r.nextDouble() - 0.3) * 0.02, (r.nextDouble() - 0.5) * 0.02);
            }
        }
    }
}
