package net.epicfight_dd.client.particle;

import net.epicfight_dd.EpicFightDawnDay;
import net.epicfight_dd.network.DevotionVisualPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = EpicFightDawnDay.MODID, value = Dist.CLIENT)
public final class DevotionParticles {
    private static final DustParticleOptions BLACK_DUST =
            new DustParticleOptions(new Vector3f(0.02F, 0.02F, 0.02F), 1.1F);

    private static final int MIN_FLIGHT = 12;
    private static final int MAX_FLIGHT = 20;
    private static final double SWIRL = 0.5D;
    private static final double CHEST_HEIGHT = 0.6D;
    private static final double VIEW_DISTANCE_SQR = 40.0D * 40.0D;
    private static final int MAX_PARTICLES = 600;

    private static final List<Mote> MOTES = new ArrayList<>();

    private DevotionParticles() {}

    private record Flight(Vec3 start, Vec3 swirl, int duration) {}

    private static final class Mote {
        final Particle particle;
        final Entity player;
        final Flight flight;
        int age;

        Mote(Particle particle, Entity player, Flight flight) {
            this.particle = particle;
            this.player = player;
            this.flight = flight;
        }

        boolean tick(ClientLevel level) {
            if (!particle.isAlive() || player.isRemoved() || player.level() != level || ++age >= flight.duration()) {
                particle.remove();
                return false;
            }

            double progress = age / (double) flight.duration();
            Vec3 chest = player.position().add(0.0D, player.getBbHeight() * CHEST_HEIGHT, 0.0D);
            Vec3 position = flight.start().lerp(chest, progress * progress)
                    .add(flight.swirl().scale(Math.sin(progress * Math.PI)));
            particle.setParticleSpeed(0.0D, 0.0D, 0.0D);
            particle.setPos(position.x, position.y, position.z);
            return true;
        }
    }

    public static void accept(DevotionVisualPacket packet) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        Entity camera = minecraft.getCameraEntity();
        if (level == null || camera == null) return;

        Entity player = level.getEntity(packet.playerId());
        if (player == null || player.distanceToSqr(camera) > VIEW_DISTANCE_SQR) return;

        int count = switch (minecraft.options.particles().get()) {
            case ALL -> 4;
            case DECREASED -> 2;
            case MINIMAL -> 1;
        };
        for (int id : packet.targetIds()) {
            Entity target = level.getEntity(id);
            if (target == null) continue;
            for (int i = 0; i < count && MOTES.size() < MAX_PARTICLES; i++) spawn(level.random, player, target);
        }
    }

    private static void spawn(RandomSource random, Entity player, Entity target) {
        Vec3 start = new Vec3(target.getRandomX(0.6D), target.getRandomY(), target.getRandomZ(0.6D));
        Vec3 swirl = new Vec3(random.nextDouble() - 0.5D, random.nextDouble() - 0.5D, random.nextDouble() - 0.5D)
                .scale(SWIRL * 2.0D);
        int duration = MIN_FLIGHT + random.nextInt(MAX_FLIGHT - MIN_FLIGHT + 1);

        Particle particle = Minecraft.getInstance().particleEngine.createParticle(
                BLACK_DUST, start.x, start.y, start.z, 0.0D, 0.0D, 0.0D);
        if (particle == null) return;
        particle.setParticleSpeed(0.0D, 0.0D, 0.0D);
        particle.setLifetime(duration + 2);
        MOTES.add(new Mote(particle, player, new Flight(start, swirl, duration)));
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.isPaused()) return;
        MOTES.removeIf(mote -> !mote.tick(minecraft.level));
    }
}