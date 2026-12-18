package net.epicfight_dd.skill.identity.bull_force;

import net.epicfight_dd.EpicFightDawnDay;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = EpicFightDawnDay.MODID)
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
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) SLIDES.removeIf(slide -> !slide.tick());
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        SLIDES.clear();
    }
}