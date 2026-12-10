package net.epicfight_dd.effect;

import net.epicfight_dd.skill.weapon_innate.AnnullationSkill;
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
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % SHIELD_INTERVAL_TICKS == 0;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) return;
        if (entity instanceof ServerPlayer player && AnnullationSkill.isAnnulled(player)) return;
        AnnullationSkill.spawnShield(entity, SHIELD_PARTICLES, 0.0D);
    }

}