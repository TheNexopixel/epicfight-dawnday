package net.epicfight_dd.events;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.epicfight_dd.EpicFightDawnDay;
import net.epicfight_dd.effect.DawnDayEffects;
import net.epicfight_dd.skill.weapon_innate.AnnullationSkill;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = EpicFightDawnDay.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ShieldingEvents {
    private static final int GRACE_TICKS = 10;
    private static final int RING_PARTICLES = 24;
    private static final double RING_RADIUS = 0.8D;
    private static final double RING_MIN_SPEED = 0.05D;
    private static final double RING_MAX_SPEED = 0.35D;

    private static final Map<UUID, Long> LAST_CONSUMED = new ConcurrentHashMap<>();
    private static final java.util.Set<UUID> REFRESHING = ConcurrentHashMap.newKeySet();

    private ShieldingEvents() {}

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (event.getAmount() <= 0.0F) return;
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (AnnullationSkill.isAnnulled(player)) return;

        MobEffect effect = DawnDayEffects.SHIELDING.get();
        MobEffectInstance instance = player.getEffect(effect);
        if (instance == null) return;

        event.setCanceled(true);
        AnnullationSkill.react(player);



        long now = player.level().getGameTime();
        Long last = LAST_CONSUMED.get(player.getUUID());
        if (last != null && now >= last && now - last < GRACE_TICKS) return;
        LAST_CONSUMED.put(player.getUUID(), now);

        int amplifier = instance.getAmplifier();
        int duration = instance.getDuration();
        boolean ambient = instance.isAmbient();
        boolean visible = instance.isVisible();
        boolean icon = instance.showIcon();

        if (amplifier > 0) REFRESHING.add(player.getUUID());
        try {
            player.removeEffect(effect);
            if (amplifier > 0) {
                player.addEffect(new MobEffectInstance(effect, duration, amplifier - 1, ambient, visible, icon));
            }
        } finally {
            REFRESHING.remove(player.getUUID());
        }
    }
    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_CONSUMED.remove(event.getEntity().getUUID());
    }
    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        if (event.getEffectInstance().getEffect() != DawnDayEffects.SHIELDING.get()) return;
        if (event.getOldEffectInstance() != null) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!(player.level() instanceof ServerLevel level)) return;
        if (REFRESHING.contains(player.getUUID())) return;

        double cx = player.getX();
        double cy = player.getY() + player.getBbHeight() * 0.5D;
        double cz = player.getZ();

        level.sendParticles(ParticleTypes.FLASH, cx, cy, cz, 1, 0.0D, 0.0D, 0.0D, 0.0D);

        spawnRing(level, player.getRandom(), cx, cy, cz, 1.0D);
        spawnRing(level, player.getRandom(), cx, cy, cz, -1.0D);

        level.playSound(null, cx, cy, cz, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.6F);
        level.playSound(null, cx, cy, cz, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.2F, 1.4F);

    }

    @SubscribeEvent
    public static void onEffectEnded(MobEffectEvent.Remove event) {
        handleEnd(event.getEntity(), event.getEffectInstance());
    }

    @SubscribeEvent
    public static void onEffectExpired(MobEffectEvent.Expired event) {
        handleEnd(event.getEntity(), event.getEffectInstance());
    }

    private static void handleEnd(net.minecraft.world.entity.LivingEntity entity, MobEffectInstance instance) {
        if (instance == null || instance.getEffect() != DawnDayEffects.SHIELDING.get()) return;
        if (!(entity instanceof ServerPlayer player)) return;
        if (!(player.level() instanceof ServerLevel level)) return;
        if (REFRESHING.contains(player.getUUID())) return;

        double cx = player.getX();
        double cy = player.getY() + player.getBbHeight() * 0.5D;
        double cz = player.getZ();

        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, cx, cy, cz, 70, 0.9D, 0.9D, 0.4D, 2.7D);
        level.playSound(null, cx, cy, cz, SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0F, 1.4F);
        level.playSound(null, cx, cy, cz, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 0.57F);
    }

    private static void spawnRing(ServerLevel level, RandomSource random,
                                  double cx, double cy, double cz, double verticalDirection) {
        for (int i = 0; i < RING_PARTICLES; i++) {
            double angle = (Math.PI * 2.0D * i) / RING_PARTICLES;
            double dx = Math.cos(angle);
            double dz = Math.sin(angle);
            double speed = RING_MIN_SPEED + random.nextDouble() * (RING_MAX_SPEED - RING_MIN_SPEED);

            level.sendParticles(ParticleTypes.END_ROD,
                    cx + dx * RING_RADIUS, cy, cz + dz * RING_RADIUS,
                    0, dx * 0.15D, verticalDirection, dz * 0.15D, speed);
        }
    }
}