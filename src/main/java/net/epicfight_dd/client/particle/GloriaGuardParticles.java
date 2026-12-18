package net.epicfight_dd.client.particle;

import net.epicfight_dd.EpicFightDawnDay;
import net.epicfight_dd.api.animation.JointTrack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;
import yesman.epicfight.gameasset.Armatures;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = EpicFightDawnDay.MODID, value = Dist.CLIENT)
public final class GloriaGuardParticles {
    private static final float SIZE = 1.1F;
    private static final float SIZE_SPREAD = 0.3F;
    private static final double RADIUS = 0.85D;
    private static final double DEPTH = 0.5D;
    private static final double TIP_OFFSET = 0.3D;
    private static final double POSITION_SPREAD = 0.07D;
    private static final int MIN_LIFETIME = 6;
    private static final int MAX_LIFETIME = 14;

    private static final DustParticleOptions ORANGE_DUST =
            new DustParticleOptions(new Vector3f(1.0F, 0.45F, 0.05F), SIZE);

    private static final Map<Integer, Shield> SHIELDS = new HashMap<>();

    private GloriaGuardParticles() {}

    private record Point(Particle particle, double side, double up, double forward) {}

    private static final class Shield {
        final LivingEntity entity;
        final List<Point> points = new ArrayList<>();

        Shield(LivingEntity entity) {
            this.entity = entity;
        }

        void spawn(Vec3 hand) {
            var random = entity.level().random;
            int rings = ringCount();

            for (int ring = 0; ring <= rings; ring++) {
                double progress = ring / (double) rings;
                double radius = RADIUS * progress;
                double depth = TIP_OFFSET - DEPTH * progress * progress;
                int count = Math.max(1, ring * 6);
                double twist = random.nextDouble() * Math.PI * 2.0D;

                for (int i = 0; i < count; i++) {
                    double angle = twist + Math.PI * 2.0D * i / count;
                    double side = Math.cos(angle) * radius + spread(random.nextDouble());
                    double up = Math.sin(angle) * radius + spread(random.nextDouble());
                    double forward = depth + spread(random.nextDouble()) * 0.5D;
                    Vec3 pos = toWorld(hand, side, up, forward);

                    Particle particle = Minecraft.getInstance().particleEngine.createParticle(
                            ORANGE_DUST, pos.x, pos.y, pos.z, 0.0D, 0.0D, 0.0D);
                    if (particle == null) continue;

                    particle.setParticleSpeed(0.0D, 0.0D, 0.0D);
                    particle.setLifetime(MIN_LIFETIME + random.nextInt(MAX_LIFETIME - MIN_LIFETIME + 1));
                    particle.scale(1.0F + (random.nextFloat() * 2.0F - 1.0F) * SIZE_SPREAD);
                    points.add(new Point(particle, side, up, forward));
                }
            }
        }

        private double spread(double value) {
            return (value * 2.0D - 1.0D) * POSITION_SPREAD;
        }

        boolean follow() {
            if (entity.isRemoved() || !entity.isAlive() || entity.level() != Minecraft.getInstance().level) return false;

            points.removeIf(point -> !point.particle().isAlive());
            if (points.isEmpty()) return false;

            Vec3 hand = handPosition(entity);
            if (hand == null) return false;

            for (Point point : points) {
                Vec3 pos = toWorld(hand, point.side(), point.up(), point.forward());
                point.particle().setParticleSpeed(0.0D, 0.0D, 0.0D);
                point.particle().setPos(pos.x, pos.y, pos.z);
            }
            return true;
        }

        private Vec3 toWorld(Vec3 hand, double side, double up, double forward) {
            Vec3 front = Vec3.directionFromRotation(0.0F, entity.yBodyRot);
            return hand.add(
                    front.x * forward - front.z * side,
                    up,
                    front.z * forward + front.x * side);
        }

        void clear() {
            points.forEach(point -> point.particle().remove());
            points.clear();
        }
    }

    public static void spawnShield(LivingEntity entity) {
        Vec3 hand = handPosition(entity);
        if (hand == null) return;

        Shield shield = new Shield(entity);
        Shield old = SHIELDS.put(entity.getId(), shield);
        if (old != null) old.clear();
        shield.spawn(hand);
    }

    private static Vec3 handPosition(LivingEntity entity) {
        return JointTrack.getJoint(entity, Armatures.BIPED.get().handR, 1.0F);
    }

    private static int ringCount() {
        return switch (Minecraft.getInstance().options.particles().get()) {
            case ALL -> 5;
            case DECREASED -> 4;
            case MINIMAL -> 3;
        };
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().isPaused()) return;

        SHIELDS.values().removeIf(shield -> {
            if (shield.follow()) return false;
            shield.clear();
            return true;
        });
    }
}