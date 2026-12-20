package net.dawn_day.skill.identity.bull_force;

import net.neoforged.neoforge.event.tick.ServerTickEvent;

import net.dawn_day.EpicFightDawnDay;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID)
public final class BullForcePush {
    private static final int MAX_TICKS = 12;
    private static final double FRICTION = 0.7D;
    private static final double MIN_SPEED = 0.02D;

    private static final List<Slide> SLIDES = new ArrayList<>();

    private BullForcePush() {}

    private static final class Slide {
        final LivingEntity entity;
        Vec3 motion;
        int ticks;

        Slide(LivingEntity entity, Vec3 motion) {
            this.entity = entity;
            this.motion = motion;
        }

        boolean tick() {
            if (entity.isRemoved() || ++ticks > MAX_TICKS || motion.lengthSqr() < MIN_SPEED * MIN_SPEED) return false;
            entity.move(MoverType.SELF, motion);
            motion = motion.scale(FRICTION);
            return true;
        }
    }

    public static void start(LivingEntity entity, Vec3 motion) {
        SLIDES.removeIf(slide -> slide.entity == entity);
        SLIDES.add(new Slide(entity, motion));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        SLIDES.removeIf(slide -> !slide.tick());
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        SLIDES.clear();
    }
}