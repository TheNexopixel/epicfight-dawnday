package net.dawn_day.effect;

import net.dawn_day.skill.weapon_innate.AnnullationSkill;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class ShieldingEffect extends MobEffect {
    private static final int SHIELD_INTERVAL_TICKS = 3;
    private static final int SHIELD_PARTICLES = 5;

    public ShieldingEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % SHIELD_INTERVAL_TICKS == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) return true;
        if (entity instanceof ServerPlayer player && AnnullationSkill.isAnnulled(player)) return true;
        AnnullationSkill.spawnShield(entity, SHIELD_PARTICLES, 0.0D);
        return true;
    }

}