package net.dawn_day.events;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.config.DawnDayConfigs;
import net.dawn_day.client.sound.DawnDaySounds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID, bus = EventBusSubscriber.Bus.GAME)
public class DeathSoundEvent {
    private static final int COOLDOWN_TICKS = 5;
    private static final float VOLUME = 1.0F;

    private static final Map<ResourceKey<Level>, Long> LAST_SOUND = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onEntityDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level)) return;
        if (!DawnDayConfigs.Common.ENABLE_DEATH_SOUND.get()) return;

        long now = level.getGameTime();
        Long last = LAST_SOUND.get(level.dimension());
        if (last != null && now >= last && now - last < COOLDOWN_TICKS) return;
        LAST_SOUND.put(level.dimension(), now);

        SoundEvent sound = switch (level.random.nextInt(3)) {
            case 0 -> DawnDaySounds.KILLED2.get();
            case 1 -> DawnDaySounds.KILLED3.get();
            default -> DawnDaySounds.KILLED1.get();
        };

        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                sound, SoundSource.PLAYERS, VOLUME, 1.0F);
    }
}