package net.epicfight_dd.skill.identity.bull_force;

import net.epicfight_dd.EpicFightDawnDay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = EpicFightDawnDay.MODID, value = Dist.CLIENT)
public final class BullForceParticles {
    private static final double FRICTION = 0.96D;
    private static final int WAVE_TICKS = 12;
    private static final double SHAKE_DISTANCE = 16.0D;

    private static final List<Wave> WAVES = new ArrayList<>();

    private static int shakeTicks;
    private static int shakeDuration = 1;
    private static float shakeStrength;

    private BullForceParticles() {}

    private static final class Wave {
        final BullForceVisualPacket packet;
        final ClientLevel level;
        int age;

        Wave(BullForceVisualPacket packet, ClientLevel level) {
            this.packet = packet;
            this.level = level;
        }

        boolean tick(ClientLevel current) {
            if (current != level || ++age > WAVE_TICKS) return false;

            int density = density();
            if (age % 3 == 0) {
                double reach = age / (double) WAVE_TICKS;
                explosions(level, packet, 4 + age, reach, 0.3D);
            }
            if (age == 4) {
                ring(level.random, packet, ParticleTypes.CLOUD, 24 * density, 1.15D, 2.2F);
                ring(level.random, packet, ParticleTypes.FLAME, 16 * density, 1.1D, 1.6F);
            }
            if (age == 8) ring(level.random, packet, ParticleTypes.LARGE_SMOKE, 14 * density, 1.0D, 1.4F);
            return true;
        }
    }

    private static int density() {
        return switch (Minecraft.getInstance().options.particles().get()) {
            case ALL -> 4;
            case DECREASED -> 2;
            case MINIMAL -> 1;
        };
    }

    public static void accept(BullForceVisualPacket packet) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        Entity camera = minecraft.getCameraEntity();
        if (level == null || camera == null) return;

        int density = density();
        ring(level.random, packet, ParticleTypes.CLOUD, 18 * density, 1.0D, 1.5F);
        ring(level.random, packet, ParticleTypes.CLOUD, 10 * density, 0.6D, 2.0F);
        rise(level.random, packet, ParticleTypes.CLOUD, 6 * density, 1.0D);
        explosions(level, packet, 1, 0.0D, 0.5D);
        explosions(level, packet, 8, 0.5D, 0.4D);

        if (packet.strong()) {
            level.addParticle(ParticleTypes.EXPLOSION_EMITTER, packet.x(), packet.y() + 0.5D, packet.z(),
                    0.0D, 0.0D, 0.0D);
            ring(level.random, packet, ParticleTypes.FLAME, 20 * density, 1.0D, 2.0F);
            rise(level.random, packet, ParticleTypes.LARGE_SMOKE, 8 * density, 2.0D);
            rise(level.random, packet, ParticleTypes.FLAME, 8 * density, 2.5D);
            WAVES.add(new Wave(packet, level));
        }

        double distance = Math.sqrt(camera.distanceToSqr(packet.x(), packet.y(), packet.z()));
        if (distance < SHAKE_DISTANCE) {
            shakeDuration = packet.strong() ? 18 : 10;
            shakeTicks = shakeDuration;
            shakeStrength = (float) (1.0D - distance / SHAKE_DISTANCE) * (packet.strong() ? 3.0F : 2.0F);
        }
    }

    private static void ring(RandomSource random, BullForceVisualPacket packet, ParticleOptions type,
                             int count, double reach, float scale) {
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2.0D * (i + random.nextDouble() * 0.6D) / count;
            int lifetime = 12 + random.nextInt(6);
            double distance = packet.radius() * reach * (0.9D + random.nextDouble() * 0.1D) - 0.5D;
            double speed = distance * (1.0D - FRICTION) / (1.0D - Math.pow(FRICTION, lifetime));
            double x = Math.cos(angle);
            double z = Math.sin(angle);
            spawn(type, packet.x() + x * 0.5D, packet.y() + 0.1D + random.nextDouble() * 0.15D, packet.z() + z * 0.5D,
                    x * speed, 0.005D, z * speed, lifetime, scale);
        }
    }

    private static void rise(RandomSource random, BullForceVisualPacket packet, ParticleOptions type,
                             int count, double height) {
        for (int i = 0; i < count; i++) {
            spawn(type, packet.x() + (random.nextDouble() - 0.5D) * 1.6D, packet.y() + random.nextDouble() * 0.4D,
                    packet.z() + (random.nextDouble() - 0.5D) * 1.6D,
                    (random.nextDouble() - 0.5D) * 0.06D * height, (0.04D + random.nextDouble() * 0.06D) * height,
                    (random.nextDouble() - 0.5D) * 0.06D * height, 20 + random.nextInt(15), 1.2F);
        }
    }

    private static void explosions(ClientLevel level, BullForceVisualPacket packet, int count, double reach, double height) {
        double offset = level.random.nextDouble() * Math.PI;
        for (int i = 0; i < count; i++) {
            double angle = offset + Math.PI * 2.0D * i / count;
            level.addParticle(ParticleTypes.EXPLOSION, packet.x() + Math.cos(angle) * packet.radius() * reach,
                    packet.y() + height, packet.z() + Math.sin(angle) * packet.radius() * reach, 0.0D, 0.0D, 0.0D);
        }
    }

    private static void spawn(ParticleOptions type, double x, double y, double z,
                              double dx, double dy, double dz, int lifetime, float scale) {
        Particle particle = Minecraft.getInstance().particleEngine.createParticle(type, x, y, z, 0.0D, 0.0D, 0.0D);
        if (particle == null) return;
        particle.setParticleSpeed(dx, dy, dz);
        particle.setLifetime(lifetime);
        particle.scale(scale);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || minecraft.isPaused()) return;
        if (shakeTicks > 0) shakeTicks--;
        WAVES.removeIf(wave -> !wave.tick(minecraft.level));
    }

    @SubscribeEvent
    public static void onCamera(ViewportEvent.ComputeCameraAngles event) {
        if (shakeTicks <= 0) return;
        float time = shakeDuration - shakeTicks + (float) event.getPartialTick();
        float fade = Math.max(0.0F, 1.0F - time / shakeDuration) * shakeStrength;
        event.setPitch(event.getPitch() + (float) Math.sin(time * 2.6F) * fade);
        event.setRoll(event.getRoll() + (float) Math.cos(time * 2.1F) * fade);
    }
}