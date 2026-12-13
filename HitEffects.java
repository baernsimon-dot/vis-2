package dev.pvpvisuals;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;

import java.util.concurrent.ThreadLocalRandom;

public final class HitEffects {
    private HitEffects() {}

    public static LivingEntity lastTarget;
    public static long lastTargetTime;
    public static int combo;
    public static long lastHitTime;

    public static void init() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!world.isClient()) return ActionResult.PASS;
            VisualsConfig c = VisualsConfig.INSTANCE;
            if (!c.masterEnabled) return ActionResult.PASS;
            long now = System.currentTimeMillis();

            if (entity instanceof LivingEntity le) {
                lastTarget = le;
                lastTargetTime = now;
            }
            if (now - lastHitTime > c.comboSeconds * 1000L) combo = 0;
            combo++;
            lastHitTime = now;

            if (c.hitEnabled) onHit(entity, c);
            return ActionResult.PASS;
        });
    }

    private static void onHit(Entity e, VisualsConfig c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        if (c.hitSound != VisualsConfig.SoundChoice.NONE && c.hitSound.id != null) {
            SoundEvent snd = Registries.SOUND_EVENT.get(Identifier.of(c.hitSound.id));
            if (snd != null) mc.player.playSound(snd, c.hitVolume / 100f, c.hitPitch / 100f);
        }

        ThreadLocalRandom r = ThreadLocalRandom.current();
        double sp = c.hitSpeed / 100.0 * 0.3;
        double bx = e.getX(), by = e.getBodyY(0.5), bz = e.getZ();
        for (int i = 0; i < c.hitCount; i++) {
            ParticleUtil.spawn(c.hitParticle, c.hitColor, c.hitScale,
                    bx + (r.nextDouble() - 0.5) * e.getWidth(),
                    by + (r.nextDouble() - 0.5) * e.getHeight() * 0.6,
                    bz + (r.nextDouble() - 0.5) * e.getWidth(),
                    (r.nextDouble() - 0.5) * sp * 2, r.nextDouble() * sp, (r.nextDouble() - 0.5) * sp * 2);
        }
    }
}
