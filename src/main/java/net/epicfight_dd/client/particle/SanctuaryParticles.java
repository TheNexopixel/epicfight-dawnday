package net.epicfight_dd.client.particle;

import net.epicfight_dd.EpicFightDawnDay;
import net.epicfight_dd.api.animation.JointTrack;
import net.epicfight_dd.network.SanctuaryVisualPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import yesman.epicfight.api.animation.Joint;
import yesman.epicfight.gameasset.Armatures;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = EpicFightDawnDay.MODID, value = Dist.CLIENT)
public final class SanctuaryParticles {
    private static final int SPAWN_INTERVAL = 2;
    private static final int LIFETIME = 14;
    private static final int RELEASE_LIFETIME = 30;
    private static final double MIN_RADIUS = 0.35D;
    private static final double MAX_RADIUS = 0.55D;
    private static final double HEIGHT_SPREAD = 0.15D;
    private static final float ORBIT_SPEED = 0.08F;
    private static final double RISE_SPEED = 0.01D;
    private static final double RELEASE_SPEED = 0.15D;

    private static final int MISSING_TICKS = 20;
    private static final double VIEW_DISTANCE_SQR = 40.0D * 40.0D;

    private static final Map<Integer, Aura> AURAS = new HashMap<>();
    private static ClientLevel level;

    private SanctuaryParticles() {}

    private static List<Joint> joints(Player player) {
        var biped = Armatures.BIPED.get();
        Minecraft minecraft = Minecraft.getInstance();
        boolean firstPerson = player == minecraft.getCameraEntity()
                && minecraft.options.getCameraType().isFirstPerson();
        return firstPerson
                ? List.of(biped.rootJoint)
                : List.of(biped.rootJoint, biped.torso, biped.chest);
    }


    private static final class Aura {
        final UUID playerId;
        final List<Spark> sparks = new ArrayList<>();
        int age;
        int missing;

        Aura(UUID playerId) {
            this.playerId = playerId;
        }

        boolean tick(int entityId) {
            Entity entity = level.getEntity(entityId);
            if (entity == null) {
                clear();
                return ++missing <= MISSING_TICKS;
            }
            if (!(entity instanceof Player player) || !player.getUUID().equals(playerId) || !player.isAlive()) {
                return false;
            }

            missing = 0;
            age++;
            if (!isVisible(player)) {
                clear();
                return true;
            }

            sparks.removeIf(spark -> !spark.follow(player));
            if (age % spawnInterval() == 0) {
                for (Joint joint : joints(player)) spawn(player, joint);
            }
            return true;
        }

        private void spawn(Player player, Joint joint) {
            Vec3 center = JointTrack.getJoint(player, joint, 1.0F);
            if (center == null) return;

            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            double radius = MIN_RADIUS + level.random.nextDouble() * (MAX_RADIUS - MIN_RADIUS);
            double height = (level.random.nextDouble() * 2.0D - 1.0D) * HEIGHT_SPREAD;
            Vec3 offset = new Vec3(Math.cos(angle) * radius, height, Math.sin(angle) * radius);

            Particle particle = Minecraft.getInstance().particleEngine.createParticle(ParticleTypes.END_ROD,
                    center.x + offset.x, center.y + offset.y, center.z + offset.z, 0.0D, 0.0D, 0.0D);
            if (particle == null) return;
            particle.setLifetime(LIFETIME);
            sparks.add(new Spark(particle, joint, offset));
        }

        void release() {
            sparks.forEach(Spark::release);
            sparks.clear();
        }

        void clear() {
            sparks.forEach(spark -> spark.particle.remove());
            sparks.clear();
        }
    }

    private static final class Spark {
        final Particle particle;
        final Joint joint;
        final Vec3 offset;
        int age;

        Spark(Particle particle, Joint joint, Vec3 offset) {
            this.particle = particle;
            this.joint = joint;
            this.offset = offset;
        }

        private Vec3 currentOffset() {
            return offset.yRot(age * ORBIT_SPEED).add(0.0D, age * RISE_SPEED, 0.0D);
        }

        boolean follow(Player player) {
            if (!particle.isAlive()) return false;
            Vec3 center = JointTrack.getJoint(player, joint, 1.0F);
            if (center == null) {
                particle.remove();
                return false;
            }

            age++;
            Vec3 position = center.add(currentOffset());
            particle.setParticleSpeed(0.0D, 0.0D, 0.0D);
            particle.setPos(position.x, position.y, position.z);
            return true;
        }

        void release() {
            Vec3 direction = currentOffset().normalize().scale(RELEASE_SPEED);
            particle.setParticleSpeed(direction.x, direction.y + 0.03D, direction.z);
            particle.setLifetime(RELEASE_LIFETIME);
        }
    }


    private static int spawnInterval() {
        return switch (Minecraft.getInstance().options.particles().get()) {
            case ALL -> SPAWN_INTERVAL;
            case DECREASED -> SPAWN_INTERVAL * 2;
            case MINIMAL -> SPAWN_INTERVAL * 4;
        };
    }

    private static boolean isVisible(Player player) {
        Entity camera = Minecraft.getInstance().getCameraEntity();
        return !player.isInvisible() && camera != null && player.distanceToSqr(camera) <= VIEW_DISTANCE_SQR;
    }

    private static void useLevel(ClientLevel current) {
        if (level == current) return;
        clearAll();
        level = current;
    }

    private static void clearAll() {
        AURAS.values().forEach(Aura::clear);
        AURAS.clear();
    }

    public static void accept(SanctuaryVisualPacket packet) {
        ClientLevel current = Minecraft.getInstance().level;
        if (current == null) return;
        useLevel(current);

        Aura old = AURAS.get(packet.entityId());
        boolean known = old != null && old.playerId.equals(packet.playerId());

        if (packet.active()) {
            if (known) return;
            if (old != null) old.clear();
            AURAS.put(packet.entityId(), new Aura(packet.playerId()));
        } else if (known) {
            old.release();
            AURAS.remove(packet.entityId());
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        useLevel(minecraft.level);
        if (level == null || minecraft.isPaused()) return;

        AURAS.entrySet().removeIf(entry -> {
            if (entry.getValue().tick(entry.getKey())) return false;
            entry.getValue().clear();
            return true;
        });
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        clearAll();
        level = null;
    }
}