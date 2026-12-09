package net.epicfight_dd.skill.guard;

import net.epicfight_dd.gameasset.DawnDaySounds;
import net.epicfight_dd.gameasset.animation.DawnDayAnimations;
import net.epicfight_dd.world.capabilities.item.DawnDayWeaponCategories;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import yesman.epicfight.api.animation.AnimationManager.AnimationAccessor;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.particle.EpicFightParticles;
import yesman.epicfight.particle.HitParticleType;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillCategories;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.SkillDataKeys;
import yesman.epicfight.skill.SkillSlots;
import yesman.epicfight.skill.guard.GuardSkill;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.capabilities.item.CapabilityItem.WeaponCategories;
import yesman.epicfight.world.entity.eventlistener.TakeDamageEvent;

public class HonorGuardSkill extends GuardSkill {
    private float buildupPerDamage = 1.0F;

    public static GuardSkill.Builder createHonorGuardBuilder() {
        return new GuardSkill.Builder()
                .addGuardMotion(WeaponCategories.FIST,
                        (item, player) -> DawnDayAnimations.IRON_FIST_GUARD_HIT)

                .addGuardMotion(DawnDayWeaponCategories.IRON_FIST,
                        (item, player) -> DawnDayAnimations.IRON_FIST_GUARD_HIT)

                .addGuardMotion(DawnDayWeaponCategories.CLAWS,
                        (item, player) -> DawnDayAnimations.HOOKCLAWS_GUARD_HIT)

                .addGuardBreakMotion(WeaponCategories.FIST,
                        (item, player) -> DawnDayAnimations.IRON_FIST_GUARD_BREAK)

                .addGuardBreakMotion(DawnDayWeaponCategories.IRON_FIST,
                        (item, player) -> DawnDayAnimations.IRON_FIST_GUARD_BREAK)

                .addGuardBreakMotion(DawnDayWeaponCategories.CLAWS,
                        (item, player) -> DawnDayAnimations.HOOKCLAWS_NEUTRALIZE)

                .setCategory(SkillCategories.GUARD)
                .setActivateType(ActivateType.HELD)
                .setResource(Resource.STAMINA);
    }

    public HonorGuardSkill(GuardSkill.Builder builder) {
        super(builder);
    }

    @Override
    public void setParams(CompoundTag parameters) {
        super.setParams(parameters);
        this.buildupPerDamage = parameters.contains("buildup_per_damage") ? parameters.getFloat("buildup_per_damage") : 1.0F;
    }

    @Override
    public void guard(SkillContainer container, CapabilityItem itemCapability, TakeDamageEvent.Attack event,
                      float knockback, float impact, boolean advanced) {
        DamageSource damageSource = event.getDamageSource();
        Entity offender = getOffender(damageSource);
        if (offender == null || !this.isBlockableSource(damageSource, advanced)) return;

        ServerPlayerPatch playerpatch = event.getPlayerPatch();
        float penalty = container.getDataManager().getDataValue(SkillDataKeys.PENALTY.get()) + this.getPenalizer(itemCapability);
        float consumeAmount = penalty * impact;

        if (playerpatch.getStamina() <= 0.0F || !playerpatch.consumeForSkill(this, Skill.Resource.STAMINA, consumeAmount)) {
            return;
        }

        playerpatch.playSound(DawnDaySounds.GUARD_COUNTER.get(), -0.05F, 0.1F);
        ServerPlayer serverPlayer = playerpatch.getOriginal();
        EpicFightParticles.HIT_BLUNT.get().spawnParticleWithArgument(serverPlayer.serverLevel(),
                HitParticleType.FRONT_OF_EYES, HitParticleType.ZERO, serverPlayer, offender);

        if (offender instanceof LivingEntity livingEntity) {
            knockback += EnchantmentHelper.getKnockbackBonus(livingEntity) * 0.1F;
        }

        playerpatch.knockBackEntity(offender.position(), knockback);
        container.getDataManager().setDataSync(SkillDataKeys.PENALTY.get(), penalty);
        container.getDataManager().setDataSync(SkillDataKeys.PENALTY_RESTORE_COUNTER.get(), serverPlayer.tickCount);

        AnimationAccessor<? extends StaticAnimation> animation =
                this.getGuardMotion(container, playerpatch, itemCapability, BlockType.GUARD);
        if (animation != null) {
            playerpatch.playAnimationSynchronized(animation, 0.0F);
        }

        this.addBuildup(playerpatch, event.getDamage());
        this.dealEvent(playerpatch, event, advanced);
    }

    private void addBuildup(PlayerPatch<?> playerpatch, float damage) {
        SkillContainer innate = playerpatch.getSkill(SkillSlots.WEAPON_INNATE);
        if (innate == null || innate.isEmpty() || innate.isFull()) return;

        float max = innate.getMaxResource();
        int maxStack = innate.getSkill().getMaxStack();

        if (max <= 0.0F) {
            Skill.setSkillStackSynchronize(innate, Math.min(maxStack, innate.getStack() + 1));
            return;
        }

        float value = innate.getResource() + damage * this.buildupPerDamage;
        if (value >= max) {
            Skill.setSkillStackSynchronize(innate, Math.min(maxStack, innate.getStack() + 1));
            Skill.setSkillConsumptionSynchronize(innate, 0.0F);
        } else {
            Skill.setSkillConsumptionSynchronize(innate, value);
        }
    }
}