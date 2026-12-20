package net.epicfight_dd.gameasset.animation;

import net.epicfight_dd.api.animation.AnimUtils;
import net.epicfight_dd.api.animation.JointTrack;
import net.epicfight_dd.client.particle.GloriaGuardParticles;
import net.epicfight_dd.effect.DawnDayEffects;
import net.epicfight_dd.client.sound.DawnDaySounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.AnimationManager.AnimationAccessor;
import yesman.epicfight.api.animation.property.AnimationEvent;
import yesman.epicfight.api.animation.property.AnimationProperty;
import yesman.epicfight.api.animation.property.AnimationProperty.ActionAnimationProperty;
import yesman.epicfight.api.animation.property.AnimationProperty.AttackAnimationProperty;
import yesman.epicfight.api.animation.property.AnimationProperty.AttackPhaseProperty;
import yesman.epicfight.api.animation.property.AnimationProperty.StaticAnimationProperty;
import yesman.epicfight.api.animation.types.*;
import yesman.epicfight.api.animation.types.grappling.GrapplingAttackAnimation;
import yesman.epicfight.api.animation.types.grappling.GrapplingTryAnimation;
import yesman.epicfight.api.utils.HitEntityList;
import yesman.epicfight.api.utils.TimePairList;
import yesman.epicfight.api.utils.math.ValueModifier;
import yesman.epicfight.api.utils.math.Vec3f;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.gameasset.Armatures;
import yesman.epicfight.gameasset.ColliderPreset;
import yesman.epicfight.gameasset.EpicFightSounds;
import yesman.epicfight.model.armature.HumanoidArmature;
import yesman.epicfight.particle.EpicFightParticles;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;
import yesman.epicfight.world.damagesource.EpicFightDamageSource;
import yesman.epicfight.world.damagesource.EpicFightDamageTypeTags;
import yesman.epicfight.world.damagesource.StunType;
import yesman.epicfight.world.effect.EpicFightMobEffects;

import java.util.*;

import static net.epicfight_dd.api.animation.JointTrack.getJointWithTranslation;

@SuppressWarnings({"removal", "deprecation"})
public class DawnDayAnimations {

    public static final AnimationEvent.E0 SUPREME_LIGHTNING_STRIKE = (entitypatch, animation, params) -> {
        if (entitypatch.isLogicalClient()) {
            return;
        }

        if (!(animation.get() instanceof AttackAnimation attackAnimation)) {
            return;
        }


        AttackAnimation.Phase phase = attackAnimation.phases[0];

        LivingEntity original = entitypatch.getOriginal();
        if (!(original.level() instanceof ServerLevel level)) {
            return;
        }

        float damage = ValueModifier.calculator()
                .attach(phase.getProperty(AttackPhaseProperty.DAMAGE_MODIFIER)
                        .orElse(ValueModifier.setter(8.0F)))
                .getResult(0);
        int maxStrikes = (int) ValueModifier.calculator()
                .attach(phase.getProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER)
                        .orElse(ValueModifier.setter(3)))
                .getResult(0);

        if (maxStrikes <= 0) {
            return;
        }

        List<Entity> targets = level.getEntities(
                original,
                original.getBoundingBox().inflate(10.0D, 4.0D, 10.0D),
                e -> !(e.distanceToSqr(original) > 100.0D)
                        && !e.isAlliedTo(original)
                        && original.hasLineOfSight(e)
        );

        targets = HitEntityList.Priority.HOSTILITY.sort(entitypatch, targets);

        int count = 0;

        for (Entity target : targets) {
            if (count >= maxStrikes) {
                break;
            }

            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt == null) {
                continue;
            }

            bolt.setVisualOnly(true);
            bolt.moveTo(Vec3.atBottomCenterOf(target.blockPosition()));
            bolt.setDamage(0.0F);
            bolt.setCause(entitypatch instanceof ServerPlayerPatch playerPatch
                    ? playerPatch.getOriginal()
                    : null);

            DamageSource vanillaSource = new DamageSource(
                    level.registryAccess()
                            .registryOrThrow(Registries.DAMAGE_TYPE)
                            .getHolderOrThrow(DamageTypes.LIGHTNING_BOLT),
                    original
            );

            EpicFightDamageSource source = attackAnimation
                    .getEpicFightDamageSource(vanillaSource, entitypatch, target, phase)
                    .setUsedItem(original.getItemInHand(InteractionHand.MAIN_HAND));

            if (target instanceof LivingEntity livingTarget) {
                livingTarget.invulnerableTime = 0;
            }

            target.hurt(source, damage);
            target.thunderHit(level, bolt);
            level.addFreshEntity(bolt);

            count++;
        }

        if (count > 0) {
            original.playSound(SoundEvents.TRIDENT_THUNDER, 5.0F, 1.0F);
        }
        if (targets.isEmpty()) {
            return;
        }

        Entity target = targets.get(0);
        BlockPos pos = target.blockPosition();

        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) {
            return;
        }

        bolt.setVisualOnly(true);
        bolt.moveTo(Vec3.atBottomCenterOf(pos));
        bolt.setDamage(0.0F);
        bolt.setCause(entitypatch instanceof ServerPlayerPatch playerPatch
                ? playerPatch.getOriginal()
                : null);

        DamageSource vanillaSource = new DamageSource(
                level.registryAccess()
                        .registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(DamageTypes.LIGHTNING_BOLT),
                original
        );

        EpicFightDamageSource source = attackAnimation
                .getEpicFightDamageSource(vanillaSource, entitypatch, target, phase)
                .setUsedItem(original.getItemInHand(InteractionHand.MAIN_HAND));

        target.hurt(source, damage);
        target.thunderHit(level, bolt);
        level.addFreshEntity(bolt);

        original.playSound(SoundEvents.TRIDENT_THUNDER, 5.0F, 1.0F);
    };

    private static final Map<UUID, RingState> RING_STATES = new HashMap<>();

    private static class RingState {
        final double initialHandY;
        int ticks;
        int lastEntityTick;

        RingState(double initialHandY, int entityTick) {
            this.initialHandY = initialHandY;
            this.lastEntityTick = entityTick;
        }
    }
    // ATHENA
    public static AnimationAccessor<StaticAnimation> ATHENA_IDLE;
    public static AnimationAccessor<StaticAnimation> ATHENA_WALK;
    public static AnimationAccessor<StaticAnimation> ATHENA_RUN;
    public static AnimationAccessor<StaticAnimation> ATHENA_KNEEL;
    public static AnimationAccessor<StaticAnimation> ATHENA_SNEAK;
    public static AnimationAccessor<StaticAnimation> ATHENA_JUMP;
    public static AnimationAccessor<BasicAttackAnimation> ATHENA_ATTACK1;
    public static AnimationAccessor<BasicAttackAnimation> ATHENA_ATTACK2;
    public static AnimationAccessor<BasicAttackAnimation> ATHENA_ATTACK3;
    public static AnimationAccessor<BasicAttackAnimation> ATHENA_ATTACK4;
    public static AnimationAccessor<DashAttackAnimation> ATHENA_DASH;
    public static AnimationAccessor<AirSlashAnimation> ATHENA_AIRSLASH;

    // BACKHANDBLADE

    public static AnimationAccessor<StaticAnimation> BACKHAND_BLADE_IDLE;
    public static AnimationAccessor<StaticAnimation> BACKHAND_BLADE_WALK;
    public static AnimationAccessor<StaticAnimation> BACKHAND_BLADE_RUN;
    public static AnimationAccessor<BasicAttackAnimation> BACKHAND_BLADE_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> BACKHAND_BLADE_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> BACKHAND_BLADE_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> BACKHAND_BLADE_AUTO4;
    public static AnimationAccessor<BasicAttackAnimation> BACKHAND_AUTO4;
    public static AnimationAccessor<DashAttackAnimation> BACKHAND_DASH;
    public static AnimationAccessor<AttackAnimation> SPINNING_SHADOW;


    // BATTLESTAFFS
    public static AnimationAccessor<StaticAnimation> BATTLESTAFF_IDLE;
    public static AnimationAccessor<BasicAttackAnimation> BATTLESTAFF_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> BATTLESTAFF_AUTO2;
   // public static AnimationAccessor<BasicAttackAnimation> BATTLESTAFF_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> BATTLESTAFF_AUTO4;
    public static AnimationAccessor<BasicAttackAnimation> BATTLESTAFF_AUTO5;
    public static AnimationAccessor<DashAttackAnimation> BATTLESTAFF_DASH;
    public static AnimationAccessor<AirSlashAnimation> BATTLESTAFF_AIRSLASH;
    public static AnimationAccessor<AttackAnimation> SKULL_RUPTURE;
    public static AnimationAccessor<AttackAnimation> GROUNDSLAM;
    public static AnimationAccessor<BasicAttackAnimation> BATTLESTAFF_AUTO3_REFINED;
    public static AnimationAccessor<BasicAttackAnimation> BATTLESTAFF_AUTO4_REFINED;

    // BAT
    public static AnimationAccessor<StaticAnimation> BAT_IDLE;
    public static AnimationAccessor<BasicAttackAnimation> BAT_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> BAT_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> BAT_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> BAT_AUTO4;
    public static AnimationAccessor<DashAttackAnimation> BAT_DASH;
    public static AnimationAccessor<AirSlashAnimation> BAT_AIRSLASH;
    public static AnimationAccessor<AttackAnimation> BRUTAL_DASH;

    public static AnimationAccessor<StaticAnimation> NAILBAT_DUAL_IDLE;
    public static AnimationAccessor<StaticAnimation> NAILBAT_DUAL_WALK;
    public static AnimationAccessor<StaticAnimation> NAILBAT_DUAL_RUN;
    public static AnimationAccessor<BasicAttackAnimation> NAILBAT_DUAL_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> NAILBAT_DUAL_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> NAILBAT_DUAL_AUTO3;
    public static AnimationAccessor<DashAttackAnimation> NAILBAT_DUAL_DASH;
    public static AnimationAccessor<BasicAttackAnimation> NAILBAT_DUAL_AIRSLASH;
    public static AnimationAccessor<AttackAnimation> HEAD_KNOCKER;

    // BRONZE SCYTHE

    public static AnimationAccessor<StaticAnimation> BRONZE_SCYTHE_IDLE;
    public static AnimationAccessor<StaticAnimation> BRONZE_SCYTHE_KNEEL;
    public static AnimationAccessor<StaticAnimation> BRONZE_SCYTHE_WALK;
    public static AnimationAccessor<StaticAnimation> BRONZE_SCYTHE_RUN;
    public static AnimationAccessor<BasicAttackAnimation> BRONZE_SCYTHE_ATTACK1;
    public static AnimationAccessor<BasicAttackAnimation> BRONZE_SCYTHE_ATTACK2;
    public static AnimationAccessor<BasicAttackAnimation> BRONZE_SCYTHE_ATTACK3;
    public static AnimationAccessor<BasicAttackAnimation> BRONZE_SCYTHE_ATTACK4;

    // CRESCENDO

    public static AnimationAccessor<StaticAnimation> CRESCENDO_IDLE;
    public static AnimationAccessor<BasicAttackAnimation> CRESCENDO_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> CRESCENDO_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> CRESCENDO_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> CRESCENDO_AUTO4;
    public static AnimationAccessor<DashAttackAnimation> CRESCENDO_DASH;
    public static AnimationAccessor<AirSlashAnimation> CRESCENDO_AIRSLASH;

    // ECLIPSE

    public static AnimationAccessor<StaticAnimation> ECLIPSE_IDLE;
    public static AnimationAccessor<BasicAttackAnimation> ECLIPSE_ATTACK1;
    public static AnimationAccessor<BasicAttackAnimation> ECLIPSE_ATTACK2;
    public static AnimationAccessor<BasicAttackAnimation> ECLIPSE_ATTACK3;

    // GRIMM
    public static AnimationAccessor<StaticAnimation> GRIMM_IDLE;
    public static AnimationAccessor<BasicAttackAnimation> GRIMM_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> GRIMM_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> GRIMM_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> GRIMM_AUTO4;
    public static AnimationAccessor<DashAttackAnimation> GRIMM_DASH;
    public static AnimationAccessor<BasicAttackAnimation> GRIMM_AIRSLASH;
    public static AnimationAccessor<AttackAnimation> TREMENDOUS_RETALIATION;


    // FLORETT

    public static AnimationAccessor<StaticAnimation> FLORETT_IDLE;
    public static AnimationAccessor<BasicAttackAnimation> FLORETT_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> FLORETT_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> FLORETT_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> FLORETT_AUTO4;

    public static AnimationAccessor<StaticAnimation> FLORETT_DUAL_IDLE;
    public static AnimationAccessor<StaticAnimation> FLORETT_DUAL_WALK;
    public static AnimationAccessor<StaticAnimation> FLORETT_DUAL_GUARD;
    public static AnimationAccessor<GuardAnimation> FLORETT_DUAL_GUARD_HIT;
    public static AnimationAccessor<ActionAnimation> FLORETT_DUAL_PARRY1;
    public static AnimationAccessor<ActionAnimation> FLORETT_DUAL_PARRY2;
    public static AnimationAccessor<LongHitAnimation> FLORETT_DUAL_NEUTRALIZED;
    public static AnimationAccessor<BasicAttackAnimation> FLORETT_DUAL_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> FLORETT_DUAL_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> FLORETT_DUAL_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> FLORETT_DUAL_AIRSLASH;
    public static AnimationAccessor<DashAttackAnimation> FLORETT_DUAL_DASH;
    public static AnimationAccessor<AttackAnimation> PIERCING_STRIKE;
    public static AnimationAccessor<AttackAnimation> WILD_STRIKES;
    public static AnimationAccessor<AttackAnimation> WILD_STRIKES_DUAL;

    // GLORIA

    public static AnimationAccessor<StaticAnimation> GLORIA_IDLE;
    public static AnimationAccessor<StaticAnimation> GLORIA_GUARD;
    public static AnimationAccessor<GuardAnimation> GLORIA_GUARD_HIT;
    public static AnimationAccessor<BasicAttackAnimation> GLORIA_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> GLORIA_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> GLORIA_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> GLORIA_AUTO4;
    public static AnimationAccessor<DashAttackAnimation> GLORIA_DASH;
    public static AnimationAccessor<BasicAttackAnimation> GLORIA_AIRSLASH;


    public static AnimationAccessor<AttackAnimation> GLORIA_SKILL1;
    public static AnimationAccessor<AttackAnimation> GLORIA_SKILL2;
    public static AnimationAccessor<AttackAnimation> GLORIA_SKILL2_B;
    public static AnimationAccessor<AttackAnimation> GLORIA_SKILL3;
    public static AnimationAccessor<AttackAnimation> GLORIA_SKILL3_B;
    public static AnimationAccessor<AttackAnimation> GLORIA_SKILL4;
    public static AnimationAccessor<AttackAnimation> GLORIA_DASH_SKILL;
    public static AnimationAccessor<AttackAnimation> GLORIA_AIRSLASH_SKILL;
    public static AnimationAccessor<AttackAnimation> GLORIA_SHOCKWAVE;
    // HALBERD

    public static AnimationAccessor<StaticAnimation> HALBERD_IDLE;
    public static AnimationAccessor<BasicAttackAnimation> HALBERD_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> HALBERD_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> HALBERD_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> HALBERD_AUTO4;
    public static AnimationAccessor<DashAttackAnimation> HALBERD_DASH;
    public static AnimationAccessor<AttackAnimation> SPEARING_STRIKE;

    // HOOKCLAWS

    public static AnimationAccessor<StaticAnimation> HOOKCLAWS_IDLE;
    public static AnimationAccessor<StaticAnimation> HOOKCLAWS_WALK;
    public static AnimationAccessor<StaticAnimation> HOOKCLAWS_GUARD;
    public static AnimationAccessor<GuardAnimation> HOOKCLAWS_GUARD_HIT;
    public static AnimationAccessor<LongHitAnimation> HOOKCLAWS_NEUTRALIZE;
    public static AnimationAccessor<ActionAnimation> HOOKCLAWS_PARRY1;
    public static AnimationAccessor<ActionAnimation> HOOKCLAWS_PARRY2;
    public static AnimationAccessor<BasicAttackAnimation> HOOKCLAWS_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> HOOKCLAWS_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> HOOKCLAWS_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> HOOKCLAWS_AUTO4;
    public static AnimationAccessor<DashAttackAnimation> HOOKCLAWS_DASH;
    public static AnimationAccessor<BasicAttackAnimation> HOOKCLAWS_AIRSLASH;
    public static AnimationAccessor<AttackAnimation> BEAST_EYE;

    public static AnimationAccessor<StaticAnimation> HOOKCLAWS_ONEHAND_IDLE;
    public static AnimationAccessor<BasicAttackAnimation> HOOKCLAWS_ONEHAND_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> HOOKCLAWS_ONEHAND_AUTO2;
    public static AnimationAccessor<DashAttackAnimation> HOOKCLAWS_ONEHAND_DASH;
    public static AnimationAccessor<BasicAttackAnimation> HOOKCLAWS_ONEHAND_AIRSLASH;

    // HORUS
    public static AnimationAccessor<StaticAnimation> HORUS_IDLE;
    public static AnimationAccessor<StaticAnimation> HORUS_WALK;
    public static AnimationAccessor<StaticAnimation> HORUS_RUN;
    public static AnimationAccessor<ActionAnimation> HORUS_PARRY1;
    public static AnimationAccessor<ActionAnimation> HORUS_PARRY2;
    public static AnimationAccessor<ActionAnimation> HORUS_PARRY3;
    public static AnimationAccessor<StaticAnimation> HORUS_GUARD;
    public static AnimationAccessor<GuardAnimation> HORUS_GUARD_HIT;

    public static AnimationAccessor<AttackAnimation> HORUS_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> HORUS_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> HORUS_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> HORUS_AUTO4;



    // IRON FIST

    public static AnimationAccessor<StaticAnimation> IRON_FIST_IDLE;
    public static AnimationAccessor<StaticAnimation> IRON_FIST_WALK;
    public static AnimationAccessor<LongHitAnimation> IRON_FIST_GUARD_BREAK;
    public static AnimationAccessor<StaticAnimation> IRON_FIST_GUARD;
    public static AnimationAccessor<GuardAnimation> IRON_FIST_GUARD_HIT;

    public static AnimationAccessor<BasicAttackAnimation> IRON_FIST_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> IRON_FIST_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> IRON_FIST_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> IRON_FIST_AUTO4;
    public static AnimationAccessor<BasicAttackAnimation> IRON_FIST_AUTO5;
    public static AnimationAccessor<DashAttackAnimation> IRON_FIST_DASH;
    public static AnimationAccessor<BasicAttackAnimation> IRON_FIST_AIRSLASH;
    public static AnimationAccessor<AttackAnimation> POWERFUL_KICK;


    // IUDEX GUNDYR'S HALBERD
    public static AnimationAccessor<StaticAnimation> IUDEX_HALBERD_IDLE;
    public static AnimationAccessor<StaticAnimation> IUDEX_HALBERD_WALK;
    public static AnimationAccessor<StaticAnimation> IUDEX_HALBERD_RUN;
    public static AnimationAccessor<BasicAttackAnimation> IUDEX_HALBERD_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> IUDEX_HALBERD_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> IUDEX_HALBERD_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> IUDEX_HALBERD_AUTO4;
    public static AnimationAccessor<BasicAttackAnimation> IUDEX_HALBERD_AIRSLASH;
    public static AnimationAccessor<DashAttackAnimation> IUDEX_HALBERD_DASH;
    public static AnimationAccessor<AttackAnimation> CHAMPIONS_MIGHT;


    // KNIFE

    public static AnimationAccessor<StaticAnimation> KNIFE_ONEHAND_IDLE;
    public static AnimationAccessor<StaticAnimation> KNIFE_DUAL_IDLE;
    public static AnimationAccessor<BasicAttackAnimation> KNIFE_ONEHAND_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> KNIFE_ONEHAND_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> KNIFE_ONEHAND_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> KNIFE_ONEHAND_AUTO4;
    public static AnimationAccessor<BasicAttackAnimation> KNIFE_ONEHAND_AUTO5;
    public static AnimationAccessor<AttackAnimation> SHARP_STABS;
    public static AnimationAccessor<BasicAttackAnimation> KNIFE_DUAL_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> KNIFE_DUAL_AUTO2;

    public static AnimationAccessor<DashAttackAnimation> KNIFE_DUAL_DASH;
    public static AnimationAccessor<AirSlashAnimation> KNIFE_DUAL_AIRSLASH;
    public static AnimationAccessor<AttackAnimation> WHIRLWIND;

    // LIGHTGREATSWORD x SWORD

    public static AnimationAccessor<StaticAnimation> LIGHTGREATSWORD_SWORD_IDLE;
    public static AnimationAccessor<StaticAnimation> LIGHTGREATSWORD_SWORD_WALK;
    public static AnimationAccessor<StaticAnimation> LIGHTGREATSWORD_SWORD_RUN;
    public static AnimationAccessor<BasicAttackAnimation> LIGHTGREATSWORD_SWORD_ATT1;
    public static AnimationAccessor<BasicAttackAnimation> LIGHTGREATSWORD_SWORD_ATT2;
    public static AnimationAccessor<BasicAttackAnimation> LIGHTGREATSWORD_SWORD_ATT3;
    public static AnimationAccessor<BasicAttackAnimation> LIGHTGREATSWORD_SWORD_ATT4;
    public static AnimationAccessor<AirSlashAnimation> LIGHTGREATSWORD_SWORD_AIRSLASH;

    // MESSER

    public static AnimationAccessor<StaticAnimation> MESSER_DUAL_IDLE;
    public static AnimationAccessor<StaticAnimation> MESSER_IDLE;
    public static AnimationAccessor<BasicAttackAnimation> MESSER_DUAL_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> MESSER_DUAL_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> MESSER_DUAL_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> MESSER_ONEHANDED_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> MESSER_ONEHANDED_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> MESSER_ONEHANDED_AUTO3;

    // MILDAY

    public static AnimationAccessor<StaticAnimation> MILADY_ONEHAND_IDLE;
    public static AnimationAccessor<StaticAnimation> MILADY_DUAL_IS_IDLE;
    public static AnimationAccessor<StaticAnimation> MILADY_TWOHANDED_IS_IDLE;
    public static AnimationAccessor<StaticAnimation> MILADY_TWOHANDED_WALK;
    public static AnimationAccessor<StaticAnimation> MILADY_SPECIAL_WALK;
    public static AnimationAccessor<StaticAnimation> MILADY_WALK;
    public static AnimationAccessor<BasicAttackAnimation> MILADY_ONEHAND_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> MILADY_ONEHAND_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> MILADY_ONEHAND_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> MILADY_ONEHAND_AUTO4;
    public static AnimationAccessor<BasicAttackAnimation> MILADY_ONEHAND_AUTO5;
    public static AnimationAccessor<DashAttackAnimation> MILADY_ONEHAND_DASH;
    public static AnimationAccessor<AirSlashAnimation> MILADY_ONEHAND_AIRSLASH;
    public static AnimationAccessor<StaticAnimation> MILADY_SPECIAL_IDLE;
    public static AnimationAccessor<StaticAnimation> MILADY_ONEHANDED_RUN;
    public static AnimationAccessor<BasicAttackAnimation> MILADY_TWOHANDED_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> MILADY_TWOHANDED_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> MILADY_TWOHANDED_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> MILADY_TWOHANDED_AUTO4;
    public static AnimationAccessor<DashAttackAnimation> MILADY_TWOHANDED_DASH;
    public static AnimationAccessor<DashAttackAnimation> MILADY_DASH_NEW;
    public static AnimationAccessor<AirSlashAnimation> MILADY_TWOHANDED_AIRSLASH;
    public static AnimationAccessor<AttackAnimation> MILADY_KNUCKLE_INNATE;
    public static AnimationAccessor<AttackAnimation> KNAUFSCHLAG;
    public static AnimationAccessor<AttackAnimation> PIERCING_FANG;
    public static AnimationAccessor<AttackAnimation> FURIOUS_CUT;
    public static AnimationAccessor<AttackAnimation> IMPAILING_THRUST;

    public static AnimationAccessor<BasicAttackAnimation> MILADY_DUAL_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> MILADY_DUAL_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> MILADY_DUAL_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> MILADY_DUAL_AUTO4;
    public static AnimationAccessor<BasicAttackAnimation> MILADY_DUAL_AUTO5;
    public static AnimationAccessor<DashAttackAnimation> MILADY_DUAL_DASH;
    public static AnimationAccessor<AirSlashAnimation> MILADY_DUAL_AIRSLASH;

    public static AnimationAccessor<BasicAttackAnimation> MILADY_SPECIAL_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> MILADY_SPECIAL_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> MILADY_SPECIAL_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> MILADY_SPECIAL_AUTO4;
    public static AnimationAccessor<BasicAttackAnimation> MILADY_SPECIAL_AUTO5;
    public static AnimationAccessor<DashAttackAnimation> MILADY_SPECIAL_DASH;

    // NIGHTINGALE

    public static AnimationAccessor<StaticAnimation> NIGHTINGALE_IDLE;

    public static AnimationAccessor<BasicAttackAnimation> NIGHTINGALE_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> NIGHTINGALE_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> NIGHTINGALE_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> NIGHTINGALE_AUTO4;
    public static AnimationAccessor<DashAttackAnimation> NIGHTINGALE_DASH;
    public static AnimationAccessor<DashAttackAnimation> NIGHTINGALE_DASH_NEW;
    public static AnimationAccessor<BasicAttackAnimation> NIGHTINGALE_AIRSLASH;
    public static AnimationAccessor<AttackAnimation> SUPREME_LIGHTNING;


    // POLEBLADE


    public static AnimationAccessor<StaticAnimation> POLEBLADE_IDLE;
    public static AnimationAccessor<StaticAnimation> POLEBLADE_WALK;
    public static AnimationAccessor<StaticAnimation> POLEBLADE_GUARD;
    public static AnimationAccessor<GuardAnimation> POLEBLADE_GUARD_HIT;
    public static AnimationAccessor<ActionAnimation> POLEBLADE_PARRY1;
    public static AnimationAccessor<ActionAnimation> POLEBLADE_PARRY2;
    public static AnimationAccessor<LongHitAnimation> POLEBLADE_NEUTRALIZE;

    public static AnimationAccessor<BasicAttackAnimation> POLEBLADE_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> POLEBLADE_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> POLEBLADE_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> POLEBLADE_AUTO4;
    public static AnimationAccessor<BasicAttackAnimation> POLEBLADE_AIRSLASH;
    public static AnimationAccessor<DashAttackAnimation> POLEBLADE_DASH;
    public static AnimationAccessor<AttackAnimation> BLOOD_DANCE;
    public static AnimationAccessor<BasicAttackAnimation> BLOOD_DANCE_1;
    public static AnimationAccessor<BasicAttackAnimation> BLOOD_DANCE_2;
    public static AnimationAccessor<BasicAttackAnimation> BLOOD_DANCE_3;
    public static AnimationAccessor<BasicAttackAnimation> BLOOD_DANCE_3B;
    public static AnimationAccessor<BasicAttackAnimation> BLOOD_DANCE_4;
    public static AnimationAccessor<BasicAttackAnimation> BLOOD_DANCE_DASH;
    public static AnimationAccessor<BasicAttackAnimation> BLOOD_DANCE_AIRSLASH;


    // REVENANT
    public static AnimationAccessor<StaticAnimation> REVENANT_IDLE;
    public static AnimationAccessor<StaticAnimation> REVENANT_WALK;
    public static AnimationAccessor<BasicAttackAnimation> REVENANT_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> REVENANT_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> REVENANT_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> REVENANT_AUTO4;

    // RITUS DAGGERS

    public static AnimationAccessor<StaticAnimation> RITUS_DAGGER_GUARD;
    public static AnimationAccessor<StaticAnimation> RITUS_DAGGER_DUAL_WALK;
    public static AnimationAccessor<LongHitAnimation> RITUS_DAGGER_NEUTRALIZED;
    public static AnimationAccessor<GuardAnimation> RITUS_DAGGER_GUARD_HIT;
    public static AnimationAccessor<ActionAnimation> RITUS_DAGGER_PARRY1;
    public static AnimationAccessor<ActionAnimation> RITUS_DAGGER_PARRY2;

    public static AnimationAccessor<BasicAttackAnimation> NIGHT_RITUS_DAGGER_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> NIGHT_RITUS_DAGGER_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> NIGHT_RITUS_DAGGER_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> NIGHT_RITUS_DAGGER_AUTO4;
    public static AnimationAccessor<DashAttackAnimation> NIGHT_RITUS_DAGGER_DASH;
    public static AnimationAccessor<LongHitAnimation> SEPUKKU;

    public static AnimationAccessor<StaticAnimation> RITUS_DAGGER_ONEHANDED_IDLE;

    public static AnimationAccessor<StaticAnimation> BLOOD_RITUS_DAGGER_WALK;
    public static AnimationAccessor<BasicAttackAnimation> BLOOD_RITUS_DAGGER_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> BLOOD_RITUS_DAGGER_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> BLOOD_RITUS_DAGGER_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> BLOOD_RITUS_DAGGER_AUTO4;
    public static AnimationAccessor<BasicAttackAnimation> BLOOD_RITUS_DAGGER_AUTO5;
    public static AnimationAccessor<DashAttackAnimation> BLOOD_RITUS_DAGGER_DASH;
    public static AnimationAccessor<AttackAnimation> BLOOD_RITUS_DAGGER_AIRSLASH;

    public static AnimationAccessor<StaticAnimation> RITUS_DAGGER_DUAL_IDLE;
    public static AnimationAccessor<BasicAttackAnimation> RITUS_DAGGER_DUAL_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> RITUS_DAGGER_DUAL_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> RITUS_DAGGER_DUAL_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> RITUS_DAGGER_DUAL_AUTO4;
    public static AnimationAccessor<BasicAttackAnimation> RITUS_DAGGER_DUAL_AIRSLASH;
    public static AnimationAccessor<DashAttackAnimation> RITUS_DAGGER_DUAL_DASH;
    public static AnimationAccessor<AttackAnimation> TORNADO;

    // RUSTY AXE (LUMBERJACK'S AXE)

    public static AnimationAccessor<StaticAnimation> RUSTY_AXE_IDLE;
    public static AnimationAccessor<BasicAttackAnimation> RUSTY_AXE_ATTACK1;
    public static AnimationAccessor<BasicAttackAnimation> RUSTY_AXE_ATTACK2;
    public static AnimationAccessor<BasicAttackAnimation> RUSTY_AXE_ATTACK3;
    public static AnimationAccessor<BasicAttackAnimation> RUSTY_AXE_ATTACK4;
    public static AnimationAccessor<DashAttackAnimation> RUSTY_AXE_DASH;
    public static AnimationAccessor<AirSlashAnimation> RUSTY_AXE_AIRSLASH;

    // SABER

    public static AnimationAccessor<StaticAnimation> SABER_IDLE;
    public static AnimationAccessor<BasicAttackAnimation> SABER_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> SABER_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> SABER_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> SABER_AUTO4;
    public static AnimationAccessor<BasicAttackAnimation> SABER_AUTO5;
    public static AnimationAccessor<BasicAttackAnimation> SABER_AUTO6;
    public static AnimationAccessor<DashAttackAnimation> SABER_DASH;
    public static AnimationAccessor<BasicAttackAnimation> SABER_AIRSLASH;

    // SAW

    public static AnimationAccessor<StaticAnimation> SAW_IDLE;
    public static AnimationAccessor<BasicAttackAnimation> SAW_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> SAW_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> SAW_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> SAW_AUTO4;

   // GREAT_SCYTHE

    public static AnimationAccessor<StaticAnimation> SCYTHE_IDLE;
    public static AnimationAccessor<BasicAttackAnimation> SCYTHE_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> SCYTHE_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> SCYTHE_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> SCYTHE_AUTO4;
    public static AnimationAccessor<AttackAnimation> GREATER_HARVEST;


    // SICKLE

    public static AnimationAccessor<StaticAnimation> SICKLE_ONEHAND_IDLE;
    public static AnimationAccessor<StaticAnimation> SICKLE_ONEHAND_WALK;
    public static AnimationAccessor<StaticAnimation> SICKLE_ONEHAND_RUN;
    public static AnimationAccessor<AttackAnimation> QUICKSTEP_FORWARD;
    public static AnimationAccessor<StaticAnimation> SICKLE_DUAL_IDLE;
    public static AnimationAccessor<BasicAttackAnimation> SICKLE_ONEHAND_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> SICKLE_ONEHAND_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> SICKLE_ONEHAND_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> SICKLE_ONEHAND_AUTO4;
    public static AnimationAccessor<DashAttackAnimation> SICKLE_ONEHAND_DASH;
    public static AnimationAccessor<BasicAttackAnimation> SICKLE_ONEHAND_AIRSLASH;
    public static AnimationAccessor<BasicAttackAnimation> SICKLE_DUAL_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> SICKLE_DUAL_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> SICKLE_DUAL_AUTO3;
    public static AnimationAccessor<DashAttackAnimation> SICKLE_DUAL_DASH;
    public static AnimationAccessor<AttackAnimation> QUICK_RUSH;

    // TWINBLADE

    public static AnimationAccessor<StaticAnimation> TWINBLADE_IDLE;
    public static AnimationAccessor<StaticAnimation> TWINBLADE_WALK;
    public static AnimationAccessor<BasicAttackAnimation> TWINBLADE_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> TWINBLADE_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> TWINBLADE_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> TWINBLADE_AUTO4;
    public static AnimationAccessor<BasicAttackAnimation> TWINBLADE_AUTO5;
    public static AnimationAccessor<DashAttackAnimation> TWINBLADE_DASH;
    public static AnimationAccessor<AttackAnimation> TWINBLADE_AIRSLASH;
    public static AnimationAccessor<AttackAnimation> BOLD_CONFIDENCE;

    // VITREUS

    public static AnimationAccessor<StaticAnimation> VITR_IDLE;
    public static AnimationAccessor<StaticAnimation> VITR_WALK;
    public static AnimationAccessor<AttackAnimation> INCISURA_VITREA;
    public static AnimationAccessor<BasicAttackAnimation> VITR_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> VITR_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> VITR_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> VITR_AUTO4;
    public static AnimationAccessor<DashAttackAnimation> VITR_DASH;

    // WARSICKLE

    public static AnimationAccessor<StaticAnimation> WARSICKLE_IDLE;
    public static AnimationAccessor<BasicAttackAnimation> WARSICKLE_AUTO1;
    public static AnimationAccessor<BasicAttackAnimation> WARSICKLE_AUTO2;
    public static AnimationAccessor<BasicAttackAnimation> WARSICKLE_AUTO3;
    public static AnimationAccessor<BasicAttackAnimation> WARSICKLE_AUTO4;

   //=====================================================================================


    // MISC
    public static AnimationAccessor<StaticAnimation> TPOSE;
    public static AnimationAccessor<AttackAnimation> WRAITH;
    public static AnimationAccessor<BasicAttackAnimation> TRAIL_TEST;
    public static AnimationAccessor<ActionAnimation> TCH_I_MISSED;
    public static AnimationAccessor<LongHitAnimation> PLS_NOOOO_DONT_KEBAB_MEEE;
    public static AnimationAccessor<GrapplingAttackAnimation> GET_KEBABed_MuAHAHAHA;
    public static AnimationAccessor<GrapplingTryAnimation> IM_GONNA_KEBAB_YOUUUU;

    //=====================================================================================

    public static void build(AnimationManager.AnimationBuilder builder) {
        Armatures.ArmatureAccessor<HumanoidArmature> biped = Armatures.BIPED;

        ATHENA_ATTACK1 = builder.nextAccessor("biped/combat/athena_attack1", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.21f, 0.4f, 0.7f, 0.5f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        ,
                        new AttackAnimation.Phase(0.5f, 0.374f, 0.55f, 0.7f, 0.7f, 13.51f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.42F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );
        ATHENA_ATTACK2 = builder.nextAccessor("biped/combat/athena_attack2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.26f, 0.35f, 0.7f, 0.5f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        ,
                        new AttackAnimation.Phase(0.6f, 0.374f, 0.48f, 0.55f, 0.7f, 13.51f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.42F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );
        ATHENA_ATTACK3 = builder.nextAccessor("biped/combat/athena_attack3", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.38f, 0.45f, 0.9f, 0.5f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        ,
                        new AttackAnimation.Phase(0.55f, 0.2f, 0.55f, 0.65f, 0.9f, 0.75f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F)),

                        new AttackAnimation.Phase(0.75f, 0.2f, 0.78f, 0.9f, 0.9f, 13.51f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.42F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );
        ATHENA_ATTACK4 = builder.nextAccessor("biped/combat/athena_attack4", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.2f, 0.55f, 0.65f, 0.8f, 13.51f, InteractionHand.MAIN_HAND, biped.get().toolR, DawnDayCollider.KNIFE_BIGGER)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.4F))
                                .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.42F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );
        ATHENA_DASH = builder.nextAccessor("biped/combat/athena_dash", (accessor) ->
                new DashAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.2f, 0.38f, 0.6f, 1.1f, 13.51f, InteractionHand.MAIN_HAND, biped.get().toolR, DawnDayCollider.KNIFE_BIGGER)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)

                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.42F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );
        ATHENA_AIRSLASH = builder.nextAccessor("biped/combat/athena_airslash", (accessor) ->
                new AirSlashAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.2f, 0.32f, 0.5f, 1.1f, 13.51f, InteractionHand.MAIN_HAND, biped.get().toolR, DawnDayCollider.KNIFE_BIGGER)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)

                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.42F)
                        .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME,TimePairList.create(0f,0.32f))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        WRAITH = builder.nextAccessor("biped/skill/wraith", (accessor) ->
                new AttackAnimation(0.12f, 3.4F, 3.45F, 3.5F, 3.7F, DawnDayCollider.GLORIA_ULTIMATE, biped.get().rootJoint, accessor, biped)
                        .addProperty(AttackPhaseProperty.IMPACT_MODIFIER,ValueModifier.setter(12f))
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.setter(21f))
                        .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER,ValueModifier.setter(21f))
                        .addProperty(AttackPhaseProperty.SWING_SOUND,EpicFightSounds.WHOOSH.get())
                        .addProperty(AttackPhaseProperty.HIT_SOUND,SoundEvents.WITHER_HURT)
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER,ValueModifier.setter(14f))
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .newConditionalTimePair((entitypatch) -> entitypatch.getOriginal().isUsingItem() ? 0 : 1, 0.0F, Float.MAX_VALUE)
                        .addConditionalState(0, EntityState.UPDATE_LIVING_MOTION, false)
                        .addConditionalState(1, EntityState.UPDATE_LIVING_MOTION, true)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(0.22f, (e, s, p) ->
                                                e.getOriginal().level().playSound(
                                                        null,
                                                        e.getOriginal().blockPosition(),
                                                        SoundEvents.AMBIENT_CRIMSON_FOREST_MOOD.get(),
                                                        SoundSource.PLAYERS,
                                                        2.8F,
                                                        1.1F
                                                )

                                        , AnimationEvent.Side.SERVER))
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(0.52f, (e, s, p) ->
                                                e.getOriginal().level().playSound(
                                                        null,
                                                        e.getOriginal().blockPosition(),
                                                        SoundEvents.PORTAL_TRIGGER,
                                                        SoundSource.PLAYERS,
                                                        1.2F,
                                                        1.2F
                                                )

                                        , AnimationEvent.Side.SERVER))
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(3.2f, (e, s, p) ->
                                                e.getOriginal().level().playSound(
                                                        null,
                                                        e.getOriginal().blockPosition(),
                                                        SoundEvents.ILLUSIONER_CAST_SPELL,
                                                        SoundSource.PLAYERS,
                                                        2.8F,
                                                        1.2F
                                                )

                                        , AnimationEvent.Side.SERVER))
                        .addEvents(
                                AnimationEvent.InPeriodEvent.create(0.4F, 3.4F, (e, self, params) -> {
                                    LivingEntity entity = e.getOriginal();
                                    if (entity == null) return;

                                    var viewer = Minecraft.getInstance().player;
                                    if (viewer == null) return;

                                    Vec3 handPos = JointTrack.getJointWithTranslation(
                                            viewer, entity, new Vec3f(0.0F, 0.0F, 0.0F), Armatures.BIPED.get().toolL);
                                    if (handPos == null) return;

                                    spawnAbsorb(entity.level(), entity.getRandom(), handPos,
                                            ParticleTypes.ENCHANT, 4, 1.0D, 2.5D);
                                }, AnimationEvent.Side.CLIENT)
                        )
                        .addEvents(
                                AnimationEvent.InPeriodEvent.create(0.4F, 3.4F, (e, self, params) -> {
                                    LivingEntity entity = e.getOriginal();
                                    if (entity == null) return;

                                    var viewer = Minecraft.getInstance().player;
                                    if (viewer == null) return;

                                    Vec3 handPos = JointTrack.getJointWithTranslation(
                                            viewer, entity, new Vec3f(0.0F, 0.0F, 0.0F), Armatures.BIPED.get().toolL);
                                    if (handPos == null) return;

                                    spawnEmit(entity.level(), entity.getRandom(), handPos,
                                            ParticleTypes.PORTAL, 3, 0.8D, 2.0D);
                                }, AnimationEvent.Side.CLIENT)
                        )
                        .addEvents(
                                AnimationEvent.InPeriodEvent.create(
                                        0.1F, 3.2F,
                                        (e, self, params) -> {

                                            LivingEntity entity = e.getOriginal();
                                            if (entity == null) return;

                                            var renderer = Minecraft.getInstance().player;
                                            if (renderer == null) return;

                                            int warpedCount = 15;

                                            for (int i = 0; i < warpedCount; i++) {

                                                double offsetX =
                                                        (entity.getRandom().nextDouble() - 0.5D) * 5.0D;

                                                double offsetZ =
                                                        (entity.getRandom().nextDouble() - 0.5D) * 5.0D;

                                                double x = entity.getX() + offsetX;
                                                double z = entity.getZ() + offsetZ;

                                                double y = entity.getY() + 0.1D;

                                                entity.level().addParticle(
                                                        ParticleTypes.WARPED_SPORE,
                                                        x, y, z,
                                                        0.0D,
                                                        0.03D + entity.getRandom().nextDouble() * 0.04D,
                                                        0.0D
                                                );
                                            }
                                        },
                                        AnimationEvent.Side.CLIENT
                                )
                        )
                        .addEvents(
                                AnimationEvent.InPeriodEvent.create(
                                        3.2F, 3.5F,
                                        (e, self, params) -> {

                                            LivingEntity entity = e.getOriginal();
                                            if (entity == null) return;

                                            var renderer = Minecraft.getInstance().player;
                                            if (renderer == null) return;

                                            Vec3 handPos = JointTrack.getJointWithTranslation(
                                                    renderer,
                                                    entity,
                                                    new Vec3f(0.0F, 0.0F, 0.0F),
                                                    Armatures.BIPED.get().toolL
                                            );

                                            if (handPos != null) {

                                                int particleCount = 1;

                                                for (int i = 0; i < particleCount; i++) {

                                                    double offsetX = entity.getRandom().nextGaussian() * 0.2D;
                                                    double offsetY = entity.getRandom().nextGaussian() * 0.1D;
                                                    double offsetZ = entity.getRandom().nextGaussian() * 0.2D;

                                                    double motionX = entity.getRandom().nextGaussian() * 12.0D;
                                                    double motionY = entity.getRandom().nextGaussian() * 12.0D;
                                                    double motionZ = entity.getRandom().nextGaussian() * 12.0D;

                                                    entity.level().addParticle(
                                                            ParticleTypes.FLASH,

                                                            handPos.x + offsetX,
                                                            handPos.y + offsetY,
                                                            handPos.z + offsetZ,

                                                            motionX,
                                                            motionY,
                                                            motionZ
                                                    );
                                                }
                                            }
                                        },
                                        AnimationEvent.Side.CLIENT
                                )
                        )
        );
        ATHENA_IDLE = builder.nextAccessor("biped/living/athena_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));
        ATHENA_WALK = builder.nextAccessor("biped/living/athena_walk", ac ->
                new StaticAnimation(0.12F, true, ac, biped));
        ATHENA_RUN = builder.nextAccessor("biped/living/athena_run", ac ->
                new StaticAnimation(0.12F, true, ac, biped));
        ATHENA_JUMP = builder.nextAccessor("biped/living/athena_jump", ac ->
                new StaticAnimation(0.12F, false, ac, biped));
        ATHENA_KNEEL = builder.nextAccessor("biped/living/athena_kneel", ac ->
                new StaticAnimation(0.12F, true, ac, biped));
        ATHENA_SNEAK = builder.nextAccessor("biped/living/athena_sneak", ac ->
                new StaticAnimation(0.12F, true, ac, biped));
        MESSER_DUAL_IDLE = builder.nextAccessor("biped/living/messer_dual_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        CRESCENDO_IDLE = builder.nextAccessor("biped/living/crescendo_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        BRONZE_SCYTHE_IDLE = builder.nextAccessor("biped/living/bronze_scythe_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));
        BRONZE_SCYTHE_KNEEL = builder.nextAccessor("biped/living/bronze_scythe_kneel", ac ->
                new StaticAnimation(0.12F, true, ac, biped));
        BRONZE_SCYTHE_WALK = builder.nextAccessor("biped/living/bronze_scythe_walk", ac ->
                new StaticAnimation(0.12F, true, ac, biped));
        BRONZE_SCYTHE_RUN = builder.nextAccessor("biped/living/bronze_scythe_run", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        TWINBLADE_IDLE = builder.nextAccessor("biped/living/twinblade_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        TWINBLADE_WALK = builder.nextAccessor("biped/living/twinblade_walk", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        GLORIA_IDLE = builder.nextAccessor("biped/living/gloria_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        GLORIA_GUARD = builder.nextAccessor("biped/living/gloria_guard", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        GLORIA_GUARD_HIT = builder.nextAccessor("biped/living/gloria_guard_hit", ac ->
                new GuardAnimation(0.12F, ac, biped)
                        .addEvents(AnimationProperty.StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(
                                (e, s, p) -> GloriaGuardParticles.spawnShield(e.getOriginal()),
                                AnimationEvent.Side.CLIENT
                        ))
        );

        REVENANT_IDLE = builder.nextAccessor("biped/living/revenant_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        REVENANT_WALK = builder.nextAccessor("biped/living/revenant_walk", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        HORUS_IDLE = builder.nextAccessor("biped/living/horus_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        HORUS_GUARD = builder.nextAccessor("biped/living/horus_guard", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        HORUS_GUARD_HIT = builder.nextAccessor("biped/living/horus_guard_hit", ac ->
                new GuardAnimation(0.12F, ac, biped));

        HORUS_PARRY1 = builder.nextAccessor("biped/living/horus_parry1", ac ->
                new ActionAnimation(0.12F, ac, biped));

        HORUS_PARRY2 = builder.nextAccessor("biped/living/horus_parry2", ac ->
                new ActionAnimation(0.12F, ac, biped));

        HORUS_PARRY3 = builder.nextAccessor("biped/living/horus_parry3", ac ->
                new ActionAnimation(0.12F, ac, biped));

        LIGHTGREATSWORD_SWORD_IDLE = builder.nextAccessor("biped/living/lg_sw_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        LIGHTGREATSWORD_SWORD_WALK = builder.nextAccessor("biped/living/lg_sw_walk", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        LIGHTGREATSWORD_SWORD_RUN = builder.nextAccessor("biped/living/lg_sw_run", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        NIGHTINGALE_IDLE = builder.nextAccessor("biped/living/nightingale_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        VITR_WALK = builder.nextAccessor("biped/living/vitreus_walk", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        IUDEX_HALBERD_IDLE = builder.nextAccessor("biped/living/iudex_halberd_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        IUDEX_HALBERD_WALK = builder.nextAccessor("biped/living/iudex_halberd_walk", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        IUDEX_HALBERD_RUN = builder.nextAccessor("biped/living/iudex_halberd_run", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        POLEBLADE_IDLE = builder.nextAccessor("biped/living/poleblade_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        POLEBLADE_GUARD = builder.nextAccessor("biped/living/poleblade_guard", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        SCYTHE_IDLE = builder.nextAccessor("biped/living/scythe_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        POLEBLADE_GUARD_HIT = builder.nextAccessor("biped/living/poleblade_guard_hit", ac ->
                new GuardAnimation(0.12F, ac, biped));

        POLEBLADE_PARRY1 = builder.nextAccessor("biped/living/poleblade_parry1", ac ->
                new ActionAnimation(0.12F, ac, biped));

        POLEBLADE_PARRY2 = builder.nextAccessor("biped/living/poleblade_parry2", ac ->
                new ActionAnimation(0.12F, ac, biped));

        WARSICKLE_IDLE = builder.nextAccessor("biped/living/warsickle_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        SICKLE_ONEHAND_IDLE = builder.nextAccessor("biped/living/sickle_onehand_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        SICKLE_ONEHAND_WALK = builder.nextAccessor("biped/living/sickle_onehand_walk", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        SICKLE_ONEHAND_RUN = builder.nextAccessor("biped/living/sickle_onehand_run", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        VITR_IDLE = builder.nextAccessor("biped/living/vit_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        RUSTY_AXE_IDLE = builder.nextAccessor("biped/living/rusty_axe_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        HOOKCLAWS_IDLE = builder.nextAccessor("biped/living/hookclaws_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        HOOKCLAWS_ONEHAND_IDLE = builder.nextAccessor("biped/living/hookclaws_onehand_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        HOOKCLAWS_WALK = builder.nextAccessor("biped/living/hookclaws_walk", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        GRIMM_IDLE = builder.nextAccessor("biped/living/grimm_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        HOOKCLAWS_GUARD = builder.nextAccessor("biped/living/hookclaws_guard", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        HOOKCLAWS_GUARD_HIT = builder.nextAccessor("biped/living/hookclaws_guard_hit", ac ->
                new GuardAnimation(0.12F, ac, biped));

        HOOKCLAWS_PARRY1 = builder.nextAccessor("biped/living/hookclaws_parry1", ac ->
                new ActionAnimation(0.12F, ac, biped));

        HOOKCLAWS_PARRY2 = builder.nextAccessor("biped/living/hookclaws_parry2", ac ->
                new ActionAnimation(0.12F, ac, biped));

        POLEBLADE_WALK = builder.nextAccessor("biped/living/poleblade_walk", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        ECLIPSE_IDLE = builder.nextAccessor("biped/living/eclipse_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        IRON_FIST_IDLE = builder.nextAccessor("biped/living/iron_fist_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        NAILBAT_DUAL_IDLE = builder.nextAccessor("biped/living/nailbat_dual_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        NAILBAT_DUAL_WALK = builder.nextAccessor("biped/living/nailbat_dual_walk", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        NAILBAT_DUAL_RUN = builder.nextAccessor("biped/living/nailbat_dual_run", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        IRON_FIST_WALK = builder.nextAccessor("biped/living/iron_fist_walk", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        FLORETT_DUAL_WALK = builder.nextAccessor("biped/living/florett_dual_walk", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        FLORETT_DUAL_GUARD = builder.nextAccessor("biped/living/florett_dual_guard", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        FLORETT_DUAL_GUARD_HIT = builder.nextAccessor("biped/living/florett_dual_guard_hit", ac ->
                new GuardAnimation(0.12F, ac, biped));

        FLORETT_DUAL_PARRY1 = builder.nextAccessor("biped/living/florett_dual_parry1", ac ->
                new ActionAnimation(0.12F, ac, biped));

        FLORETT_DUAL_PARRY2 = builder.nextAccessor("biped/living/florett_dual_parry2", ac ->
                new ActionAnimation(0.12F, ac, biped));

        IRON_FIST_GUARD = builder.nextAccessor("biped/living/iron_fist_guard", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        IRON_FIST_GUARD_HIT = builder.nextAccessor("biped/living/iron_fist_guard_hit", ac ->
                new GuardAnimation(0.12F, ac, biped));

        RITUS_DAGGER_GUARD = builder.nextAccessor("biped/living/ritus_dagger_guard", ac ->
                new StaticAnimation(0.25F, true, ac, biped));

        RITUS_DAGGER_GUARD_HIT = builder.nextAccessor("biped/living/ritus_dagger_guard_hit", ac ->
                new GuardAnimation(0.12F, ac, biped));

        RITUS_DAGGER_PARRY1 = builder.nextAccessor("biped/living/ritus_dagger_parry1", ac ->
                new ActionAnimation(0.12F, ac, biped));

        HOOKCLAWS_NEUTRALIZE = builder.nextAccessor("biped/living/hookclaws_neutralize", ac ->
                new LongHitAnimation(0.12F, ac, biped)
                        .addEvents(AnimationProperty.StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(
                                (e, s, p) -> {
                                    LivingEntity entity = e.getOriginal();
                                    entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                                            DawnDaySounds.guard_break.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                                }, AnimationEvent.Side.SERVER
                        ))
        );

        FLORETT_DUAL_NEUTRALIZED = builder.nextAccessor("biped/living/florett_dual_neutralized", ac ->
                new LongHitAnimation(0.12F, ac, biped)
                        .addEvents(AnimationProperty.StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(
                                (e, s, p) -> {
                                    LivingEntity entity = e.getOriginal();
                                    entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                                            DawnDaySounds.guard_break.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                                }, AnimationEvent.Side.SERVER
                        ))
        );
        POLEBLADE_NEUTRALIZE = builder.nextAccessor("biped/living/poleblade_neutralize", ac ->
                new LongHitAnimation(0.12F, ac, biped)
                        .addEvents(AnimationProperty.StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(
                                (e, s, p) -> {
                                    LivingEntity entity = e.getOriginal();
                                    entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                                            DawnDaySounds.guard_break.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                                }, AnimationEvent.Side.SERVER
                        ))
        );

        RITUS_DAGGER_NEUTRALIZED = builder.nextAccessor("biped/living/ritus_dagger_neutralized", ac ->
                new LongHitAnimation(0.12F, ac, biped)
                        .addEvents(AnimationProperty.StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(
                                (e, s, p) -> {
                                    LivingEntity entity = e.getOriginal();
                                    entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                                            DawnDaySounds.guard_break.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                                }, AnimationEvent.Side.SERVER
                        ))
        );

        IRON_FIST_GUARD_BREAK = builder.nextAccessor("biped/living/iron_fist_guard_break", ac ->
                new LongHitAnimation(0.12F, ac, biped)
                        .addEvents(AnimationProperty.StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(
                                (e, s, p) -> {
                                    LivingEntity entity = e.getOriginal();
                                    entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                                            DawnDaySounds.guard_break.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                                }, AnimationEvent.Side.SERVER
                        ))
        );

        RITUS_DAGGER_PARRY2 = builder.nextAccessor("biped/living/ritus_dagger_parry2", ac ->
                new ActionAnimation(0.12F, ac, biped));

        RITUS_DAGGER_ONEHANDED_IDLE = builder.nextAccessor("biped/living/ritus_dagger_onehand_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        BLOOD_RITUS_DAGGER_WALK = builder.nextAccessor("biped/living/blood_ritus_dagger_walk", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        RITUS_DAGGER_DUAL_WALK = builder.nextAccessor("biped/living/ritus_dagger_walk", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        RITUS_DAGGER_DUAL_IDLE = builder.nextAccessor("biped/living/ritus_dagger_dual_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        FLORETT_IDLE = builder.nextAccessor("biped/living/florett_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        FLORETT_DUAL_IDLE = builder.nextAccessor("biped/living/florett_dual_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        MESSER_IDLE = builder.nextAccessor("biped/living/messer_onehanded_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));



        TRAIL_TEST = builder.nextAccessor("biped/living/trail_test", (accessor) ->
                new BasicAttackAnimation(0f, 0.05F, 0.25F, 0.3F, 1.43F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 50F));

        BEAST_EYE = builder.nextAccessor("biped/skill/beast_eye", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.50f, 0.45f, 0.95f, 1.6f, 0.95f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.BACKHAND_INNATE)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.setter(0.05f))
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER,ValueModifier.adder(1.0f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND,EpicFightSounds.WHOOSH_BIG.get())
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.HOLD)
                        ,
                        new AttackAnimation.Phase(0.95f, 0.55f, 0.95f, 1.0f, 1.6f, 1.25f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.BEAST_EYE)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.9942f))
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER,ValueModifier.adder(4.57f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND,EpicFightSounds.WHOOSH_SHARP.get())
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.HOLD),

                        new AttackAnimation.Phase(2.75f, 0.55f, 2.81f, 2.85f, 2.6f, 15.75f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.BEAST_EYE)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(2.9542f))
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)

                )
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(0.36f, (e, s, p) ->
                                                e.getOriginal().level().playSound(
                                                        null,
                                                        e.getOriginal().blockPosition(),
                                                        DawnDaySounds.BEAST_EYE_1.get(),
                                                        SoundSource.PLAYERS,
                                                        1.0F,
                                                        1.1F
                                                )

                                        , AnimationEvent.Side.SERVER))
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(0.62f, (e, s, p) ->
                                                e.getOriginal().level().playSound(
                                                        null,
                                                        e.getOriginal().blockPosition(),
                                                        DawnDaySounds.BEAST_EYE_2.get(),
                                                        SoundSource.PLAYERS,
                                                        0.8F,
                                                        1.0F
                                                )

                                        , AnimationEvent.Side.SERVER))
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(2.8f, (e, s, p) ->
                                                e.getOriginal().level().playSound(
                                                        null,
                                                        e.getOriginal().blockPosition(),
                                                        EpicFightSounds.WHOOSH.get(),
                                                        SoundSource.PLAYERS,
                                                        1.3F,
                                                        1.0F
                                                )

                                        , AnimationEvent.Side.SERVER))
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(0.45f, (e, s, p) -> {
                                            var entity = e.getOriginal();
                                            e.getOriginal().level().addParticle(
                                                    ParticleTypes.EXPLOSION,
                                                    entity.getX(),
                                                    entity.getY() + 1.0,
                                                    entity.getZ(),
                                                    0.0, 0.0, 0.0
                                            );
                                        }
                                        , AnimationEvent.Side.CLIENT))
                        .addEvents(AnimationEvent.InTimeEvent.create(
                                0.43F,
                                (entityPatch, animation, params) -> {
                                    var entity = entityPatch.getOriginal();

                                    entity.level().addParticle(
                                            EpicFightParticles.WHITE_AFTERIMAGE.get(),
                                            entity.getX(),
                                            entity.getY(),
                                            entity.getZ(),
                                            Double.longBitsToDouble(entity.getId()),
                                            0.0D,
                                            0.0D
                                    );
                                },
                                AnimationEvent.Side.CLIENT
                        ))
                        .addEvents(
                                AnimationEvent.InPeriodEvent.create(0.4f, 1.1f, (e, s, p) -> {
                                            var entity = e.getOriginal();
                                            int numParticles = 3;
                                            for (int i = 0; i < numParticles; i++) {
                                                if (entity == null) return;

                                                RandomSource random = RandomSource.create();
                                                float L = -0.3F;
                                                float R = 0.3F;
                                                double xOffset = (random.nextDouble() - 0.6) * 0.5;
                                                double yOffset = (random.nextDouble() - random.nextDouble()) * 0.5D;
                                                double zOffset = (random.nextDouble() - 0.5) * 0.5;
                                                Vec3 basePos = getJointWithTranslation(Minecraft.getInstance().player, entity, new Vec3f(0F, -1F, -0.3F), Armatures.BIPED.get().rootJoint);
                                                List<Vec3> positions = new ArrayList<>();
                                                positions.add(getJointWithTranslation(Minecraft.getInstance().player, entity, new Vec3f(L, 0F, 0.6F), Armatures.BIPED.get().head));
                                                positions.add(getJointWithTranslation(Minecraft.getInstance().player, entity, new Vec3f(L, 0.06F, 0.1F), Armatures.BIPED.get().chest));
                                                positions.add(getJointWithTranslation(Minecraft.getInstance().player, entity, new Vec3f(R, 0.06F, 0.1F), Armatures.BIPED.get().chest));
                                                positions.add(getJointWithTranslation(Minecraft.getInstance().player, entity, new Vec3f(0F, 0.6F, 0F), Armatures.BIPED.get().handL));
                                                positions.add(getJointWithTranslation(Minecraft.getInstance().player, entity, new Vec3f(0F, 0.6F, 0F), Armatures.BIPED.get().handR));
                                                positions.add(getJointWithTranslation(Minecraft.getInstance().player, entity, new Vec3f(0F, 0.3F, 0.3F), Armatures.BIPED.get().legL));
                                                positions.add(getJointWithTranslation(Minecraft.getInstance().player, entity, new Vec3f(0F, 0.3F, 0.3F), Armatures.BIPED.get().legR));
                                                for (Vec3 pos : positions) {
                                                    if (pos != null) {
                                                        Vec3 ovalPos = pos.add(xOffset, yOffset, zOffset);
                                                        Particle particle = Minecraft.getInstance().particleEngine.createParticle(ParticleTypes.POOF, ovalPos.x, ovalPos.y, ovalPos.z, entity.getDeltaMovement().x, 0.052F, entity.getDeltaMovement().z);
                                                        if (particle != null) {
                                                            particle.setLifetime(7);
                                                        }
                                                    }
                                                    if (basePos != null) {
                                                        Particle particle1 = Minecraft.getInstance().particleEngine.createParticle(ParticleTypes.POOF, basePos.x, basePos.y, basePos.z, entity.getDeltaMovement().x, 0.02F, entity.getDeltaMovement().z);
                                                        Particle particle2 = Minecraft.getInstance().particleEngine.createParticle(ParticleTypes.POOF, basePos.x, basePos.y + 0.26F, basePos.z, entity.getDeltaMovement().x, 0.012F, entity.getDeltaMovement().z);
                                                        if (particle1 != null) {
                                                            particle1.scale(0.52F);
                                                            particle1.setLifetime(13);
                                                        }
                                                        if (particle2 != null) {
                                                            particle2.scale(0.96F);
                                                            particle2.setLifetime(3);
                                                        }
                                                    }

                                                    e.getOriginal().level().addParticle(
                                                            ParticleTypes.POOF,
                                                            entity.getX(),
                                                            entity.getY(),
                                                            entity.getZ(),
                                                            0.0, 0.1, -0.1);
                                                }

                                            }
                                        }

                                        , AnimationEvent.Side.CLIENT))
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(AttackAnimationProperty.CANCELABLE_MOVE, false)

        );
        GLORIA_AUTO1 = builder.nextAccessor("biped/combat/gloria_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.42F, 0.6F, 0.8F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                         .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        //   .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(23F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        GLORIA_AUTO2 = builder.nextAccessor("biped/combat/gloria_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.35F, 0.52F, 0.8F, null, biped.get().toolL, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        //   .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(23F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        GLORIA_AUTO3 = builder.nextAccessor("biped/combat/gloria_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.21f, 0.35f, 1.1f, 0.4f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.8f))
                        ,
                        new AttackAnimation.Phase(0.5f, 0.2f, 0.45f, 0.57f, 1.1f, 0.6f, InteractionHand.MAIN_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f))
                        ,

                        new AttackAnimation.Phase(0.6f, 0.2f, 0.6f, 0.8f, 1.1f, 5.75f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f))

                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );



        GLORIA_AUTO4 = builder.nextAccessor("biped/combat/gloria_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.42F, 0.6F, 0.8F, DawnDayCollider.IRON_FIST_KICK, biped.get().kneeL, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AttackPhaseProperty.HIT_SOUND,EpicFightSounds.BLUNT_HIT_HARD.get())
                        //   .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(23F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        GLORIA_DASH = builder.nextAccessor("biped/combat/gloria_dash", (accessor) ->
                new DashAttackAnimation(0.12F, 0.51F, 0.57F, 0.8F, 1.1F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        //   .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(23F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        GLORIA_DASH_SKILL = builder.nextAccessor("biped/skill/gloria_dash_skill", (accessor) ->
                new AttackAnimation(0.12F, 0.51F, 0.53F, 0.7F, 0.8F, DawnDayCollider.IRON_FIST_KICK, biped.get().kneeL, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.5F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(1.4F))
                        .addProperty(AttackPhaseProperty.HIT_SOUND,EpicFightSounds.BLUNT_HIT_HARD.get())
                        //   .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(23F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(AttackAnimationProperty.RESET_PLAYER_COMBO_COUNTER,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        GLORIA_AIRSLASH = builder.nextAccessor("biped/combat/gloria_airslash", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.2F, 0.3F, 0.5F, 0.8F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.2F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        //   .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(23F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.5F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        GLORIA_AIRSLASH_SKILL = builder.nextAccessor("biped/skill/gloria_airslash_skill", (accessor) ->
                new AttackAnimation(0.12F, 0.2F, 0.34F, 0.57F, 0.8F, DawnDayCollider.IRON_FIST_KICK, biped.get().kneeR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.5F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_PUSH_BACK)
                        .addProperty(AttackPhaseProperty.HIT_SOUND,EpicFightSounds.BLUNT_HIT_HARD.get())
                        .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(2F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(AttackAnimationProperty.RESET_PLAYER_COMBO_COUNTER,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));


        GLORIA_SKILL1 = builder.nextAccessor("biped/skill/gloria_skill1", (accessor) ->
                new AttackAnimation(0.12F, 0.21F, 0.22F, 0.4F, 0.8F, DawnDayCollider.IRON_FIST_KICK, biped.get().kneeR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.35F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(1.2F))
                        .addProperty(AttackPhaseProperty.HIT_SOUND,EpicFightSounds.BLUNT_HIT_HARD.get())
                        //   .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(23F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.RESET_PLAYER_COMBO_COUNTER,false)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        GLORIA_SKILL2 = builder.nextAccessor("biped/skill/gloria_skill2", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.35f, 0.6f, 1.3f, 0.6f, InteractionHand.MAIN_HAND, biped.get().kneeR, DawnDayCollider.IRON_FIST_KICK)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.6f))
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(2F))
                                .addProperty(AttackPhaseProperty.HIT_SOUND,EpicFightSounds.BLUNT_HIT_HARD.get())
                        ,

                        new AttackAnimation.Phase(0.6f, 0.2f, 1.03f, 1.2f, 1.3f, 5.75f, InteractionHand.MAIN_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.3f))

                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.65F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(AttackAnimationProperty.RESET_PLAYER_COMBO_COUNTER,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        GLORIA_SKILL2_B = builder.nextAccessor("biped/skill/gloria_skill2_b", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.4f, 0.5f, 1.3f, 0.55f, InteractionHand.MAIN_HAND, biped.get().kneeR, DawnDayCollider.IRON_FIST_KICK)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.2f))
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(2F))
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get())
                        ,

                        new AttackAnimation.Phase(0.55f, 0.2f, 0.6f, 0.7f, 1.3f, 0.7f, InteractionHand.MAIN_HAND, biped.get().kneeR, DawnDayCollider.IRON_FIST_KICK)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.4f))
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(2F))
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get())
                        ,

                        new AttackAnimation.Phase(0.65f, 0.2f, 0.7f, 0.8f, 1.3f, 0.8f, InteractionHand.MAIN_HAND, biped.get().kneeR, DawnDayCollider.IRON_FIST_KICK)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.4f))
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(2F))
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get()),

                        new AttackAnimation.Phase(0.85f, 0.2f, 0.9f, 1.0f, 1.3f, 5.8f, InteractionHand.MAIN_HAND, biped.get().kneeR, DawnDayCollider.IRON_FIST_KICK)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.9f))
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(2F))
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get())
                )


                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.65F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(AttackAnimationProperty.RESET_PLAYER_COMBO_COUNTER,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        GLORIA_SKILL3_B = builder.nextAccessor("biped/skill/gloria_skill3_b", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.3f, 0.4f, 1.3f, 0.45f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.2f))
                        ,

                        new AttackAnimation.Phase(0.45f, 0.2f, 0.4f, 0.5f, 1.3f, 0.6f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.4f))

                        ,

                        new AttackAnimation.Phase(0.65f, 0.2f, 0.6f, 0.7f, 1.3f, 5.6f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.4f))

                )


                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.65F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(AttackAnimationProperty.RESET_PLAYER_COMBO_COUNTER,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        GLORIA_SKILL3 = builder.nextAccessor("biped/skill/gloria_skill3", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.4f, 0.5f, 1.0f, 0.6f, InteractionHand.MAIN_HAND, biped.get().kneeR, DawnDayCollider.IRON_FIST_KICK)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.4f))
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(1.5F))
                                .addProperty(AttackPhaseProperty.HIT_SOUND,EpicFightSounds.BLUNT_HIT_HARD.get())
                        ,

                        new AttackAnimation.Phase(0.6f, 0.2f, 0.72f, 0.82f, 1.0f, 5.75f, InteractionHand.MAIN_HAND, biped.get().thighL, DawnDayCollider.IRON_FIST_KICK)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.6f))
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(1.5F))
                                .addProperty(AttackPhaseProperty.HIT_SOUND,EpicFightSounds.BLUNT_HIT_HARD.get())

                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.RESET_PLAYER_COMBO_COUNTER,false)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );
        GLORIA_SKILL4 = builder.nextAccessor("biped/skill/gloria_skill4", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.23f, 0.32f, 1.11f, 0.4f, InteractionHand.MAIN_HAND, biped.get().kneeL, DawnDayCollider.IRON_FIST_KICK)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.75f))
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(2F))
                                .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_STAGGER)
                                .addProperty(AttackPhaseProperty.HIT_SOUND,EpicFightSounds.BLUNT_HIT_HARD.get())
                        ,

                        new AttackAnimation.Phase(0.5f, 0.2f, 0.68f, 0.73f, 1.1f, 5.75f, InteractionHand.MAIN_HAND, biped.get().kneeL, DawnDayCollider.IRON_FIST_KICK)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(2.92f))
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(2F))
                                .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_FAR)
                                .addProperty(AttackPhaseProperty.HIT_SOUND,EpicFightSounds.BLUNT_HIT_HARD.get())

                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.RESET_PLAYER_COMBO_COUNTER,true)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );
        GLORIA_SHOCKWAVE = builder.nextAccessor("biped/skill/gloria_shockwave", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.23f, 0.32f, 1.11f, 0.4f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.GLORIA_ULTIMATE)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.setter(0.01f))
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(15F))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.EMPTY)
                                .addProperty(AttackPhaseProperty.HIT_SOUND, SoundEvents.EMPTY)
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.HOLD)
                                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(15.2F))
                        ,

                        new AttackAnimation.Phase(0.5f, 2.2f, 4.1f, 4.2f, 15.1f, 55.75f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.GLORIA_ULTIMATE)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(4.75F))
                                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.GUARD_PUNCTURE))
                                .addProperty(AttackPhaseProperty.SOURCE_TAG,Set.of(EpicFightDamageTypeTags.UNBLOCKALBE))
                                .addProperty(AttackPhaseProperty.SOURCE_TAG,Set.of(EpicFightDamageTypeTags.BYPASS_DODGE))
                                .addProperty(AttackPhaseProperty.SOURCE_TAG,Set.of(EpicFightDamageTypeTags.WEAPON_INNATE))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.KNOCKDOWN)
                                .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_UPPERCUT)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.WITHER_BREAK_BLOCK)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.setter(100.0F))
                                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(15.2F))
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(7.2F))

                )
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL,true)
                        .addProperty(AttackAnimationProperty.CANCELABLE_MOVE,false)
                        .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME,TimePairList.create(0.9f,6f))
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        4.1f,
                                        (e, s, p) -> {

                                            LivingEntity entity = e.getOriginal();

                                            int particleCount = 280 + entity.getRandom().nextInt(90);

                                            double centerX = entity.getX();
                                            double centerY = entity.getY() + entity.getBbHeight() * 0.65D;
                                            double centerZ = entity.getZ();

                                            for (int i = 0; i < particleCount; i++) {

                                                double dirX = entity.getRandom().nextDouble() - 0.5D;
                                                double dirY = entity.getRandom().nextDouble() - 0.5D;
                                                double dirZ = entity.getRandom().nextDouble() - 0.5D;

                                                double length = Math.sqrt(
                                                        dirX * dirX + dirY * dirY + dirZ * dirZ
                                                );

                                                if (length < 0.001D) {
                                                    continue;
                                                }

                                                dirX /= length;
                                                dirY /= length;
                                                dirZ /= length;

                                                double speed = 0.8D
                                                        + entity.getRandom().nextDouble() * 1.4D;

                                                double motionX = dirX * speed;
                                                double motionY = dirY * speed;
                                                double motionZ = dirZ * speed;

                                                entity.level().addParticle(
                                                        ParticleTypes.SOUL,
                                                        centerX,
                                                        centerY,
                                                        centerZ,
                                                        motionX,
                                                        motionY,
                                                        motionZ
                                                );
                                            }
                                        },
                                        AnimationEvent.Side.CLIENT
                                )
                        )
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(4.1f, (e, s, p) ->
                                                e.getOriginal().level().playSound(
                                                        null,
                                                        e.getOriginal().blockPosition(),
                                                        DawnDaySounds.GLORIA_ULT_1.get(),
                                                        SoundSource.PLAYERS,
                                                        2.3F,
                                                        1.1F
                                                )


                                        , AnimationEvent.Side.SERVER),

                                AnimationEvent.InTimeEvent.create(3.2f, (e, s, p) ->
                                                e.getOriginal().level().playSound(
                                                        null,
                                                        e.getOriginal().blockPosition(),
                                                        DawnDaySounds.BEAST_EYE_1.get(),
                                                        SoundSource.PLAYERS,
                                                        3.3F,
                                                        0.7F
                                                )


                                        , AnimationEvent.Side.SERVER),

                                AnimationEvent.InTimeEvent.create(0.8f, (e, s, p) ->
                                                e.getOriginal().level().playSound(
                                                        null,
                                                        e.getOriginal().blockPosition(),
                                                        EpicFightSounds.WHOOSH.get(),
                                                        SoundSource.PLAYERS,
                                                        2.9F,
                                                        0.7F
                                                )


                                        , AnimationEvent.Side.SERVER)
                        )
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(3.95F, (e, s, p) -> {
                                    var entity = e.getOriginal();

                                    Particle particle = Minecraft.getInstance().particleEngine.createParticle(
                                            ParticleTypes.FLASH,
                                            entity.getX(),
                                            entity.getY() + 2.0,
                                            entity.getZ(),
                                            0.0, 0.0, 0.0
                                    );

                                    if (particle != null) {
                                        particle.scale(0.4F);
                                    }
                                }, AnimationEvent.Side.CLIENT)
                        )
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(4.1f, (e, s, p) -> {
                                            var entity = e.getOriginal();
                                            e.getOriginal().level().addParticle(
                                                    ParticleTypes.FLASH,
                                                    entity.getX(),
                                                    entity.getY() + 1.0,
                                                    entity.getZ(),
                                                    0.0, 0.0, 0.0
                                            );
                                        }
                                        , AnimationEvent.Side.CLIENT)
                        )
                        .addEvents(
                                AnimationEvent.InPeriodEvent.create(0.9F, 4.2F, (e, self, params) -> {
                                    LivingEntity entity = e.getOriginal();
                                    if (entity == null) return;

                                    var renderer = Minecraft.getInstance().player;
                                    if (renderer == null) return;

                                    Vec3 handPos = JointTrack.getJointWithTranslation(
                                            renderer,
                                            entity,
                                            new Vec3f(0.0F, 0.0F, 0.0F),
                                            Armatures.BIPED.get().handR
                                    );

                                    if (handPos == null) return;

                                    UUID uuid = entity.getUUID();
                                    int currentTick = entity.tickCount;

                                    RingState state = RING_STATES.get(uuid);

                                    if (state == null || currentTick > state.lastEntityTick + 1) {
                                        state = new RingState(handPos.y, currentTick);
                                        RING_STATES.put(uuid, state);
                                    }

                                    state.lastEntityTick = currentTick;

                                    float durationTicks = (3.8F - 0.27F) * 20.0F;
                                    float progress = Math.min(1.0F, state.ticks / durationTicks);

                                    double ringY = entity.getY() + handPos.y - state.initialHandY -2;

                                    double radius = 2.5D * (1.0D - progress);

                                    int particleCount = 48;

                                    DustParticleOptions orangeDust = new DustParticleOptions(
                                            new Vector3f(1.0F, 0.30F, 0.02F),
                                            1.0F
                                    );

                                    for (int i = 0; i < particleCount; i++) {
                                        double angle = 2.0D * Math.PI * i / particleCount;

                                        double x = entity.getX() + Math.cos(angle) * radius;
                                        double z = entity.getZ() + Math.sin(angle) * radius;

                                        entity.level().addParticle(
                                                orangeDust,
                                                x, ringY, z,
                                                0.0D, 0.0D, 0.0D
                                        );
                                    }

                                    state.ticks++;

                                    if (progress >= 1.0F) {
                                        RING_STATES.remove(uuid);
                                    }
                                }, AnimationEvent.Side.CLIENT)
                        )
                        .addEvents(
                                AnimationProperty.StaticAnimationProperty.ON_BEGIN_EVENTS,
                                AnimationEvent.SimpleEvent.create(
                                        (e, s, p) ->
                                                e.getOriginal().addEffect(new MobEffectInstance(EpicFightMobEffects.STUN_IMMUNITY.get(),
                                                        110, 2)), AnimationEvent.Side.SERVER
                                ))
        );

        SUPREME_LIGHTNING = builder.nextAccessor("biped/skill/supreme_lightning", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 2.20f, 0.37f, 0.51f, 15.11f, 15.4f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(5F))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.EMPTY)
                                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER, ValueModifier.adder(8))
                                .addProperty(AttackPhaseProperty.HIT_SOUND, SoundEvents.EMPTY)
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.HOLD)

                )
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL,true)
                        .addProperty(AttackAnimationProperty.CANCELABLE_MOVE,false)
                        .addEvents(AnimationEvent.InTimeEvent.create(
                                3.1F, SUPREME_LIGHTNING_STRIKE, AnimationEvent.Side.SERVER))
                        .addEvents(AnimationEvent.InTimeEvent.create(
                                3.2F, SUPREME_LIGHTNING_STRIKE, AnimationEvent.Side.SERVER))
                        .addEvents(AnimationEvent.InTimeEvent.create(
                                3.3F, SUPREME_LIGHTNING_STRIKE, AnimationEvent.Side.SERVER))
                        .addEvents(AnimationEvent.InTimeEvent.create(
                                3.4F, SUPREME_LIGHTNING_STRIKE, AnimationEvent.Side.SERVER))
                        .addEvents(AnimationEvent.InTimeEvent.create(
                                3.5F, SUPREME_LIGHTNING_STRIKE, AnimationEvent.Side.SERVER))
                        .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME,TimePairList.create(0.4f,4.7f))
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(3.1f, (e, s, p) ->
                                                e.getOriginal().level().playSound(
                                                        null,
                                                        e.getOriginal().blockPosition(),
                                                        SoundEvents.TRIDENT_THUNDER,
                                                        SoundSource.PLAYERS,
                                                        3.3F,
                                                        0.95F
                                                )


                                        , AnimationEvent.Side.SERVER),

                                AnimationEvent.InTimeEvent.create(1.9f, (e, s, p) ->
                                                e.getOriginal().level().playSound(
                                                        null,
                                                        e.getOriginal().blockPosition(),
                                                        SoundEvents.ELDER_GUARDIAN_CURSE,
                                                        SoundSource.PLAYERS,
                                                        3.3F,
                                                        1.2F
                                                )


                                        , AnimationEvent.Side.SERVER),

                                AnimationEvent.InTimeEvent.create(0.3f, (e, s, p) ->
                                                e.getOriginal().level().playSound(
                                                        null,
                                                        e.getOriginal().blockPosition(),
                                                        EpicFightSounds.WHOOSH.get(),
                                                        SoundSource.PLAYERS,
                                                        2.9F,
                                                        0.7F
                                                )


                                        ,
                                        AnimationEvent.Side.SERVER)
                        )
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(3.1f, (e, s, p) -> {
                                            var entity = e.getOriginal();
                                            e.getOriginal().level().addParticle(
                                                    ParticleTypes.FLASH,
                                                    entity.getX(),
                                                    entity.getY()+ 1,
                                                    entity.getZ(),
                                                    0.0, 0.0, 0.0
                                            );
                                        }
                                        , AnimationEvent.Side.CLIENT)
                        )
                        .addEvents(
                                AnimationEvent.InPeriodEvent.create(1.9F, 3.1F, (e, self, params) -> {
                                    LivingEntity entity = e.getOriginal();
                                    if (entity == null) return;

                                    var renderer = Minecraft.getInstance().player;
                                    if (renderer == null) return;

                                    Vec3 handPos = JointTrack.getJointWithTranslation(
                                            renderer,
                                            entity,
                                            new Vec3f(0.0F, 0.0F, 0.0F),
                                            Armatures.BIPED.get().handL
                                    );

                                    if (handPos == null) return;

                                    UUID uuid = entity.getUUID();
                                    int currentTick = entity.tickCount;

                                    RingState state = RING_STATES.get(uuid);

                                    if (state == null || currentTick > state.lastEntityTick + 1) {
                                        state = new RingState(0.0D, currentTick);
                                        RING_STATES.put(uuid, state);
                                    }

                                    state.lastEntityTick = currentTick;

                                    float durationTicks = (3.1F - 1.9F) * 20.0F;
                                    float progress = Math.min(1.0F, state.ticks / durationTicks);

                                    double radius = 3.45D * (1.0D - progress);

                                    ParticleOptions blueDust = ParticleTypes.ELECTRIC_SPARK;

                                    int particleCount = 200;

                                    for (int i = 0; i < particleCount; i++) {

                                        double yAngle = Math.PI * (i + 0.5D) / particleCount;
                                        double horizontalAngle = i * Math.PI * (3.0D - Math.sqrt(5.0D));

                                        double xOffset = radius * Math.sin(yAngle) * Math.cos(horizontalAngle);
                                        double yOffset = radius * Math.cos(yAngle);
                                        double zOffset = radius * Math.sin(yAngle) * Math.sin(horizontalAngle);

                                        entity.level().addParticle(
                                                blueDust,
                                                handPos.x + xOffset,
                                                handPos.y + yOffset,
                                                handPos.z + zOffset,
                                                0.0D, 0.0D, 0.0D
                                        );
                                    }

                                    state.ticks++;

                                    if (progress >= 1.0F) {
                                        RING_STATES.remove(uuid);
                                    }
                                }, AnimationEvent.Side.CLIENT)
                        )
                        .addEvents(
                                AnimationProperty.StaticAnimationProperty.ON_BEGIN_EVENTS,
                                AnimationEvent.SimpleEvent.create(
                                        (e, s, p) ->
                                                e.getOriginal().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,
                                                        90, 1, true, false, false)), AnimationEvent.Side.SERVER
                                ))
                        .addEvents(
                                AnimationProperty.StaticAnimationProperty.ON_BEGIN_EVENTS,
                                AnimationEvent.SimpleEvent.create(
                                        (e, s, p) ->
                                                e.getOriginal().addEffect(new MobEffectInstance(EpicFightMobEffects.STUN_IMMUNITY.get(),
                                                        90, 2, true, false, false)), AnimationEvent.Side.SERVER
                                ))
        );

        TWINBLADE_AUTO1 = builder.nextAccessor("biped/combat/twinblade_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.42F, 0.6F, 0.65F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        //   .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(23F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.1F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        TWINBLADE_AUTO2 = builder.nextAccessor("biped/combat/twinblade_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.2f, 0.3f, 1.1f, 0.5f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f))
                       ,

                        new AttackAnimation.Phase(1.0f, 0.2f, 0.76f, 0.97f, 1.1f, 5.75f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.2f))

                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.1F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        TWINBLADE_AUTO3 = builder.nextAccessor("biped/combat/twinblade_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.42F, 0.55F, 0.7F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(25F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.1F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        TWINBLADE_AUTO4 = builder.nextAccessor("biped/combat/twinblade_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.35F, 0.55F, 0.65F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.2F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        //   .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(23F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.1F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        TWINBLADE_AUTO5 = builder.nextAccessor("biped/combat/twinblade_auto5", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.22F, 0.37F, 0.65F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.5F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                           .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(15F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.1F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        TWINBLADE_DASH = builder.nextAccessor("biped/combat/twinblade_dash", (accessor) ->
                new DashAttackAnimation(0.12F, 0.31F, 0.42F, 0.57F, 0.8F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(15F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.1F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        TWINBLADE_AIRSLASH = builder.nextAccessor("biped/combat/twinblade_airslash", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.32f, 0.45f, 1.2f, 0.6f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8F))

                        ,

                        new AttackAnimation.Phase(0.6f, 0.374f, 0.7f, 1.0f, 1.2f, 13.51f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(5F))
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.12F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );



        HORUS_AUTO1 = builder.nextAccessor("biped/combat/horus_auto1", (accessor) ->
                new AttackAnimation(0.12F, 0.21F, 0.3F, 0.54F, 0.8F, DawnDayCollider.HORUS_FANG_HUGE, biped.get().toolR, accessor, biped)
                        .addProperty(AnimUtils.LAUNCH, new AnimUtils.Launch(0.8D, 30, 2.0F))
                     //   .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_PUSH_BACK)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                         .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.HOLD)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL,true)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME,TimePairList.create(0.4f,1.9f))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        HORUS_AUTO2 = builder.nextAccessor("biped/combat/horus_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.25f, 0.35f, 1.3f, 0.5f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.8f))
                        ,
                        new AttackAnimation.Phase(0.5f, 0.2f, 0.55f, 0.7f, 1.3f, 0.8f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f))
                                .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_PUSH_BACK)
                        ,

                        new AttackAnimation.Phase(1.0f, 0.2f, 1.0f, 1.1f, 1.3f, 5.75f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                                .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_PUSH_BACK)

                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL,true)
                        .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME,TimePairList.create(0.0f,0.7f))
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        HORUS_AUTO3 = builder.nextAccessor("biped/combat/horus_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.25f, 0.35f, 1.0f, 0.5f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.4f))
                        ,

                        new AttackAnimation.Phase(1.0f, 0.2f, 0.7f, 0.9f, 1.0f, 5.75f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.2f))
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(40F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                                .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_PUSH_BACK)

                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        HORUS_AUTO4 = builder.nextAccessor("biped/combat/horus_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.42F, 0.65F, 1.0F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                         .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_STAGGER)
                        //   .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                           .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(23F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        RUSTY_AXE_ATTACK1 = builder.nextAccessor("biped/combat/rusty_axe_attack1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.55F, 0.7F, 0.8F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        0.6F,
                                        Animations.ReusableSources.FRACTURE_GROUND_SIMPLE,
                                        AnimationEvent.Side.CLIENT
                                ).params(new Vec3f(1.0F, 0.0F, -2.5F), Armatures.BIPED.get().rootJoint, 1.4D, 1.4F))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        RUSTY_AXE_ATTACK2 = builder.nextAccessor("biped/combat/rusty_axe_attack2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.7F, 0.9F, 1.0F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.NONE)
                        .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_FAR)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        0.82F,
                                        Animations.ReusableSources.FRACTURE_GROUND_SIMPLE,
                                        AnimationEvent.Side.CLIENT
                                ).params(new Vec3f(1.0F, -0.5F, -1.0F), Armatures.BIPED.get().toolR, 1.4D, 1.4F))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        RUSTY_AXE_ATTACK3 = builder.nextAccessor("biped/combat/rusty_axe_attack3", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.65F, 0.79F, 0.95F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.HOLD)
                        .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_STAGGER)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        0.7F,
                                        Animations.ReusableSources.FRACTURE_GROUND_SIMPLE,
                                        AnimationEvent.Side.CLIENT
                                ).params(new Vec3f(1.0F, -0.0F, -2.0F), Armatures.BIPED.get().toolR, 1.4D, 1.4F))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        RUSTY_AXE_ATTACK4 = builder.nextAccessor("biped/combat/rusty_axe_attack4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.67F, 0.8F, 0.95F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.HOLD)
                        .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_STAGGER)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        0.7F,
                                        Animations.ReusableSources.FRACTURE_GROUND_SIMPLE,
                                        AnimationEvent.Side.CLIENT
                                ).params(new Vec3f(2.0F, -0.0F, -2.0F), Armatures.BIPED.get().rootJoint, 1.4D, 1.4F))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        RUSTY_AXE_DASH = builder.nextAccessor("biped/combat/rusty_axe_dash", (accessor) ->
                new DashAttackAnimation(0.12F, 0.21F, 0.98F, 1.1F, 1.2F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.HOLD)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        1.03F,
                                        Animations.ReusableSources.FRACTURE_GROUND_SIMPLE,
                                        AnimationEvent.Side.CLIENT
                                ).params(new Vec3f(-1.0F, -0.0F, -2.0F), Armatures.BIPED.get().toolR, 1.4D, 1.4F))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        RUSTY_AXE_AIRSLASH = builder.nextAccessor("biped/combat/rusty_axe_airslash", (accessor) ->
                new AirSlashAnimation(0.12F, 0.7F, 1.0F, 1.2F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(2.5F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.NONE)
                        .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_MOW_DOWN)
                        .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME,TimePairList.create(0.1f,0.8f))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        0.85F,
                                        Animations.ReusableSources.FRACTURE_GROUND_SIMPLE,
                                        AnimationEvent.Side.CLIENT
                                ).params(new Vec3f(-2.0F, -3.0F, -4.0F), Armatures.BIPED.get().rootJoint, 2.5D, 2.0F))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BRONZE_SCYTHE_ATTACK1 = builder.nextAccessor("biped/combat/bronze_scythe_attack1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.88F, 1.05F, 1.15F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.NONE)
                        .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_PUSH_BACK)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BRONZE_SCYTHE_ATTACK2 = builder.nextAccessor("biped/combat/bronze_scythe_attack2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.58f, 0.75f, 1.7f, 0.8f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.7f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.NONE)
                                .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_FAR)
                        ,
                        new AttackAnimation.Phase(0.6f, 0.6f, 1.4f, 1.6f, 1.7f, 5.75f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.2f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.NONE)
                                .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_FAR)

                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME,TimePairList.create(0.43f,1.38f))
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL,true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        BRONZE_SCYTHE_ATTACK3 = builder.nextAccessor("biped/combat/bronze_scythe_attack3", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.75F, 0.97F, 1.15F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.NONE)
                        .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_UPPERCUT)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BRONZE_SCYTHE_ATTACK4 = builder.nextAccessor("biped/combat/bronze_scythe_attack4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.57F, 0.75F, 0.95F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.2F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.NONE)
                        .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_MOW_DOWN)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));


        HOOKCLAWS_AUTO1 = builder.nextAccessor("biped/combat/hookclaws_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.38f, 0.56f, 1.0f, 0.6f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.8f))
                        ,
                        new AttackAnimation.Phase(0.6f, 0.6f, 0.73f, 0.86f, 1.0f, 5.75f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f))

                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.6F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );
        HOOKCLAWS_AUTO2 = builder.nextAccessor("biped/combat/hookclaws_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.38f, 0.56f, 1.0f, 0.6f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f))
                        ,
                        new AttackAnimation.Phase(0.6f, 0.6f, 0.65f, 0.8f, 1.0f, 5.75f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)

                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.6F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );
        HOOKCLAWS_AUTO3 = builder.nextAccessor("biped/combat/hookclaws_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.24f, 0.4f, 1.2f, 0.4f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f))
                        ,
                        new AttackAnimation.Phase(0.4f, 0.6f, 0.79f, 1.0f, 1.2f, 5.75f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)

                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.6F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        HOOKCLAWS_AUTO4 = builder.nextAccessor("biped/combat/hookclaws_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.55F, 0.60F, 1.13F, DawnDayCollider.HOOKCLAWS_SPECIAL, biped.get().rootJoint, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.4F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(23F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.6F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        HOOKCLAWS_DASH = builder.nextAccessor("biped/combat/hookclaws_dash", (accessor) ->
                new DashAttackAnimation(0.12F, 0.21F, 0.39F, 0.48F, 0.83F, DawnDayCollider.HOOKCLAWS_SPECIAL, biped.get().rootJoint, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.6F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        HOOKCLAWS_AIRSLASH = builder.nextAccessor("biped/combat/hookclaws_airslash", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.45F, 0.55F, 0.83F, DawnDayCollider.HOOKCLAWS_SPECIAL, biped.get().rootJoint, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.2F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.6F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        CRESCENDO_AUTO1 = builder.nextAccessor("biped/combat/crescendo_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.3F, 0.5F, 0.6F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.HOLD)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        CRESCENDO_AUTO2 = builder.nextAccessor("biped/combat/crescendo_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.35F, 0.5F, 0.65F, null, biped.get().toolR, accessor, biped)
                      //  .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.HOLD)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        CRESCENDO_AUTO3 = builder.nextAccessor("biped/combat/crescendo_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.32F, 0.47F, 0.6F, null, biped.get().toolR, accessor, biped)
                        //  .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.HOLD)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        CRESCENDO_AUTO4 = builder.nextAccessor("biped/combat/crescendo_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.32F, 0.46F, 0.6F, null, biped.get().toolR, accessor, biped)
                         .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        CRESCENDO_DASH = builder.nextAccessor("biped/combat/crescendo_dash", (accessor) ->
                new DashAttackAnimation(0.12F, 0.21F, 0.47F, 0.6F, 0.8F, null, biped.get().toolR, accessor, biped)
                          .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.01f))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        CRESCENDO_AIRSLASH = builder.nextAccessor("biped/combat/crescendo_airslash", (accessor) ->
                new AirSlashAnimation(0.12F, 0.21F, 0.4F, 0.7F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.01f))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME,TimePairList.create(0f,0.3f))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        REVENANT_AUTO1 = builder.nextAccessor("biped/combat/revenant_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.48F, 0.67F, 0.7F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.HOLD)
                        .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_STAGGER)
                        //   .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(23F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        0.53F,
                                        Animations.ReusableSources.FRACTURE_GROUND_SIMPLE,
                                        AnimationEvent.Side.CLIENT
                                ).params(new Vec3f(-1.0F, -0.0F, -1.0F), Armatures.BIPED.get().toolR, 1.4D, 1.4F))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        REVENANT_AUTO2 = builder.nextAccessor("biped/combat/revenant_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.49F, 0.65F, 0.65F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_STAGGER)
                        //   .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(23F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        0.53F,
                                        Animations.ReusableSources.FRACTURE_GROUND_SIMPLE,
                                        AnimationEvent.Side.CLIENT
                                ).params(new Vec3f(-1.0F, -0.25F, -1.0F), Armatures.BIPED.get().toolR, 1.4D, 1.4F))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        REVENANT_AUTO3 = builder.nextAccessor("biped/combat/revenant_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.4F, 0.65F, 0.7F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.HOLD)
                      //  .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.NONE)
                        .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_PUSH_BACK)
                        //   .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(23F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        0.62F,
                                        Animations.ReusableSources.FRACTURE_GROUND_SIMPLE,
                                        AnimationEvent.Side.CLIENT
                                ).params(new Vec3f(-0.0F, -0.25F, -2.0F), Armatures.BIPED.get().toolR, 1.4D, 1.4F))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        REVENANT_AUTO4 = builder.nextAccessor("biped/combat/revenant_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.67F, 0.87F, 1.0F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_PUSH_BACK)
                        //   .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(23F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        0.75F,
                                        Animations.ReusableSources.FRACTURE_GROUND_SIMPLE,
                                        AnimationEvent.Side.CLIENT
                                ).params(new Vec3f(-2.0F, -0.25F, -2.0F), Armatures.BIPED.get().rootJoint, 2.0D, 2.0F))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));



        HOOKCLAWS_ONEHAND_AUTO1 = builder.nextAccessor("biped/combat/hookclaws_onehand_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.3F, 0.44F, 0.83F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        HOOKCLAWS_ONEHAND_AUTO2 = builder.nextAccessor("biped/combat/hookclaws_onehand_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.25F, 0.4F, 0.80F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        HOOKCLAWS_ONEHAND_DASH = builder.nextAccessor("biped/combat/hookclaws_onehand_dash", (accessor) ->
                new DashAttackAnimation(0.12F, 0.21F, 0.28F, 0.4F, 1.10F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        HOOKCLAWS_ONEHAND_AIRSLASH = builder.nextAccessor("biped/combat/hookclaws_onehand_airslash", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.28F, 0.4F, 1.10F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SCYTHE_AUTO1 = builder.nextAccessor("biped/combat/scythe_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.27F, 0.57F, 0.73F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        SCYTHE_AUTO2 = builder.nextAccessor("biped/combat/scythe_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.3f, 0.55f, 1.35f, 0.7f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.7f))
                                .addProperty(AnimUtils.HIT_ANIMATION,QoLMiscAnimations.HIT_FAR)
                        ,
                        new AttackAnimation.Phase(0.9f, 0.6f, 0.9f, 1.2f, 1.3f, 5.75f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.4f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                                .addProperty(AnimUtils.HIT_ANIMATION,QoLMiscAnimations.HIT_FAR)

                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL,true)
                        .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME,TimePairList.create(0.15f,0.9f))
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        SCYTHE_AUTO3 = builder.nextAccessor("biped/combat/scythe_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.27F, 0.5F, 0.73F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );
        SCYTHE_AUTO4 = builder.nextAccessor("biped/combat/scythe_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.15f, 0.26f, 0.8f, 0.3f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.2f))
                        ,
                        new AttackAnimation.Phase(0.3f, 0.2f, 0.4f, 0.68f, 0.8f, 5.75f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.4f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)

                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        GREATER_HARVEST = builder.nextAccessor("biped/skill/greater_harvest", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.4f, 0.55f, 1.5f, 0.8f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1f)),

                        new AttackAnimation.Phase(0.8f, 0.2f, 0.85f, 1.1f, 1.5f, 20f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(25f))
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.GUARD_PUNCTURE))
                                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.FINISHER))
                                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.BYPASS_DODGE))
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_SHARP.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(2.5f))
                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.2F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false)
        );



        BLOOD_DANCE_1 = builder.nextAccessor("biped/skill/blood_dance_1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.53F, 0.7F, 0.90F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.6F))
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(50F))
                        .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackPhaseProperty.SWING_SOUND,EpicFightSounds.WHOOSH_SHARP.get())
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.5F)
                        .addProperty(AttackAnimationProperty.RESET_PLAYER_COMBO_COUNTER,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BLOOD_DANCE_2 = builder.nextAccessor("biped/skill/blood_dance_2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.65F, 0.85F, 1.00F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.6F))
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(50F))
                        .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AttackPhaseProperty.SWING_SOUND,EpicFightSounds.WHOOSH_SHARP.get())
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.6F)
                        .addProperty(AttackAnimationProperty.RESET_PLAYER_COMBO_COUNTER,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BLOOD_DANCE_3 = builder.nextAccessor("biped/skill/blood_dance_3", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.38F, 0.6F, 0.80F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AnimUtils.LAUNCH, new AnimUtils.Launch(6, 5, 2.0F))
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.6F))
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(50F))
                        .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackPhaseProperty.SWING_SOUND,EpicFightSounds.WHOOSH_SHARP.get())
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.7F)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL,true)
                        .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME,TimePairList.create(0.25f,1.1f))
                        .addProperty(AttackAnimationProperty.RESET_PLAYER_COMBO_COUNTER,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BLOOD_DANCE_3B = builder.nextAccessor("biped/skill/blood_dance_3b", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.21F, 0.5F, 0.8F, 1.1F, 0.8f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.6f))
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(50F))
                                .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                                .addProperty(AttackPhaseProperty.SWING_SOUND,EpicFightSounds.WHOOSH_SHARP.get())
                        ,
                        new AttackAnimation.Phase(0.8f, 0.2f, 0.82f, 0.9f, 1.1f, 5.75f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.5f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.7F)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL,true)
                        .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME,TimePairList.create(0.0f,1.1f))
                        .addProperty(AttackAnimationProperty.RESET_PLAYER_COMBO_COUNTER,false)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false)
        );

        BLOOD_DANCE_4 = builder.nextAccessor("biped/skill/blood_dance_4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.52f, 0.7F, 1.20F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(2.8F))
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(60F))
                        .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.KNOCKDOWN)
                        .addProperty(AttackPhaseProperty.SWING_SOUND,EpicFightSounds.WHOOSH_SHARP.get())
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.7F)
                        .addProperty(AttackAnimationProperty.RESET_PLAYER_COMBO_COUNTER,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BLOOD_DANCE_AIRSLASH = builder.nextAccessor("biped/skill/blood_dance_airslash", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.55f, 0.74F, 1.00F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.9F))
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(60F))
                        .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackPhaseProperty.SWING_SOUND,EpicFightSounds.WHOOSH_SHARP.get())
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.7F)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL,true)
                        .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME,TimePairList.create(0.34f,0.68f))
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(AttackAnimationProperty.RESET_PLAYER_COMBO_COUNTER,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BLOOD_DANCE_DASH = builder.nextAccessor("biped/skill/blood_dance_dash", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.48f, 0.62F, 0.80F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.7F))
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(60F))
                        .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackPhaseProperty.SWING_SOUND,EpicFightSounds.WHOOSH_SHARP.get())
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.7F)
                        .addProperty(AttackAnimationProperty.RESET_PLAYER_COMBO_COUNTER,false)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));






        POLEBLADE_AUTO1 = builder.nextAccessor("biped/combat/poleblade_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.38f, 0.52f, 1.3f, 0.52f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.8f))
                        ,
                        new AttackAnimation.Phase(0.52f, 0.2f, 0.65f, 0.75f, 1.3f, 0.75f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.5f)),

                        new AttackAnimation.Phase(0.75f, 0.2f, 0.89f, 0.98f, 1.3f, 5.75f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)

                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        POLEBLADE_AIRSLASH = builder.nextAccessor("biped/combat/poleblade_airslash", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.2f, 0.35f, 1.3f, 0.35f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.2f))
                        ,

                        new AttackAnimation.Phase(0.4f, 0.4f, 0.47f, 0.62f, 1.3f, 0.6f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.3f)),

                        new AttackAnimation.Phase(0.6f, 0.4f, 0.62f, 0.78f, 1.3f, 15.52f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.8f))
                                .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)

                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.6F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        POLEBLADE_AUTO2 = builder.nextAccessor("biped/combat/poleblade_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.15f, 0.35f, 2.3f, 0.35f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.7f)),

                        new AttackAnimation.Phase(0.35f, 0.20f, 0.43f, 0.56f, 2.3f, 0.56f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.7f))
                        ,
                        new AttackAnimation.Phase(0.56f, 0.2f, 0.87f, 1.06f, 2.3f, 1.06f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.5f)),

                        new AttackAnimation.Phase(1.06f, 0.2f, 1.06f, 1.45f, 2.3f, 1.45f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.6f)),

                        new AttackAnimation.Phase(1.45f, 0.2f, 1.45f, 1.6f, 2.3f, 1.6f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.6f)),

                        new AttackAnimation.Phase(1.6f, 0.2f, 1.6f, 2.1f, 2.3f, 5.75f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)

                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.5F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );
        POLEBLADE_AUTO3 = builder.nextAccessor("biped/combat/poleblade_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.15f, 0.35f, 2.3f, 0.35f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.7f)),

                        new AttackAnimation.Phase(0.35f, 0.40f, 0.43f, 0.56f, 2.3f, 0.43f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.7f))
                        ,
                        new AttackAnimation.Phase(0.43f, 0.6f, 0.6f, 0.75f, 2.3f, 0.75f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.7f))
                        ,
                        new AttackAnimation.Phase(0.75f, 0.8f, 0.87f, 1.06f, 2.3f, 1.06f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.5f)),

                        new AttackAnimation.Phase(1.1f, 1.1f, 1.06f, 1.45f, 2.33f, 1.45f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.6f)),

                        new AttackAnimation.Phase(1.45f, 1.1f, 1.45f, 1.6f, 2.33f, 1.6f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.6f)),

                        new AttackAnimation.Phase(1.6f, 1.6f, 1.6f, 1.7f, 2.3f, 1.7f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.3f))
                        ,
        new AttackAnimation.Phase(1.7f, 1.7f, 1.7f, 1.8f, 2.3f, 1.8f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.3f)),

                        new AttackAnimation.Phase(1.8f, 1.8f, 1.8f, 1.9f, 2.3f, 1.9f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.3f)),

                        new AttackAnimation.Phase(1.9f, 1.9f, 1.9f, 2.0f, 2.3f, 2.0f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.3f)),

                        new AttackAnimation.Phase(2.1f, 2.1f, 2.2f, 2.4f, 2.3f, 2.4f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f)),

                        new AttackAnimation.Phase(2.4f, 2.6f, 2.45f, 2.6f, 2.3f, 2.6f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f)),

                        new AttackAnimation.Phase(2.6f, 2.6f, 2.7f, 2.8f, 3.2f, 7.9f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.7f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)

                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.5F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );
        BLOOD_DANCE = builder.nextAccessor("biped/skill/blood_dance", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.15f, 0.35f, 30.3f, 0.35f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.7f)),

                        new AttackAnimation.Phase(0.35f, 0.40f, 0.43f, 0.56f, 3.3f, 0.6f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.7f))
                        ,
                        new AttackAnimation.Phase(0.6f, 0.6f, 0.6f, 0.75f, 3.3f, 0.75f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.1f))
                        ,
                        new AttackAnimation.Phase(0.8f, 0.8f, 0.87f, 1.06f, 3.3f, 1.1f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f)),

                        new AttackAnimation.Phase(1.1f, 0.1f, 1.06f, 1.45f, 3.33f, 1.45f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f)),

                        new AttackAnimation.Phase(1.45f, 0.1f, 1.45f, 1.6f, 3.33f, 1.6f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.65f)),

                        new AttackAnimation.Phase(1.6f, 0.6f, 1.6f, 1.7f, 3.3f, 1.7f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f))
                        ,
                        new AttackAnimation.Phase(1.7f, 0.7f, 1.7f, 1.8f, 3.3f, 1.8f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f)),

                        new AttackAnimation.Phase(1.8f, 0.8f, 1.8f, 1.9f, 3.3f, 1.9f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f)),

                        new AttackAnimation.Phase(1.9f, 0.9f, 1.9f, 2.0f, 3.3f, 2.0f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f)),

                        new AttackAnimation.Phase(2.1f, 0.1f, 2.2f, 2.4f, 3.3f, 2.4f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f)),

                        new AttackAnimation.Phase(2.4f, 0.6f, 2.4f, 2.5f, 3.3f, 2.5f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.2f)),

                        new AttackAnimation.Phase(2.5f, 0.9f, 2.74f, 3.0f, 3.5f, 7.9f, InteractionHand.MAIN_HAND, biped.get().toolR, DawnDayCollider.POLEBLADE_2)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(2.5f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND,EpicFightSounds.WHOOSH_SHARP.get())
                                .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)

                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.5F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        POLEBLADE_AUTO4 = builder.nextAccessor("biped/combat/poleblade_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,

                        new AttackAnimation.Phase(0.0f, 0.35f, 0.35f, 0.45f, 2.3f, 0.45f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.5f)),
                        new AttackAnimation.Phase(0.45f, 0.3f, 0.45f, 0.55f, 2.3f, 0.55f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.5f)),

                        new AttackAnimation.Phase(0.65f, 0.2f, 0.65f, 0.75f, 1.7f, 0.75f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.5f)),
                        new AttackAnimation.Phase(0.75f, 0.3f, 0.75f, 0.85f, 1.7f, 0.85f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.5f)),

                        new AttackAnimation.Phase(0.9f, 0.3f, 0.9f, 1.0f, 1.7f, 1.0f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.5f)),
                        new AttackAnimation.Phase(1.0f, 0.3f, 1.0f, 1.1f, 1.7f, 1.1f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.5f)),

                        new AttackAnimation.Phase(1.1f, 0.3f, 1.1f, 1.2f, 1.7f, 1.2f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.5f)),
                        new AttackAnimation.Phase(1.2f, 0.3f, 1.2f, 1.3f, 1.7f, 1.3f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.5f)),
                        new AttackAnimation.Phase(1.3f, 0.3f, 1.3f, 1.4f, 1.7f, 1.3f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.5f)),



                        new AttackAnimation.Phase(1.4f, 1.4f, 1.4f, 1.5f, 1.7f, 1.5f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.5f)),
                        new AttackAnimation.Phase(1.5f, 1.5f, 1.5f, 1.7f, 1.7f, 6.75f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.5f))
                                .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)

                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.5F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        POLEBLADE_DASH = builder.nextAccessor("biped/combat/poleblade_dash", (accessor) ->
                new DashAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.15f, 0.35f, 1.3f, 0.35f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.7f)),

                        new AttackAnimation.Phase(0.35f, 0.2f, 0.37f, 0.65f, 1.3f, 0.65f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.7f))
                        ,
                        new AttackAnimation.Phase(0.72f, 0.2f, 0.89f, 1.05f, 1.3f, 5.8f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.1f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)

                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.5F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );


        LIGHTGREATSWORD_SWORD_ATT1 = builder.nextAccessor("biped/combat/lg_sw_att1", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.43f, 0.62f, 1.0f, 0.62f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.1f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        ,

                        new AttackAnimation.Phase(0.82f, 0.7f, 0.82f, 0.98f, 1f, 5.8f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER,ValueModifier.adder(15))
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.7f))
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );
        LIGHTGREATSWORD_SWORD_ATT2 = builder.nextAccessor("biped/combat/lg_sw_att2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.43f, 0.62f, 1.0f, 0.62f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        ,

                        new AttackAnimation.Phase(0.76f, 0.7f, 0.76f, 0.89f, 1f, 5.8f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER,ValueModifier.adder(15))
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.7f))
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );
        LIGHTGREATSWORD_SWORD_ATT3 = builder.nextAccessor("biped/combat/lg_sw_att3", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,

                        new AttackAnimation.Phase(0.0f, 0.20f, 0.2f, 0.4f, 1.3f, 0.4f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER,ValueModifier.adder(15))
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.7f))
                        ,
                        new AttackAnimation.Phase(0.4f, 0.40f, 0.43f, 0.62f, 1.3f, 0.62f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER,ValueModifier.adder(15))
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.7f))
                        ,

                        new AttackAnimation.Phase(0.96f, 0.7f, 0.96f, 1.19f, 1.3f, 5.8f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.2f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)

                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        LIGHTGREATSWORD_SWORD_ATT4 = builder.nextAccessor("biped/combat/lg_sw_att4", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,

                        new AttackAnimation.Phase(0.0f, 0.20f, 0.5f, 0.8f, 2.1f, 0.8f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.1f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        ,
                        new AttackAnimation.Phase(1.0f, 0.50f, 1.3f, 1.56f, 2.1f, 5.62f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER,ValueModifier.adder(15))
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.9f))

                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        LIGHTGREATSWORD_SWORD_AIRSLASH = builder.nextAccessor("biped/combat/lg_sw_airslash", ac ->
                new AirSlashAnimation(0.1f,0.45f, 0.67f, 1.0f, null, biped.get().toolR, ac, biped)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.CANCELABLE_MOVE, false)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL, true)
                        .addProperty(AnimationProperty.AttackAnimationProperty.NO_GRAVITY_TIME, TimePairList.create(0f, 0.70f))

        );

        PIERCING_STRIKE = builder.nextAccessor("biped/skill/piercing_strike", ac ->
                new AttackAnimation(0.1f, 0.4f, 0.45f, 0.67f, 1.0f, InteractionHand.MAIN_HAND, null, biped.get().toolR, ac, biped)
                        .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_BIG.get())
                        .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(AttackAnimationProperty.CANCELABLE_MOVE, false)
                        .addEvents(StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(
                                (e, s, p) ->
                                        e.getOriginal().addEffect(new MobEffectInstance(EpicFightMobEffects.STUN_IMMUNITY.get(), 20, 60)), AnimationEvent.Side.SERVER
                        ))
        );

        GRIMM_AUTO1 = builder.nextAccessor("biped/combat/grimm_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.4F, 0.6F, 0.7F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        GRIMM_AUTO2 = builder.nextAccessor("biped/combat/grimm_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.3F, 0.5F, 0.7F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        GRIMM_AUTO3 = builder.nextAccessor("biped/combat/grimm_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.4F, 0.6F, 0.8F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        GRIMM_AUTO4 = builder.nextAccessor("biped/combat/grimm_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.4F, 0.6F, 0.7F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        GRIMM_DASH = builder.nextAccessor("biped/combat/grimm_dash", (accessor) ->
                new DashAttackAnimation(0.12F, 0.21F, 0.57F, 0.76F, 1.2F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        GRIMM_AIRSLASH = builder.nextAccessor("biped/combat/grimm_airslash", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.2F, 0.4F, 0.7F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        FLORETT_AUTO1 = builder.nextAccessor("biped/combat/florett_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.35F, 0.55F, 0.7F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        FLORETT_AUTO2 = builder.nextAccessor("biped/combat/florett_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.41F, 0.6F, 0.8F, 0.9F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL, false)
                   //     .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME, TimePairList.create(0.2f,0.7f))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        FLORETT_AUTO3 = builder.nextAccessor("biped/combat/florett_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.23f, 0.42f, 1.0f, 0.42f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F))
                        ,

                        new AttackAnimation.Phase(0.42f, 0.4f, 0.47f, 0.6f, 1f, 0.8f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8F)),

                        new AttackAnimation.Phase(0.98f, 0.47f, 1.05f, 1.20f, 1.0f, 3.51f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.88F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );
        FLORETT_AUTO4 = builder.nextAccessor("biped/combat/florett_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.41F, 0.45F, 0.8F, 1.35F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        FLORETT_DUAL_AUTO1 = builder.nextAccessor("biped/combat/florett_dual_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.33f, 0.52f, 1.0f, 0.52f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.9F))
                        ,

                        new AttackAnimation.Phase(0.62f, 0.6f, 0.67f, 0.8f, 1f, 5.8f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        FLORETT_DUAL_AUTO2 = builder.nextAccessor("biped/combat/florett_dual_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.6f, 0.8f, 1.3f, 0.8f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        ,

                        new AttackAnimation.Phase(0.9f, 0.9f, 0.9f, 1.1f, 1.3f, 3.8f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL, true)
                        .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME, TimePairList.create(0.2f,0.7f))
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        FLORETT_DUAL_AUTO3 = builder.nextAccessor("biped/combat/florett_dual_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.13f, 0.28f, 1.0f, 0.3f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                        ,

                        new AttackAnimation.Phase(0.3f, 0.4f, 0.47f, 0.6f, 1f, 0.6f, InteractionHand.MAIN_HAND, biped.get().toolR, null),

                        new AttackAnimation.Phase(0.6f, 0.6f, 0.61f, 0.75f, 1f, 5.8f, InteractionHand.OFF_HAND, biped.get().toolL, null)

                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        FLORETT_DUAL_DASH = builder.nextAccessor("biped/combat/florett_dual_dash", (accessor) ->
                new DashAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.25f, 0.31f, 1.0f, 0.31f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F))
                        ,

                        new AttackAnimation.Phase(0.35f, 0.36f, 0.4f, 0.65f, 1.0f, 5.8f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F))
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );
        FLORETT_DUAL_AIRSLASH = builder.nextAccessor("biped/combat/florett_dual_airslash", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.15f, 0.21f, 0.9f, 0.21f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F))
                        ,

                        new AttackAnimation.Phase(0.25f, 0.26f, 0.3f, 0.6f, 0.9f, 5.8f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F))
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.EXTRA_COLLIDERS,1)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        RITUS_DAGGER_DUAL_AUTO1 = builder.nextAccessor("biped/combat/ritus_dagger_dual_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.10f, 0.15f, 0.25f, 0.85f, 0.25f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F))
                        ,

                        new AttackAnimation.Phase(0.26f, 0.27f, 0.37f, 0.45f, 0.85f, 0.46f, InteractionHand.OFF_HAND, biped.get().toolL, DawnDayCollider.KNIFE_BIGGER)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8F)),

                        new AttackAnimation.Phase(0.46f, 0.47f, 0.65f, 0.85f, 0.85f, 3.51f,
                                InteractionHand.MAIN_HAND,AttackAnimation.JointColliderPair.of(Armatures.BIPED.get().toolR, null),
                                AttackAnimation.JointColliderPair.of(Armatures.BIPED.get().toolL, null))

                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.78F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        RITUS_DAGGER_DUAL_AUTO2 = builder.nextAccessor("biped/combat/ritus_dagger_dual_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,

                        new AttackAnimation.Phase(0.0f, 0.352f, 0.1f, 0.15f, 0.6f, 0.2f, InteractionHand.MAIN_HAND, biped.get().toolR, DawnDayCollider.KNIFE_BIGGER)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.3F)),

                        new AttackAnimation.Phase(0.22f, 0.3f, 0.23f, 0.35f, 0.6f, 0.35f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F)),

                        new AttackAnimation.Phase(0.35f, 0.33f, 0.35f, 0.5f, 0.6f, 5.18f, InteractionHand.MAIN_HAND, biped.get().toolR, DawnDayCollider.KNIFE_BIGGER)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.6F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.64F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        RITUS_DAGGER_DUAL_DASH = builder.nextAccessor("biped/combat/ritus_dagger_dual_dash", (accessor) ->
                new DashAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.50f, 0.75f, 0.9f, 0.9f, 5.33f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.3F))
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.78F)
                        .addProperty(AnimationProperty.AttackAnimationProperty.RESET_PLAYER_COMBO_COUNTER, false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        RITUS_DAGGER_DUAL_AUTO3 = builder.nextAccessor("biped/combat/ritus_dagger_dual_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,

                        new AttackAnimation.Phase(0.0f, 0.2f, 0.18f, 0.28f, 0.95f, 0.3f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG),

                        new AttackAnimation.Phase(0.4f, 0.2f, 0.4f, 0.52f, 0.95f, 0.52f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.53F)),

                        new AttackAnimation.Phase(0.5f, 0.2f, 0.57f, 0.7f, 0.95f, 5.18f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.2F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(15F))
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.84F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        RITUS_DAGGER_DUAL_AUTO4 = builder.nextAccessor("biped/combat/ritus_dagger_dual_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.05F, 0.25F, 0.37F, 0.6F, DawnDayCollider.MILADY_DASH, biped.get().rootJoint, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.6F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(15F))
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.52F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        RITUS_DAGGER_DUAL_AIRSLASH = builder.nextAccessor("biped/combat/ritus_dagger_dual_airslash", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.10f, 0.25f, 0.44f, 0.5f, 2.5f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.BACKHAND_INNATE)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.5F))
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.48F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL,false)
                        .addProperty(AnimationProperty.AttackAnimationProperty.RESET_PLAYER_COMBO_COUNTER, false)
                    //    .addProperty(AnimationProperty.ActionAnimationProperty.NO_GRAVITY_TIME, TimePairList.create(0.15F, 0.7F))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        BLOOD_RITUS_DAGGER_AUTO1 = builder.nextAccessor("biped/combat/blood_ritus_dagger_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.05F, 0.25F, 0.34F, 0.43F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.52F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BLOOD_RITUS_DAGGER_AUTO2 = builder.nextAccessor("biped/combat/blood_ritus_dagger_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.05F, 0.18F, 0.26F, 0.4F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.52F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BLOOD_RITUS_DAGGER_AUTO3 = builder.nextAccessor("biped/combat/blood_ritus_dagger_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.05F, 0.21F, 0.4F, 0.55F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.52F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BLOOD_RITUS_DAGGER_AUTO4 = builder.nextAccessor("biped/combat/blood_ritus_dagger_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.05F, 0.2F, 0.38F, 0.42F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.15F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.72F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BLOOD_RITUS_DAGGER_AUTO5 = builder.nextAccessor("biped/combat/blood_ritus_dagger_auto5", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.05F, 0.2F, 0.3F, 0.42F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.3F))
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(25F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.72F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BLOOD_RITUS_DAGGER_DASH = builder.nextAccessor("biped/combat/blood_ritus_dagger_dash", (accessor) ->
                new DashAttackAnimation(0.12F, 0.25F, 0.4F, 0.53F, 0.72F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.72F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BLOOD_RITUS_DAGGER_AIRSLASH = builder.nextAccessor("biped/combat/blood_ritus_dagger_airslash", (accessor) ->
                new AttackAnimation(0.12F, 0.3F, 0.34F, 0.4F, 0.7F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.2F))
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(25F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.82F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));




        NIGHT_RITUS_DAGGER_AUTO1 = builder.nextAccessor("biped/combat/night_ritus_dagger_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.05F, 0.15F, 0.3F, 0.37F, DawnDayCollider.SICKLE_LONGER, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(10F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.62F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        NIGHT_RITUS_DAGGER_AUTO2 = builder.nextAccessor("biped/combat/night_ritus_dagger_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.2f, 0.25f, 0.4f, 0.9f, 0.48f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD),

                        new AttackAnimation.Phase(0.55f, 0.2f, 0.57f, 0.65f, 0.9f, 5.51f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(5F))
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.82F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );


        NIGHT_RITUS_DAGGER_AUTO3 = builder.nextAccessor("biped/combat/night_ritus_dagger_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.2f, 0.32f, 0.45f, 0.95f, 0.5f, InteractionHand.MAIN_HAND, biped.get().kneeR, DawnDayCollider.IRON_FIST_KICK)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH.get())
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get())
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.HIT_BLUNT)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(5F))
                        ,

                        new AttackAnimation.Phase(0.7f, 0.2f, 0.59f, 0.75f, 0.9f, 5.51f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.2F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(5F))
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.82F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        NIGHT_RITUS_DAGGER_AUTO4 = builder.nextAccessor("biped/combat/night_ritus_dagger_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.05F, 0.39F, 0.5F, 0.62F, DawnDayCollider.KNIFE_BIGGER, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.3F))
                        .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(15F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.67F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));


        NIGHT_RITUS_DAGGER_DASH = builder.nextAccessor("biped/combat/night_ritus_dagger_dash", (accessor) ->
                new DashAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.2f, 0.25f, 0.3f, 1.26f, 0.31f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.2F))
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(1F)),

                        new AttackAnimation.Phase(0.32f, 0.2f, 0.35f, 0.45f, 1.2f, 0.46f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.2F))
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(5F)),

                        new AttackAnimation.Phase(0.47f, 0.2f, 0.45f, 0.55f, 1.26f, 0.56f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.2F))
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(5F)),

                        new AttackAnimation.Phase(0.57f, 0.2f, 0.59f, 0.71f, 1.26f, 2.56f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.1F))
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(5F))
                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.96F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        TORNADO = builder.nextAccessor("biped/skill/tornado", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.45f, 0.5f, 5.8f, 0.50f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND2)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(12.5F))
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F)),


                        new AttackAnimation.Phase(0.5f, 0.3f, 0.6f, 0.7f, 1.8f, 0.7f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND2)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(0.5F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F)),

                        new AttackAnimation.Phase(0.7f, 0.3f, 0.7f, 0.75f, 1.8f, 0.75f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND2)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(0.5F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F)),

                        new AttackAnimation.Phase(0.75f, 0.3f, 0.75f, 0.8f, 1.8f, 0.8f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND2)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(0.5F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F)),
                        new AttackAnimation.Phase(0.8f, 0.3f, 0.8f, 0.85f, 1.8f, 0.85f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND2)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(0.5F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F)),

                        new AttackAnimation.Phase(0.85f, 0.3f, 0.85f, 0.9f, 1.8f, 0.9f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND2)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(0.5F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F)),

                        new AttackAnimation.Phase(0.9f, 0.3f, 0.9f, 0.95f, 1.8f, 0.95f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND2)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(0.5F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F)),

                        new AttackAnimation.Phase(0.95f, 0.3f, 0.95f, 1.0f, 1.8f, 1.0f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND2)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(0.5F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F)),

                        new AttackAnimation.Phase(1.0f, 0.3f, 1.05f, 1.0f, 1.8f, 1.05f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND2)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(0.5F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F)),

                        new AttackAnimation.Phase(1.05f, 0.3f, 1.05f, 1.1f, 1.8f, 1.1f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND2)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(0.5F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F)),

                        new AttackAnimation.Phase(1.1f, 0.3f, 1.1f, 1.15f, 1.8f, 1.15f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND2)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(0.5F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F)),

                        new AttackAnimation.Phase(1.15f, 0.3f, 1.15f, 1.2f, 1.8f, 1.2f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND2)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(0.5F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F)),

                        new AttackAnimation.Phase(1.2f, 0.3f, 1.2f, 1.25f, 1.8f, 1.25f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND2)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(0.5F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F)),

                        new AttackAnimation.Phase(1.25f, 0.3f, 1.25f, 1.3f, 1.8f, 1.3f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND2)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(0.5F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F)),

                        new AttackAnimation.Phase(1.3f, 0.3f, 1.3f, 1.35f, 1.8f, 1.7f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND2)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.setter(0.5F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F)),

                        new AttackAnimation.Phase(1.8f, 0.3f, 2.05f, 2.1f, 2.8f, 50.0f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.TORNADO)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(7.1F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
                                .addProperty(AttackPhaseProperty.SWING_SOUND,EpicFightSounds.WHOOSH_SHARP.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(2.9F))

                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED,1.95f)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL, true)
                        .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME,TimePairList.create(0.2f,3f))
                        .addEvents(StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(
                                (e, s, p) ->
                                        e.getOriginal().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 45, 7, true, false, false)), AnimationEvent.Side.SERVER
                        ))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        WARSICKLE_AUTO1 = builder.nextAccessor("biped/combat/warsickle_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.3f, 0.45f, 1.0f, 0.6f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F))
                        ,

                        new AttackAnimation.Phase(0.6f, 0.374f, 0.6f, 0.8f, 1.0f, 31.51f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(5F))
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                                .addProperty(AttackPhaseProperty.SWING_SOUND,EpicFightSounds.WHOOSH_SHARP.get())
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.32F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        WARSICKLE_AUTO2 = builder.nextAccessor("biped/combat/warsickle_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.25f, 0.45f, 1.2f, 0.6f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.6F))
                        ,

                        new AttackAnimation.Phase(0.6f, 0.374f, 0.9f, 1.2f, 1.2f, 13.51f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(5F))
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.32F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );
        WARSICKLE_AUTO3 = builder.nextAccessor("biped/combat/warsickle_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.32f, 0.45f, 1.2f, 0.6f, InteractionHand.MAIN_HAND, biped.get().toolR, DawnDayCollider.BAT_BACK)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.3F))
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(3F))
                                .addProperty(AttackPhaseProperty.SWING_SOUND,EpicFightSounds.WHOOSH_ROD.get())

                        ,

                        new AttackAnimation.Phase(0.6f, 0.374f, 0.7f, 1.0f, 1.2f, 13.51f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(5F))
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.2F))
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.32F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        WARSICKLE_AUTO4 = builder.nextAccessor("biped/combat/warsickle_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.45f, 0.6f, 1.2f, 0.6f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.2F))
                                .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)


                        ,

                        new AttackAnimation.Phase(0.6f, 0.374f, 0.73f, 0.9f, 1.2f, 13.51f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(55F))
                                .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.EVISCERATE)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.7F))
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.32F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );



        IRON_FIST_AUTO1 = builder.nextAccessor("biped/combat/iron_fist_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.22f, 0.27f, 0.55f, 0.36f, InteractionHand.MAIN_HAND, biped.get().toolR, null),

                        new AttackAnimation.Phase(0.37f, 0.374f, 0.45f, 0.50f, 0.55f, 3.51f, InteractionHand.MAIN_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(5F))
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.62F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        IRON_FIST_AUTO2 = builder.nextAccessor("biped/combat/iron_fist_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.18f, 0.30f, 1.3f, 0.36f, InteractionHand.MAIN_HAND, biped.get().elbowR, null),

                        new AttackAnimation.Phase(0.37f, 0.374f, 0.4f, 0.58f, 1.3f, 0.81f, InteractionHand.MAIN_HAND, biped.get().kneeL, null),

                        new AttackAnimation.Phase(0.81f, 0.5f, 0.9f, 1.2f, 1.3f, 3.51f, InteractionHand.MAIN_HAND, biped.get().toolL, null)
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.82F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        IRON_FIST_AUTO3 = builder.nextAccessor("biped/combat/iron_fist_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.10f, 0.15f, 0.2f, 1.1f, 0.21f, InteractionHand.MAIN_HAND, biped.get().kneeR, DawnDayCollider.IRON_FIST_KICK),

                        new AttackAnimation.Phase(0.22f, 0.23f, 0.3f, 0.4f, 1.1f, 0.4f, InteractionHand.MAIN_HAND, biped.get().kneeR, DawnDayCollider.IRON_FIST_KICK),

                        new AttackAnimation.Phase(0.41f, 0.5f, 0.58f, 0.65f, 1.1f, 0.7f, InteractionHand.MAIN_HAND, biped.get().kneeR, DawnDayCollider.IRON_FIST_KICK),

                        new AttackAnimation.Phase(0.81f, 0.8f, 0.95f, 1.05f, 1.1f, 3.51f, InteractionHand.MAIN_HAND, biped.get().kneeL, DawnDayCollider.IRON_FIST_REACH)
                                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER,ValueModifier.adder(6))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.2f))
                                .addProperty(AttackPhaseProperty.HIT_SOUND,EpicFightSounds.BLUNT_HIT_HARD.get())
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.82F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        IRON_FIST_AUTO4 = builder.nextAccessor("biped/combat/iron_fist_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.13f, 0.26f, 0.8f, 0.36f, InteractionHand.MAIN_HAND, biped.get().toolL, DawnDayCollider.IRON_FIST_REACH),

                        new AttackAnimation.Phase(0.61f, 0.5f, 0.65f, 0.8f, 0.8f, 3.51f, InteractionHand.MAIN_HAND, biped.get().kneeR, DawnDayCollider.IRON_FIST_KICK)
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.82F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        IRON_FIST_AUTO5 = builder.nextAccessor("biped/combat/iron_fist_auto5", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.41F, 0.73F, 0.8F, 1.33F, DawnDayCollider.IRON_FIST_REACH, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.4f))
                        .addProperty(AttackPhaseProperty.HIT_SOUND,EpicFightSounds.BLUNT_HIT_HARD.get())
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.8F)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL,true)
                        .addProperty(AnimationProperty.ActionAnimationProperty.NO_GRAVITY_TIME, TimePairList.create(0.3F, 0.75F))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        IRON_FIST_AIRSLASH = builder.nextAccessor("biped/combat/iron_fist_airslash", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.22f, 0.28f, 1.4f, 0.36f, InteractionHand.MAIN_HAND, biped.get().kneeL, null),

                        new AttackAnimation.Phase(0.37f, 0.374f, 0.4f, 0.58f, 1.4f, 0.81f, InteractionHand.MAIN_HAND, biped.get().kneeR, null),

                        new AttackAnimation.Phase(0.81f, 0.5f, 0.95f, 1.05f, 1.4f, 3.51f, InteractionHand.MAIN_HAND, biped.get().kneeL, DawnDayCollider.IRON_FIST_REACH)
                                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER,ValueModifier.adder(6))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.2f))
                                .addProperty(AttackPhaseProperty.HIT_SOUND,EpicFightSounds.BLUNT_HIT_HARD.get())
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.82F)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL,true)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(AnimationProperty.ActionAnimationProperty.NO_GRAVITY_TIME, TimePairList.create(0.0F, 1.25F))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        IRON_FIST_DASH = builder.nextAccessor("biped/combat/iron_fist_dash", (accessor) ->
                new DashAttackAnimation(0.12F, 0.11F, 0.33F, 0.4F, 0.53F, DawnDayCollider.IRON_FIST_KICK, biped.get().kneeR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.1f))
                        .addProperty(AttackPhaseProperty.HIT_SOUND,EpicFightSounds.BLUNT_HIT_HARD.get())
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.9F)
                        .addProperty(AttackAnimationProperty.RESET_PLAYER_COMBO_COUNTER,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        TREMENDOUS_RETALIATION = builder.nextAccessor("biped/skill/tremedeous_retaliation", (accessor) ->
                new AttackAnimation(0.12F, 0.11F, 0.35F, 0.4F, 1.8F, DawnDayCollider.GROUNDSLAM, biped.get().rootJoint, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.1f))
                        .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER,ValueModifier.adder(15.0f))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
                        .addProperty(AttackPhaseProperty.HIT_SOUND,EpicFightSounds.BLUNT_HIT_HARD.get())
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.9F)
                        .addProperty(AttackAnimationProperty.RESET_PLAYER_COMBO_COUNTER,false)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(0.05f, (e, s, p) ->{
                                    e.getOriginal().level().playSound(
                                            null,
                                            e.getOriginal().blockPosition(),
                                            SoundEvents.RAVAGER_ROAR,
                                            SoundSource.PLAYERS,
                                            2.1F,
                                            1.3F
                                    );

                                }, AnimationEvent.Side.SERVER),

                                AnimationEvent.InTimeEvent.create(1.3f, (e, s, p) ->{
                                    e.getOriginal().level().playSound(
                                            null,
                                            e.getOriginal().blockPosition(),
                                            EpicFightSounds.WHOOSH_BIG.get(),
                                            SoundSource.PLAYERS,
                                            2.0F,
                                            0.9F
                                    );

                                }, AnimationEvent.Side.SERVER),
                                AnimationEvent.InTimeEvent.create(0.5f, (e, s, p) ->{
                                    e.getOriginal().level().playSound(
                                            null,
                                            e.getOriginal().blockPosition(),
                                            SoundEvents.BELL_RESONATE,
                                            SoundSource.PLAYERS,
                                            2.0F,
                                            1.1F
                                    );

                                }, AnimationEvent.Side.SERVER),
                                AnimationEvent.InTimeEvent.create(
                                        0.23f,
                                        (e, s, p) -> {

                                            LivingEntity entity = e.getOriginal();

                                            int particleCount = 180 + entity.getRandom().nextInt(60);

                                            for (int i = 0; i < particleCount; i++) {

                                                double x = entity.getRandom().nextDouble() * 2.0D - 1.0D;
                                                double y = entity.getRandom().nextDouble() * 2.0D - 1.0D;
                                                double z = entity.getRandom().nextDouble() * 2.0D - 1.0D;

                                                double length = Math.sqrt(
                                                        x * x + y * y + z * z
                                                );

                                                if (length == 0.0D) {
                                                    continue;
                                                }

                                                x /= length;
                                                y /= length;
                                                z /= length;

                                                double speed =
                                                        0.2D + entity.getRandom().nextDouble() * 0.5D;

                                                double motionX = x * speed;
                                                double motionY = y * speed;
                                                double motionZ = z * speed;

                                                double startX = entity.getX();
                                                double startY = entity.getY() + entity.getBbHeight() * 0.5D;
                                                double startZ = entity.getZ();

                                                entity.level().addParticle(
                                                        ParticleTypes.CLOUD,

                                                        startX,
                                                        startY,
                                                        startZ,

                                                        motionX,
                                                        motionY,
                                                        motionZ
                                                );
                                            }
                                        },
                                        AnimationEvent.Side.CLIENT
                                )
                        )
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        0.3f,

                                        (e, s, p) -> {
                                            e.getOriginal().heal(e.getOriginal().getMaxHealth() * 0.25f );
                                        }, AnimationEvent.Side.SERVER
                                ))
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        1.2f,

                                        (e, s, p) -> {

                                            LivingEntity entity = e.getOriginal();

                                            entity.addEffect(
                                                    new MobEffectInstance(
                                                            DawnDayEffects.MIGHT.get(),
                                                            600, 0, false, false, true
                                                    )
                                            );
                                        }, AnimationEvent.Side.SERVER
                                ),
                                AnimationEvent.InTimeEvent.create(
                                        1.2f,

                                        (e, s, p) -> {

                                            LivingEntity entity = e.getOriginal();

                                            entity.addEffect(
                                                    new MobEffectInstance(
                                                            EpicFightMobEffects.STUN_IMMUNITY.get(),
                                                            600, 0, false, false, true
                                                    )
                                            );
                                        }, AnimationEvent.Side.SERVER
                                )
                        )
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));




        SEPUKKU = builder.nextAccessor(
                "biped/skill/sepukku",
                ac -> new LongHitAnimation(0.0f, ac, Armatures.BIPED)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        1.15f,


                                        (entitypatch, s, p) -> {

                                            if (entitypatch.getOriginal() instanceof Player player && player.isCreative()) {
                                                return;
                                            }

                                            float maxHealth =
                                                    entitypatch.getOriginal().getMaxHealth();

                                            float damage =
                                                    1.5f + maxHealth * 0.3F;

                                            if (entitypatch.getOriginal().hasEffect(DawnDayEffects.DRAINDED.get()) ||
                                                    entitypatch.getOriginal().hasEffect(DawnDayEffects.SEPUKKU.get())) {


                                                damage = 3 + maxHealth * 0.6F;
                                            }



                                            entitypatch.getOriginal().hurt(
                                                    entitypatch.getOriginal()
                                                            .damageSources()
                                                            .genericKill(),
                                                    damage
                                            );

                                        }, AnimationEvent.Side.SERVER
                                ),
                                AnimationEvent.InTimeEvent.create(1.05f, (e, s, p) ->{
                                    e.getOriginal().level().playSound(
                                            null,
                                            e.getOriginal().blockPosition(),
                                            DawnDaySounds.CRITICAL_HIT.get(),
                                            SoundSource.PLAYERS,
                                            1.0F,
                                            1.3F
                                    );

                                }, AnimationEvent.Side.SERVER),

                                AnimationEvent.InTimeEvent.create(2.25f, (e, s, p) ->{
                                    e.getOriginal().level().playSound(
                                            null,
                                            e.getOriginal().blockPosition(),
                                            DawnDaySounds.PULL_OUT.get(),
                                            SoundSource.PLAYERS,
                                            1.0F,
                                            1.3F
                                    );

                                }, AnimationEvent.Side.SERVER),


                                AnimationEvent.InTimeEvent.create(
                                        1.05f,
                                        (e, s, p) -> {

                                            LivingEntity entity = e.getOriginal();

                                            int particleCount = 220 + entity.getRandom().nextInt(60);

                                            for (int i = 0; i < particleCount; i++) {

                                                double offsetX =
                                                        (entity.getRandom().nextDouble() - 0.5D)
                                                                * entity.getBbWidth();

                                                double offsetY =
                                                        entity.getRandom().nextDouble()
                                                                * entity.getBbHeight();

                                                double offsetZ =
                                                        (entity.getRandom().nextDouble() - 0.5D)
                                                                * entity.getBbWidth();


                                                double motionX =
                                                        (entity.getRandom().nextDouble() - 0.5D)
                                                                * 1.2D;

                                                double motionY =
                                                        entity.getRandom().nextDouble()
                                                                * 0.8D;

                                                double motionZ =
                                                        (entity.getRandom().nextDouble() - 0.5D)
                                                                * 1.2D;

                                                entity.level().addParticle(
                                                        EpicFightParticles.BLOOD.get(),

                                                        entity.getX() + offsetX,
                                                        entity.getY() + offsetY,
                                                        entity.getZ() + offsetZ,

                                                        motionX,
                                                        motionY,
                                                        motionZ
                                                );
                                            }

                                        },
                                        AnimationEvent.Side.CLIENT
                                )
                        )
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        2.6f,

                                        (e, s, p) -> {

                                            LivingEntity entity = e.getOriginal();

                                            entity.addEffect(
                                                    new MobEffectInstance(
                                                            DawnDayEffects.SEPUKKU.get(),
                                                            600, 0, false, false, true
                                                    )
                                            );
                                        }, AnimationEvent.Side.SERVER
                                )
                        )



        );



        MILADY_ONEHANDED_RUN = builder.nextAccessor("biped/living/milady_onehanded_run", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        SAW_IDLE = builder.nextAccessor("biped/living/saw_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        BAT_IDLE = builder.nextAccessor("biped/living/nailbat_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        TPOSE = builder.nextAccessor("biped/living/rest_pose", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        SABER_IDLE = builder.nextAccessor("biped/living/saber_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        KNIFE_ONEHAND_IDLE = builder.nextAccessor("biped/living/knife_onehand_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        KNIFE_DUAL_IDLE = builder.nextAccessor("biped/living/knife_dual_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        SICKLE_DUAL_IDLE = builder.nextAccessor("biped/living/sickle_dual_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));


        MILADY_WALK = builder.nextAccessor("biped/living/milady_onehanded_walk", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        BACKHAND_BLADE_IDLE = builder.nextAccessor("biped/living/backhand_blade_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        BACKHAND_BLADE_WALK = builder.nextAccessor("biped/living/backhand_blade_walk", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        BACKHAND_BLADE_RUN = builder.nextAccessor("biped/living/backhand_blade_run", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        MILADY_SPECIAL_WALK = builder.nextAccessor("biped/living/milady_special_walk", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        MILADY_TWOHANDED_WALK = builder.nextAccessor("biped/living/milady_twohanded_walk", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        MILADY_ONEHAND_IDLE = builder.nextAccessor("biped/living/milady_onehand_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        MILADY_DUAL_IS_IDLE = builder.nextAccessor("biped/living/milady_dual_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        MILADY_SPECIAL_IDLE = builder.nextAccessor("biped/living/milady_special_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        MILADY_TWOHANDED_IS_IDLE = builder.nextAccessor("biped/living/milady_twohanded_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        HALBERD_IDLE = builder.nextAccessor("biped/living/halberd_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        BATTLESTAFF_IDLE = builder.nextAccessor("biped/living/battlestaff_idle", ac ->
                new StaticAnimation(0.12F, true, ac, biped));

        SABER_AUTO1 = builder.nextAccessor("biped/combat/saber_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.2F, 0.30F, 0.53F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SABER_AUTO2 = builder.nextAccessor("biped/combat/saber_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.31F, 0.4F, 0.60F, 0.63F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));


        SABER_AUTO3 = builder.nextAccessor("biped/combat/saber_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.2F, 0.30F, 0.53F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.7F))
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(13F))
                        .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SABER_AUTO4 = builder.nextAccessor("biped/combat/saber_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.10f, 0.3f, 0.4f, 1.2f, 0.50f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F)),

                        new AttackAnimation.Phase(0.51f, 0.52f, 0.90f, 1.12f, 1.2f, 3.51f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F)))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SABER_AUTO5 = builder.nextAccessor("biped/combat/saber_auto5", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.4F, 0.50F, 0.7F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SABER_AUTO6 = builder.nextAccessor("biped/combat/saber_auto6", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.5F, 0.60F, 0.8F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SABER_AIRSLASH = builder.nextAccessor("biped/combat/saber_airslash", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.10f, 0.3f, 0.4f, 1.2f, 0.50f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F)),

                        new AttackAnimation.Phase(0.51f, 0.52f, 0.90f, 1.12f, 1.2f, 3.51f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.2F)))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SABER_DASH = builder.nextAccessor("biped/combat/saber_dash", (accessor) ->
                new DashAttackAnimation(0.12F, 0.31F, 0.4F, 0.60F, 0.63F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MESSER_DUAL_AUTO1 = builder.nextAccessor("biped/combat/messer_dual_auto1", (accessor) ->
                        new BasicAttackAnimation(0.12F, accessor, biped,
                                new AttackAnimation.Phase(0.0f, 0.10f, 0.5f, 0.72f, 1.1f, 0.76f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                                ,

                                new AttackAnimation.Phase(0.77f, 0.78f, 0.87f, 1.02f, 1.1f, 1.81f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.4F))
                                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(10F))
                        )

                                .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                                .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MESSER_DUAL_AUTO2 = builder.nextAccessor("biped/combat/messer_dual_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.40F, 0.58F, 0.87F, DawnDayCollider.KNIFE_DASH, biped.get().head, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(25F))
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_SHARP.get())
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MESSER_DUAL_AUTO3 = builder.nextAccessor("biped/combat/messer_dual_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.10f, 0.8f, 0.92f, 1.3f, 0.92f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.4F))
                        ,

                        new AttackAnimation.Phase(1.0f, 0.93f, 1.00f, 1.1f, 1.33f, 3.51f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.6F))
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(10F))
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        ECLIPSE_ATTACK1 = builder.nextAccessor("biped/combat/eclipse_attack1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.2F, 0.38F, 0.58F, 0.9F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.2F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        ECLIPSE_ATTACK2 = builder.nextAccessor("biped/combat/eclipse_attack2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.2F, 0.38F, 0.58F, 0.9F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.2F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        NIGHTINGALE_AIRSLASH = builder.nextAccessor("biped/combat/nightingale_thrust", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.2F, 0.37F, 0.55F, 0.8F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.4F))
                        .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_PUSH_BACK)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.5F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        NIGHTINGALE_AUTO1 = builder.nextAccessor("biped/combat/nightingale_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.2F, 0.24F, 0.35F, 0.7F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.5F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        NIGHTINGALE_AUTO2 = builder.nextAccessor("biped/combat/nightingale_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.2F, 0.35F, 0.55F, 0.7F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_PUSH_BACK)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.5F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        NIGHTINGALE_AUTO3 = builder.nextAccessor("biped/combat/nightingale_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.2F, 0.35F, 0.55F, 0.7F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_FAR)
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER,ValueModifier.adder(30f))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.5F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        NIGHTINGALE_AUTO4 = builder.nextAccessor("biped/combat/nightingale_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.2F, 0.65F, 0.85F, 1.1F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.3F))
                        .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_MOW_DOWN)
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER,ValueModifier.adder(30f))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.5F)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL,false)
                       // .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME,TimePairList.create(0.43f,0.8f))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        NIGHTINGALE_DASH = builder.nextAccessor("biped/combat/nightingale_dash", (accessor) ->
                new DashAttackAnimation(0.12F, 0.2F, 0.48F, 0.7F, 1.2F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.7F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        NIGHTINGALE_DASH_NEW = builder.nextAccessor("biped/combat/nightingale_dash_new", (accessor) ->
                new DashAttackAnimation(0.12F, 0.2F, 0.67F, 0.84F, 1.2F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_PUSH_BACK)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.7F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MESSER_ONEHANDED_AUTO1 = builder.nextAccessor("biped/combat/messer_onehanded_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.40F, 0.58F, 0.87F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.2F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MESSER_ONEHANDED_AUTO2 = builder.nextAccessor("biped/combat/messer_onehanded_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.40F, 0.58F, 0.87F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MESSER_ONEHANDED_AUTO3 = builder.nextAccessor("biped/combat/messer_onehanded_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.40F, 0.58F, 1.27F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.2F))
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(15F))
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BAT_AUTO1 = builder.nextAccessor("biped/combat/nailbat_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.49F, 0.76F, 0.87F, DawnDayCollider.BAT_LONGER, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.7F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.1F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BAT_AUTO2 = builder.nextAccessor("biped/combat/nailbat_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.42F, 0.72F, 0.83F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.2F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BAT_AUTO3 = builder.nextAccessor("biped/combat/nailbat_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.4f, 0.6f, 1.9f, 0.70f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.3F)),


                        new AttackAnimation.Phase(0.71f, 0.8f, 1.0f, 1.25f, 1.9f, 1.26f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8F)),

                        new AttackAnimation.Phase(1.27f, 1.3f, 1.57f, 1.82f, 2.2f, 3.51f, InteractionHand.MAIN_HAND, biped.get().toolR, DawnDayCollider.BAT_LONGER)
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.5F)))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.2F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BAT_AUTO4 = builder.nextAccessor("biped/combat/nailbat_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.26F, 0.55F, 0.83F, 2.39F, DawnDayCollider.BAT_LONGER, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.8F))
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(15f))
                        .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get())
                        .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(2))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.2F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BAT_AIRSLASH = builder.nextAccessor("biped/combat/nailbat_airslash", ac ->
                new AirSlashAnimation(0.12F, 0.25f, 0.52f, 0.9f, DawnDayCollider.BAT_LONGER, biped.get().toolR, ac, biped)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL, false)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.2F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );
        BAT_DASH = builder.nextAccessor("biped/combat/nailbat_dash", (accessor) ->
                new DashAttackAnimation(0.12F, 0.21F, 0.33F, 0.50F, 0.63F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.2F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        0.34F,
                                        Animations.ReusableSources.FRACTURE_GROUND_SIMPLE,
                                        AnimationEvent.Side.CLIENT
                                ).params(new Vec3f(-0.0F, 0.25F, -2.0F), Armatures.BIPED.get().rootJoint, 1.3D, 1.4F))

        );

        NAILBAT_DUAL_AUTO1 = builder.nextAccessor("biped/combat/nailbat_dual_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.75f, 0.9f, 1.8f, 0.90f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(1.5F))
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F)),


                        new AttackAnimation.Phase(1.27f, 0.3f, 1.5f, 1.62f, 1.8f, 3.51f, InteractionHand.MAIN_HAND, biped.get().toolR, DawnDayCollider.BAT_LONGER)
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get())
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(2.5F))
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.4F)))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.1F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        NAILBAT_DUAL_AUTO2 = builder.nextAccessor("biped/combat/nailbat_dual_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.57f, 0.7f, 1.1f, 0.7f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(1.5F))
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8F)),


                        new AttackAnimation.Phase(0.7f, 0.2f, 0.71f, 1.0f, 1.1f, 3.51f, InteractionHand.OFF_HAND, biped.get().toolL, DawnDayCollider.BAT_LONGER)
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get())
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(2.5F))
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.9F)))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.1F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        NAILBAT_DUAL_AUTO3 = builder.nextAccessor("biped/combat/nailbat_dual_auto3", (accessor) ->
                        new BasicAttackAnimation(0.12F, 0.21F, 0.98F, 1.10F, 1.43F, DawnDayCollider.HOOKCLAWS_SPECIAL, biped.get().rootJoint, accessor, biped)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(2.0F))
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(3.5F))
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get())
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.1F)
                                .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
                                .addEvents(
                                        AnimationEvent.InTimeEvent.create(
                                                1.02F,
                                                Animations.ReusableSources.FRACTURE_GROUND_SIMPLE,
                                                AnimationEvent.Side.CLIENT
                                        ).params(new Vec3f(1.0F, 0.25F, -2.0F), Armatures.BIPED.get().rootJoint, 2.5D, 2.5F))
        );
        NAILBAT_DUAL_AIRSLASH = builder.nextAccessor("biped/combat/nailbat_dual_airslash", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.21F, 0.5F, 0.6F, 1.03F, DawnDayCollider.HOOKCLAWS_SPECIAL, biped.get().rootJoint, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.2F))
                        .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(3.5F))
                        .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get())
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.1F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        0.55F,
                                        Animations.ReusableSources.FRACTURE_GROUND_SIMPLE,
                                        AnimationEvent.Side.CLIENT
                                ).params(new Vec3f(1.0F, 0.25F, -2.0F), Armatures.BIPED.get().rootJoint, 1.4D, 1.4F))
        );

        NAILBAT_DUAL_DASH = builder.nextAccessor("biped/combat/nailbat_dual_dash", (accessor) ->
                new DashAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.20f, 0.45f, 0.62f, 1.4f, 0.66f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(1.5F))
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8F)),


                        new AttackAnimation.Phase(0.66f, 0.2f, 0.68f, 0.86f, 1.4f, 3.51f, InteractionHand.OFF_HAND, biped.get().toolL, DawnDayCollider.BAT_LONGER)
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get())
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(2.5F))
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.9F)))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.1F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SAW_AUTO1 = builder.nextAccessor("biped/combat/saw_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.2f, 0.58f, 0.90f, 0.59f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_ROD.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.15F)),

                        new AttackAnimation.Phase(0.4f, 0.4f, 0.9f, 1.20f, 0.98f, 2.82f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.2F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.EMPTY)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER,ValueModifier.adder(25))
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT.get()))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.0F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SAW_AUTO2 = builder.nextAccessor("biped/combat/saw_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.16F, 0.3F, 0.55F, 0.80F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.4F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.1F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SAW_AUTO3 = builder.nextAccessor("biped/combat/saw_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.16F, 0.17F, 0.33F, 0.50F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.4F))
                        .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackPhaseProperty.HIT_SOUND,EpicFightSounds.BLADE_RUSH_FINISHER.get())
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.1F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SAW_AUTO4 = builder.nextAccessor("biped/combat/saw_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.27f, 0.37f, 1.70f, 0.39f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_ROD.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.85F)),

                        new AttackAnimation.Phase(0.41f, 0.42f, 0.65f, 0.75f, 1.78f, 2.82f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.BONE_SAW_AUTO4)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.6F))
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER,ValueModifier.adder(25))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.EMPTY)
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get()))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.2F)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL, true)
                        .addProperty(AnimationProperty.ActionAnimationProperty.NO_GRAVITY_TIME, TimePairList.create(0.2F, 0.4F))
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        0.65F,
                                        Animations.ReusableSources.FRACTURE_GROUND_SIMPLE,
                                        AnimationEvent.Side.CLIENT
                                ).params(new Vec3f(-0.0F, 0.25F, -3.0F), Armatures.BIPED.get().rootJoint, 2.5D, 3.5F))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        IUDEX_HALBERD_AIRSLASH = builder.nextAccessor("biped/combat/iudex_halberd_airslash", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.5F, 0.65F, 0.85F, 1.0F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        IUDEX_HALBERD_AUTO1 = builder.nextAccessor("biped/combat/iudex_halberd_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.5F, 0.65F, 0.85F, 1.0F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addEvents(AnimationEvent.InTimeEvent.create(0.74F, Animations.ReusableSources.FRACTURE_GROUND_SIMPLE, AnimationEvent.Side.CLIENT).params(
                                new Vec3f(-2.0F, 0.5F, 1.0F), Armatures.BIPED.get().rootJoint, 1.1D, 1.55F))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));


        IUDEX_HALBERD_AUTO2 = builder.nextAccessor("biped/combat/iudex_halberd_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.5F, 0.73F, 0.90F, 1.2F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        IUDEX_HALBERD_AUTO3 = builder.nextAccessor("biped/combat/iudex_halberd_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.5F, 0.8F, 0.88F, 1.2F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addEvents(AnimationEvent.InTimeEvent.create(0.84F, Animations.ReusableSources.FRACTURE_GROUND_SIMPLE, AnimationEvent.Side.CLIENT).params(
                                new Vec3f(2.0F, 0.5F, -2.0F), Armatures.BIPED.get().rootJoint, 1.1D, 1.55F))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        IUDEX_HALBERD_AUTO4 = builder.nextAccessor("biped/combat/iudex_halberd_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.5F, 0.85F, 1.0F, 1.2F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.IMPACT_MODIFIER,ValueModifier.adder(1f))
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(1.1f))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addEvents(AnimationEvent.InTimeEvent.create(0.94F, Animations.ReusableSources.FRACTURE_GROUND_SIMPLE, AnimationEvent.Side.CLIENT).params(
                                new Vec3f(2.0F, 0.5F, -2.0F), Armatures.BIPED.get().rootJoint, 1.6D, 2.1F))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        IUDEX_HALBERD_DASH = builder.nextAccessor("biped/combat/iudex_halberd_dash", (accessor) ->
                new DashAttackAnimation(0.12F, 0.5F, 0.39F, 0.67F, 0.9F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER,ValueModifier.multiplier(0.6f))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));


        BATTLESTAFF_AUTO1 = builder.nextAccessor("biped/combat/battlestaff_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.16F, 0.35F, 0.5F, 0.85F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BATTLESTAFF_AUTO2 = builder.nextAccessor("biped/combat/battlestaff_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.16F, 0.35F, 0.52F, 0.9F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.HIT_SOUND,EpicFightSounds.BLUNT_HIT_HARD.get())
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));


        BATTLESTAFF_AUTO4 = builder.nextAccessor("biped/combat/battlestaff_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.3f, 0.4f, 1.6f, 0.8f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.6F)),


                        new AttackAnimation.Phase(0.8f, 0.45f, 1.0f, 1.15f, 1.6f, 5.9f, InteractionHand.MAIN_HAND, biped.get().toolR, null))
                        .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get())
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1F))


                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BATTLESTAFF_AUTO5 = builder.nextAccessor("biped/combat/battlestaff_auto5", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.01f, 0.05f, 0.25f, 1.2f, 0.32f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.9F))
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT.get()),

                        new AttackAnimation.Phase(0.32f, 0.3f, 0.45f, 0.5f, 1.25f, 1.98f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.4F))
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(5))
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.AIR_BURST)
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get()))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.5F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BATTLESTAFF_AUTO3_REFINED= builder.nextAccessor("biped/combat/battlestaff_auto3_refined", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.34f, 0.46f, 1.1f, 0.5f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.9F))
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get())
                                .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.AIR_BURST)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_ROD.get()),


                        new AttackAnimation.Phase(0.6f, 0.2f, 0.67f, 0.8f, 1.1f, 5.9f, InteractionHand.MAIN_HAND, biped.get().toolR, null))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.4F))


                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BATTLESTAFF_AUTO4_REFINED = builder.nextAccessor("biped/combat/battlestaff_auto4_refined", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.16F, 0.53F, 0.7F, 0.9F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.HIT_SOUND,EpicFightSounds.BLUNT_HIT_HARD.get())
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BATTLESTAFF_DASH = builder.nextAccessor("biped/combat/battlestaff_dash", (accessor) ->
                new DashAttackAnimation(0.12F, accessor, biped,

                        new AttackAnimation.Phase(0.0f, 0.1f, 0.1f, 0.18f, 0.9f, 0.3f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_ROD.get()),

                        new AttackAnimation.Phase(0.31f, 0.35f, 0.3f, 0.6f, 0.9f, 2f, InteractionHand.MAIN_HAND, biped.get().toolR, null))
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4f))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.6F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        BATTLESTAFF_AIRSLASH = builder.nextAccessor("biped/combat/battlestaff_airslash", ac ->
                new AirSlashAnimation(0.12F, 0.25f, 0.46f, 0.6f, DawnDayCollider.BAT_LONGER, biped.get().toolR, ac, biped)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL, false)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.2F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));


        MILADY_ONEHAND_AUTO1 = builder.nextAccessor("biped/combat/milady_onehand_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.3F, 0.38F, 0.52F, 0.65F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.milady_light_sweep.get())
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true)
        );

        MILADY_ONEHAND_AUTO2 = builder.nextAccessor("biped/combat/milady_onehand_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.3F, 0.55F, 0.7F, 0.8F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_ONEHAND_AUTO3 = builder.nextAccessor("biped/combat/milady_onehand_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.1F, 0.28F, 0.48F, 0.54F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_ONEHAND_AUTO4 = builder.nextAccessor("biped/combat/milady_onehand_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.1F, 0.42F, 0.6F, 0.68F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_ONEHAND_DASH = builder.nextAccessor("biped/combat/milady_onehand_dash", (accessor) ->
                new DashAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.05f, 0.12f, 0.35f, 0.7f, 5.5f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier( 1.1083F)))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_ONEHAND_AUTO5 = builder.nextAccessor("biped/combat/milady_onehand_auto5", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.2f, 0.3f, 0.46f, 1.4F, 0.5f, InteractionHand.MAIN_HAND, biped.get().toolR, null),

                        new AttackAnimation.Phase(0.7f, 0.2f, 1.05f, 1.2f, 1.4f, 5.5f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier( 1.183F)))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_ONEHAND_AIRSLASH = builder.nextAccessor("biped/combat/milady_onehand_airslash", (accessor) ->
                new AirSlashAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.2f, 0.43f, 0.6f, 0.9f, 5.5f, InteractionHand.MAIN_HAND, biped.get().toolR, null)

                       )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME,TimePairList.create(0.1f,0.36f))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));


        SKULL_RUPTURE = builder.nextAccessor("biped/skill/skull_rupture", ac ->
                new AttackAnimation(0.1f, 0.5f, 0.7f, 1.1f, 4f, InteractionHand.MAIN_HAND, DawnDayCollider.BATTLESTAFF_FRONT, biped.get().toolR, ac, biped)
                        .addProperty(AttackPhaseProperty.HIT_SOUND, DawnDaySounds.poise_break.get())
                        .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_BIG.get())
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true) // remove if fault
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(AttackAnimationProperty.CANCELABLE_MOVE, false)
                        .addEvents(StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(
                                (e, s, p) ->
                                        e.getOriginal().addEffect(new MobEffectInstance(EpicFightMobEffects.STUN_IMMUNITY.get(), 2, 60)), AnimationEvent.Side.SERVER
                        ))
        );

        MILADY_KNUCKLE_INNATE = builder.nextAccessor("biped/skill/milady/milady_special_knuckle_strike", ac ->
                new AttackAnimation(0.1f, 0.2f, 0.5f, 0.6f, 1.0f, InteractionHand.MAIN_HAND, ColliderPreset.HEAD, biped.get().elbowR, ac, biped)
                        .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get())
                        .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_BIG.get())
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false) // remove if fault
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(AttackAnimationProperty.CANCELABLE_MOVE, false)
                        .addEvents(StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(
                                (e, s, p) ->
                                        e.getOriginal().addEffect(new MobEffectInstance(EpicFightMobEffects.STUN_IMMUNITY.get(), 25, 60)), AnimationEvent.Side.SERVER
                        ))
        );
        KNAUFSCHLAG = builder.nextAccessor("biped/skill/knaufschlag", ac ->
                new AttackAnimation(0.12f, 0.4f, 0.61f, 0.685f, 1.2f, InteractionHand.MAIN_HAND, ColliderPreset.HEAD, biped.get().elbowR, ac, biped)
                        .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.NEUTRALIZE_BOSSES.get())
                        .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_ROD.get())
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(AttackAnimationProperty.CANCELABLE_MOVE, false)
                        .addEvents(StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(
                                (e, s, p) ->
                                        e.getOriginal().addEffect(new MobEffectInstance(EpicFightMobEffects.STUN_IMMUNITY.get(), 30, 0, true, false, false)), AnimationEvent.Side.SERVER
                        ))
        );
        PIERCING_FANG = builder.nextAccessor("biped/skill/piercing_fang", ac ->
                new AttackAnimation(0.1f, 0.2f, 0.5f, 1.1f, 20f, InteractionHand.MAIN_HAND, DawnDayCollider.LIGHT_GREATSWORD, biped.get().toolR, ac, biped)
                        .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true) // remove if fault
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(AttackAnimationProperty.CANCELABLE_MOVE, false)
                        .addEvents(StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(
                                (e, s, p) ->
                                        e.getOriginal().addEffect(new MobEffectInstance(EpicFightMobEffects.STUN_IMMUNITY.get(), 2, 60)), AnimationEvent.Side.SERVER
                        ))
        );
        SPEARING_STRIKE = builder.nextAccessor("biped/skill/spearing_strike", ac ->
                new AttackAnimation(0.1f, 0.2f, 0.2f, 0.95f, 20f, InteractionHand.MAIN_HAND, DawnDayCollider.HALBERD_INNATE, biped.get().toolR, ac, biped)

                        .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_dual_slash.get())
                        .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true) // remove if fault
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL, false)
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(AttackAnimationProperty.CANCELABLE_MOVE, false)
                        .addEvents(AnimationEvent.InTimeEvent.create(0.36F, Animations.ReusableSources.FRACTURE_GROUND_SIMPLE, AnimationEvent.Side.CLIENT).params(new Vec3f(2.0F, 0.25F, -5.0F), Armatures.BIPED.get().toolR, 1.5D, 0.55F))
                        .addEvents(AnimationEvent.InTimeEvent.create(0.85F, Animations.ReusableSources.FRACTURE_GROUND_SIMPLE, AnimationEvent.Side.CLIENT).params(new Vec3f(-0.0F, 0.25F, -1.0F), Armatures.BIPED.get().toolR, 2.5D, 1.3F))
                        .addEvents(StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(
                                (e, s, p) ->
                                        e.getOriginal().addEffect(new MobEffectInstance(EpicFightMobEffects.STUN_IMMUNITY.get(), 2, 60)), AnimationEvent.Side.SERVER
                        ))
        );

        QUICK_RUSH = builder.nextAccessor("biped/skill/quick_rush", ac ->
                new AttackAnimation(0.1f, 0.2f, 0.25f, 0.6f, 0.8f, InteractionHand.MAIN_HAND, null, biped.get().toolR, ac, biped)

                        .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_SHARP.get())
                        .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true) // remove if fault
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL, false)
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(AttackAnimationProperty.CANCELABLE_MOVE, false)
                        .addEvents(StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(
                                (e, s, p) ->
                                        e.getOriginal().addEffect(new MobEffectInstance(EpicFightMobEffects.STUN_IMMUNITY.get(), 25, 60)), AnimationEvent.Side.SERVER
                        ))
        );

        HEAD_KNOCKER = builder.nextAccessor("biped/skill/head_knocker", ac ->
                new AttackAnimation(0.1f, 0.8f, 0.9f, 1.1f, 1.8f, InteractionHand.MAIN_HAND, DawnDayCollider.NAILBAT_INNATE, biped.get().rootJoint, ac, biped)
                        .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get())
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL, true)
                        .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME,TimePairList.create(0.5f,1.0f))
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(AttackAnimationProperty.CANCELABLE_MOVE, false)
                        .addEvents(StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(
                                (e, s, p) ->
                                        e.getOriginal().addEffect(new MobEffectInstance(EpicFightMobEffects.STUN_IMMUNITY.get(), 25, 1)), AnimationEvent.Side.SERVER
                        ))
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        1.0F,
                                        Animations.ReusableSources.FRACTURE_GROUND_SIMPLE,
                                        AnimationEvent.Side.CLIENT
                                ).params(new Vec3f(-2.0F, 0.25F, -2.0F), Armatures.BIPED.get().rootJoint, 3.5D, 3.4F))
        );

        POWERFUL_KICK = builder.nextAccessor("biped/skill/powerful_kick", ac ->
                new AttackAnimation(0.1f, 1.0f, 1.0f, 1.16f, 1.1f, InteractionHand.MAIN_HAND, DawnDayCollider.BACKHAND_INNATE, biped.get().rootJoint, ac, biped)

                        .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_BIG.get())
                        .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get())
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.AIR_BURST)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL, true)
                        .addProperty(AnimationProperty.ActionAnimationProperty.NO_GRAVITY_TIME, TimePairList.create(0.3F, 0.85F))
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(AttackAnimationProperty.CANCELABLE_MOVE, false)
        );
        CHAMPIONS_MIGHT = builder.nextAccessor("biped/skill/champions_might", ac ->
                new AttackAnimation(0.1f, 1.0f, 0.7f, 1.0f, 1.6f, InteractionHand.MAIN_HAND, DawnDayCollider.BACKHAND_INNATE, biped.get().rootJoint, ac, biped)
                        .addProperty(AttackPhaseProperty.SWING_SOUND, SoundEvents.EMPTY)
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(AttackAnimationProperty.CANCELABLE_MOVE, false)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(0.72f, (e, s, p) ->
                                                e.getOriginal().level().playSound(
                                                        null,
                                                        e.getOriginal().blockPosition(),
                                                        EpicFightSounds.WHOOSH_SHARP.get(),
                                                        SoundSource.PLAYERS,
                                                        0.7F,
                                                        0.9F
                                                )

                                        , AnimationEvent.Side.SERVER))
        );

        SHARP_STABS = builder.nextAccessor("biped/skill/sharp_stabs", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.25f, 0.33f, 1.3f, 0.34f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1f)),

                        new AttackAnimation.Phase(0.37f, 0.1f, 0.37f, 0.5f, 1.3f, 0.6f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.95f)),

                        new AttackAnimation.Phase(0.8f, 0.1f, 0.75f, 0.98f, 1.3f, 20f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(50f))
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.GUARD_PUNCTURE))
                                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.FINISHER))
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_heavy_slash.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(2.127f))
                )
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false)
        );

        BOLD_CONFIDENCE = builder.nextAccessor("biped/skill/bold_confidence", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.3f, 0.4f, 1.3f, 0.4f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5f)),

                        new AttackAnimation.Phase(0.5f, 0.1f, 0.55f, 0.62f, 1.3f, 0.62f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.6f)),


                        new AttackAnimation.Phase(0.64f, 0.1f, 0.64f, 0.79f, 1.3f, 20f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(50f))
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.GUARD_PUNCTURE))
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_heavy_slash.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(2.127f))
                )
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        1.16f,

                                        (e, s, p) -> {

                                            LivingEntity entity = e.getOriginal();

                                            entity.addEffect(
                                                    new MobEffectInstance(
                                                            DawnDayEffects.ACCELERATION.get(),
                                                            750, 0, false, false, true
                                                    )
                                            );
                                        }, AnimationEvent.Side.SERVER
                                ),
                                AnimationEvent.InTimeEvent.create(
                                        1.16f,

                                        (e, s, p) -> {

                                            LivingEntity entity = e.getOriginal();

                                            entity.addEffect(
                                                    new MobEffectInstance(
                                                            MobEffects.DAMAGE_RESISTANCE,
                                                            750, 0, false, false, true
                                                    )
                                            );
                                        }, AnimationEvent.Side.SERVER
                                )
                        )
        );

        WILD_STRIKES = builder.nextAccessor("biped/skill/wild_strikes", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.2f, 0.3f, 2.9f, 0.31f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1f)),

                        new AttackAnimation.Phase(0.35f, 0.4f, 0.6f, 0.7f, 2.9f, 0.75f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.95f)),


                        new AttackAnimation.Phase(0.77f, 0.8f, 1.15f, 1.25f, 2.9f, 1.45f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.2f)),

                        new AttackAnimation.Phase(1.5f, 1.5f, 1.56f, 1.78f, 1.8f, 20f, InteractionHand.MAIN_HAND, biped.get().toolR, DawnDayCollider.WILDSTRIKES)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(15f))
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.GUARD_PUNCTURE))
                                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.FINISHER))
                                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.BYPASS_DODGE))
                                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.EXECUTION))
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_SHARP.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(3.4f))
                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.2F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false)
        );

        WILD_STRIKES_DUAL = builder.nextAccessor("biped/skill/wild_strikes_dual", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.3f, 0.4f, 2.9f, 0.41f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.1f)),

                        new AttackAnimation.Phase(0.41f, 0.4f, 0.45f, 0.6f, 2.9f, 0.65f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.95f)),


                        new AttackAnimation.Phase(0.85f, 0.85f, 0.9f, 1.1f, 2.9f, 1.15f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.BACKHAND_INNATE)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.PARTICLE,EpicFightParticles.BLADE_RUSH_SKILL)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.2f)),

                        new AttackAnimation.Phase(1.2f, 1.2f, 1.2f, 1.3f, 1.8f, 20f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.BACKHAND_INNATE)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(15f))
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.EVISCERATE)
                                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.GUARD_PUNCTURE))
                                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.FINISHER))
                                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.BYPASS_DODGE))
                                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.EXECUTION))
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_SHARP.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(2.4f))
                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false)
        );

        BRUTAL_DASH = builder.nextAccessor("biped/skill/brutal_dash", ac ->
                new AttackAnimation(0.1f, 0.1f, 0.25f, 0.35f, 0.5f, InteractionHand.MAIN_HAND, DawnDayCollider.BAT_BACK, biped.get().toolR, ac, biped)

                        .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_ROD.get())
                        .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get())
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.AIR_BURST)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(AttackAnimationProperty.CANCELABLE_MOVE, false)
                        .addEvents(StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(
                                (e, s, p) ->
                                        e.getOriginal().addEffect(new MobEffectInstance(EpicFightMobEffects.STUN_IMMUNITY.get(), 20, 60)), AnimationEvent.Side.SERVER))
        );

        FURIOUS_CUT = builder.nextAccessor("biped/skill/furious_cut", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.2f, 0.7f, 0.9f, 0.9f, 0.91f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.35f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_light_slash.get()),

                        new AttackAnimation.Phase(1.02f, 1.03f, 1.05f, 1.28f, 1.18f, 1.29f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_heavy_slash.get())
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.4f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get()),
                        new AttackAnimation.Phase(1.5f, 1.55f, 1.65f, 1.9f, 2.5f, 20f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_SHARP.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.9f))
                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.0F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false));

        GROUNDSLAM = builder.nextAccessor("biped/skill/groundslam", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.06f, 0.1f, 0.2f, 2.9f, 0.21f, InteractionHand.MAIN_HAND, biped.get().toolR, DawnDayCollider.BATTLESTAFF_FULL)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.35f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.battlestaff_swing.get()),

                        new AttackAnimation.Phase(0.22f, 0.35f, 0.4f, 0.45f, 2.9f, 0.36f, InteractionHand.MAIN_HAND, biped.get().toolR, DawnDayCollider.BATTLESTAFF_FULL)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.35f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH.get()),


                        new AttackAnimation.Phase(0.37f, 0.4f, 0.5f, 0.55f, 2.9f, 0.6f, InteractionHand.MAIN_HAND, biped.get().toolR, DawnDayCollider.BATTLESTAFF_FULL)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.35f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.battlestaff_swing.get()),

                        new AttackAnimation.Phase(0.6f, 0.62f, 0.65f, 0.7f, 2.9f, 0.8f, InteractionHand.MAIN_HAND, biped.get().toolR, DawnDayCollider.BATTLESTAFF_FULL)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.35f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH.get()),

                        new AttackAnimation.Phase(0.81f, 0.82f, 0.85f, 0.93f, 2.18f, 0.95f, InteractionHand.MAIN_HAND, biped.get().toolR, DawnDayCollider.BATTLESTAFF_FULL)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.battlestaff_swing.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG),

                        new AttackAnimation.Phase(0.95f, 1.1f, 1.22f, 1.3f, 1.8f, 20f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.GROUNDSLAM)
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.NONE)
                                .addProperty(AnimUtils.HIT_ANIMATION, QoLMiscAnimations.HIT_UPPERCUT)
                                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.GUARD_PUNCTURE))
                                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.FINISHER))
                                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.BYPASS_DODGE))
                                .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.EXECUTION))
                                .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(9.6F))
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLUNT_HIT_HARD.get())
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(2.9f))
                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.9F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        1.24F,
                                        Animations.ReusableSources.FRACTURE_GROUND_SIMPLE,
                                        AnimationEvent.Side.CLIENT
                                ).params(new Vec3f(-0.0F, 0.25F, -1.0F), Armatures.BIPED.get().rootJoint, 5.5D, 11.3F))
        );

        SPINNING_SHADOW = builder.nextAccessor("biped/skill/spinning_shadow", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.0f, 0.05f, 0.2f, 1.9f, 0.20f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.BACKHAND_INNATE)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.15f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_dual_slash.get())
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.EVISCERATE),

                        new AttackAnimation.Phase(0.20f, 0.22f, 0.20f, 0.28f, 1.98f, 0.39f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.BACKHAND_INNATE)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_dual_slash.get())
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.EVISCERATE)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.25f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG),
                        new AttackAnimation.Phase(0.3f, 0.35f, 0.4f, 0.55f, 1.9f, 5f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.BACKHAND_INNATE)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_dual_slash.get())
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.5f))
                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.0F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false));

        IMPAILING_THRUST = builder.nextAccessor("biped/skill/impailing_thrust", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.2f, 0.12f, 0.4f, 1.9f, 0.51f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.35f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_dual_slash.get())
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.EVISCERATE),

                        new AttackAnimation.Phase(0.52f, 0.52f, 0.8f, 1.18f, 1.88f, 3.89f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_SHARP.get())
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(2.5f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 2.0F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL, false)
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false));

        WHIRLWIND = builder.nextAccessor("biped/skill/whirlwind", (accessor) ->
                new AttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.2f, 0.2f, 0.3f, 5.31f, 0.32f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND1)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.HOLD)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.1f)),
                        new AttackAnimation.Phase(0.33f, 0.34f, 0.35f, 0.36f, 5.38f, 0.39f, InteractionHand.OFF_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND1)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.16f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH.get()),
                        new AttackAnimation.Phase(0.40f, 0.44f, 0.45f, 0.46f, 5.48f, 0.49f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND1)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.1f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH.get()),
                        new AttackAnimation.Phase(0.50f, 0.54f, 0.55f, 0.56f, 5.58f, 0.59f, InteractionHand.OFF_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND1)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.2f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH.get()),
                        new AttackAnimation.Phase(0.60f, 0.64f, 0.65f, 0.66f, 5.68f, 0.69f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND1)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.1f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH.get()),
                        new AttackAnimation.Phase(0.70f, 0.74f, 0.75f, 0.76f, 5.78f, 0.79f, InteractionHand.OFF_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND1)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.1f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH.get()),
                        new AttackAnimation.Phase(0.80f, 0.84f, 0.85f, 0.86f, 5.88f, 0.89f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND1)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.1f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH.get()),
                        new AttackAnimation.Phase(0.90f, 0.94f, 0.95f, 0.96f, 5.98f, 0.99f, InteractionHand.OFF_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND1)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.2f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH.get()),
                        new AttackAnimation.Phase(1.00f, 1.04f, 1.05f, 1.06f, 5.08f, 1.09f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND1)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.1f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH.get()),
                        new AttackAnimation.Phase(1.10f, 1.14f, 1.15f, 1.16f, 5.18f, 1.19f, InteractionHand.OFF_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND1)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.2f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH.get()),
                        new AttackAnimation.Phase(1.20f, 1.24f, 1.25f, 1.26f, 5.28f, 1.29f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND1)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.35f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH.get()),
                        new AttackAnimation.Phase(1.30f, 1.34f, 1.35f, 1.36f, 5.38f, 1.39f, InteractionHand.OFF_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND1)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.1f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH.get()),
                        new AttackAnimation.Phase(1.40f, 1.44f, 1.45f, 1.46f, 5.48f, 1.49f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND1)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.3f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH.get()),
                        new AttackAnimation.Phase(1.50f, 1.54f, 1.55f, 1.56f, 5.58f, 1.59f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND1)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4f))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.HOLD)
                                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER,ValueModifier.adder(10))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH.get()),


                        new AttackAnimation.Phase(1.89f, 1.95f, 2.15f, 2.2f, 5.9f, 20f, InteractionHand.MAIN_HAND, biped.get().rootJoint, DawnDayCollider.WHIRLWIND2)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(3.5f))
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER,ValueModifier.adder(33F))
                                .addProperty(AttackPhaseProperty.MAX_STRIKES_MODIFIER,ValueModifier.adder(12))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_SHARP.get())
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.8F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL, false)
                        .addProperty(StaticAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false));

        MILADY_TWOHANDED_AUTO1 = builder.nextAccessor("biped/combat/milady_twohanded_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.3F, 0.52F, 0.7F, 0.82F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.milady_light_sweep.get())
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_TWOHANDED_AUTO2 = builder.nextAccessor("biped/combat/milady_twohanded_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.3F, 0.5F, 0.62F, 0.82F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_TWOHANDED_AUTO3 = builder.nextAccessor("biped/combat/milady_twohanded_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.3F, 0.5F, 0.64F, 0.82F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_TWOHANDED_AUTO4 = builder.nextAccessor("biped/combat/milady_twohanded_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.3F, 0.47F, 0.72F, 0.82F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.2f))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_TWOHANDED_DASH = builder.nextAccessor("biped/combat/milady_twohanded_dash", (accessor) ->
                new DashAttackAnimation(0.12F, 0.01F, 0.02F, 0.3F, 0.6F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_TWOHANDED_AIRSLASH = builder.nextAccessor("biped/combat/milady_twohanded_airslash", (ac) ->
                new AirSlashAnimation(0.12F, 0.1f, 0.3f, 0.8f, null, biped.get().toolR, ac, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_DUAL_AUTO1 = builder.nextAccessor("biped/combat/milady_dual_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.3f, 0.4f, 1.29f, 0.5f, InteractionHand.OFF_HAND, biped.get().toolL, null),

                        new AttackAnimation.Phase(0.51f, 0.6f, 0.7f, 1.2f, 1.2f, 2.2f, InteractionHand.MAIN_HAND, biped.get().toolR, null))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_DUAL_AUTO2 = builder.nextAccessor("biped/combat/milady_dual_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.2f, 0.58f, 0.7f, 0.8f, 0.8f, InteractionHand.OFF_HAND, biped.get().rootJoint, DawnDayCollider.MILADY_DASH),

                        new AttackAnimation.Phase(0.481f, 0.2f, 0.4f, 0.6f, 0.8f, 1.91f, InteractionHand.MAIN_HAND, biped.get().toolR, null))
                        .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_dual_slash.get())

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_DUAL_AUTO3 = builder.nextAccessor("biped/combat/milady_dual_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.2f, 0.4f, 1.0f, 0.41f, InteractionHand.OFF_HAND, biped.get().toolL, null),

                        new AttackAnimation.Phase(0.42f, 0.5f, 0.55f, 0.8f, 1.0f, 2.2f, InteractionHand.MAIN_HAND, biped.get().toolR, null))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_DUAL_AUTO4 = builder.nextAccessor("biped/combat/milady_dual_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.55f, 0.8f, 1.3f, 0.8f, InteractionHand.OFF_HAND, biped.get().toolL, null),

                        new AttackAnimation.Phase(0.81f, 0.82f, 0.83f, 1.15f, 1.3f, 2.6f, InteractionHand.MAIN_HAND, biped.get().toolR, null))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_DUAL_AUTO5 = builder.nextAccessor("biped/combat/milady_dual_auto5", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.2F, 0.3F, 0.4F, 0.82F, DawnDayCollider.MILADY_DASH, biped.get().rootJoint, accessor, biped)
                        .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                        .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_dual_slash.get())
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier((float) 1.15))
                        .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_dual_slash.get())
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_DUAL_DASH = builder.nextAccessor("biped/combat/milady_dual_dash", (accessor) ->
                new DashAttackAnimation(0.12F, 0.3F, 0.14F, 0.27F, 0.7F, DawnDayCollider.MILADY_DASH, biped.get().rootJoint, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_DUAL_AIRSLASH = builder.nextAccessor("biped/combat/milady_dual_airslash", ac ->
                new AirSlashAnimation(0.12F, 0.2f, 0.4f, 0.6f, null, biped.get().toolR, ac, biped));

        MILADY_SPECIAL_AUTO1 = builder.nextAccessor("biped/combat/milady_special_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.2f, 0.46f, 0.45f, 0.46f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F)),

                        new AttackAnimation.Phase(0.47f, 0.48f, 0.5f, 0.85f, 0.8f, 1.9f, InteractionHand.MAIN_HAND, biped.get().toolR, null))
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_SPECIAL_AUTO2 = builder.nextAccessor("biped/combat/milady_special_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.3f, 0.6f, 0.6f, 0.6f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F)),

                        new AttackAnimation.Phase(0.61f, 0.5f, 0.5f, 0.82f, 0.8f, 1.3f, InteractionHand.MAIN_HAND, biped.get().toolR, null))
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_SPECIAL_AUTO3 = builder.nextAccessor("biped/combat/milady_special_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.12f, 0.4f, 0.4f, 0.41f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F)),

                        new AttackAnimation.Phase(0.42f, 0.43f, 0.45f, 0.8f, 0.9f, 2.21f, InteractionHand.MAIN_HAND, biped.get().toolR, null))
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_SPECIAL_AUTO4 = builder.nextAccessor("biped/combat/milady_special_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.26f, 0.5f, 0.5f, 0.51f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F)),

                        new AttackAnimation.Phase(0.52f, 0.53f, 0.7f, 1.0f, 1.0f, 1.01f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.4F)),

                        new AttackAnimation.Phase(1.02f, 1.03f, 1.04f, 1.25f, 1.4f, 2.55f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_dual_slash.get())
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                                .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder(25))
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.6F))
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get()))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_SPECIAL_AUTO5 = builder.nextAccessor("biped/combat/milady_special_auto5", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.3f, 0.5f, 0.5f, 0.51f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_light_slash.get()),

                        new AttackAnimation.Phase(0.52f, 0.53f, 0.55f, 0.9158f, 1.0f, 2.21f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_heavy_slash.get())
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.EVISCERATE)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.adder(2))
                                .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.HIT_BLUNT)
                                .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.KNOCKDOWN)
                                .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get()))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_SPECIAL_DASH = builder.nextAccessor("biped/combat/milady_special_dash", (accessor) ->
                new DashAttackAnimation(0.12F, 0.1F, 0.20F, 0.42F, 0.6F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.5F))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F));


        BACKHAND_BLADE_AUTO1 = builder.nextAccessor("biped/combat/backhand_blade_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.3F, 0.25F, 0.45F, 0.52F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.2F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BACKHAND_BLADE_AUTO2 = builder.nextAccessor("biped/combat/backhand_blade_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.3F, 0.26F, 0.5F, 0.6F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.2F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BACKHAND_BLADE_AUTO3 = builder.nextAccessor("biped/combat/backhand_blade_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.35f, 0.55f, 1.0f, 0.71f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8F)),

                        new AttackAnimation.Phase(0.72f, 0.72f, 0.72f, 0.95f, 1.0f, 6.9f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8F)))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.1F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BACKHAND_BLADE_AUTO4 = builder.nextAccessor("biped/combat/backhand_blade_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.3F, 0.12F, 0.3F, 0.46F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.2F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));



        HALBERD_AUTO1 = builder.nextAccessor("biped/combat/halberd_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.3F, 0.35F, 0.5F, 0.82F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.IMPACT_MODIFIER, ValueModifier.adder(1.3f))
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.0F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        HALBERD_AUTO2 = builder.nextAccessor("biped/combat/halberd_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.3F, 0.35F, 0.56F, 0.82F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.0F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        HALBERD_AUTO2 = builder.nextAccessor("biped/combat/halberd_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.3f, 0.38f, 0.42f, 0.9f, 0.42f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.2F)),

                        new AttackAnimation.Phase(0.42f, 0.2f, 0.42f, 0.47f, 0.9f, 0.47f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.2F)),

                        new AttackAnimation.Phase(0.47f, 0.2f, 0.49f, 0.52f, 0.9f, 5.47f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8F))
                                .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                )
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.1F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        HALBERD_AUTO3 = builder.nextAccessor("biped/combat/halberd_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.3F, 0.47F, 0.66F, 0.82F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.0F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        HALBERD_AUTO4 = builder.nextAccessor("biped/combat/halberd_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.3F, 0.6F, 0.82F, 0.92F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.STUN_TYPE,StunType.LONG)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.0F)
                        .addEvents(
                                AnimationEvent.InTimeEvent.create(
                                        0.72F,
                                        Animations.ReusableSources.FRACTURE_GROUND_SIMPLE,
                                        AnimationEvent.Side.CLIENT
                                ).params(new Vec3f(-0.0F, 0.25F, -2.0F), Armatures.BIPED.get().toolR, 1.3D, 1.4F))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));



        GET_KEBABed_MuAHAHAHA = builder.nextAccessor("biped/skill/grab/grab_execute", ac -> new GrapplingAttackAnimation(
                        0.52f, 0.85f, ac, biped)
                        .addProperty(AttackPhaseProperty.SOURCE_TAG, Set.of(EpicFightDamageTypeTags.EXECUTION, DamageTypeTags.BYPASSES_ARMOR))
                //  .addProperty(ActionAnimationProperty.COORD_UPDATE_TIME, TimePairList.create(0.0F, 0.5F))
        );

        PLS_NOOOO_DONT_KEBAB_MEEE = builder.nextAccessor("biped/skill/grab/grab_hit", ac ->
                new LongHitAnimation(0.01f, ac, biped)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL, true));

        TCH_I_MISSED = builder.nextAccessor("biped/skill/grab/grab_fail", accessor ->
                new ActionAnimation(0.0f, 0.85f, accessor, biped));

        IM_GONNA_KEBAB_YOUUUU = builder.nextAccessor("biped/skill/grab/grab_try", ac ->
                        new GrapplingTryAnimation(0.05f,
                                0.1f,
                                0.18f,
                                0.28f,
                                0.3667f,
                                InteractionHand.MAIN_HAND,
                                ColliderPreset.HEADBUTT_RAVAGER, biped.get().leftHandJoint(),
                                ac,
                                DawnDayAnimations.PLS_NOOOO_DONT_KEBAB_MEEE,
                                DawnDayAnimations.GET_KEBABed_MuAHAHAHA,
                                DawnDayAnimations.TCH_I_MISSED,
                                biped)
                // .addProperty(ActionAnimationProperty.COORD_START_KEYFRAME_INDEX, 1)
                // .addProperty(ActionAnimationProperty.DEST_LOCATION_PROVIDER, MoveCoordFunctions.SYNCHED_TARGET_ENTITY_LOCATION_VARIABLE)
        );
        QUICKSTEP_FORWARD = builder.nextAccessor("biped/skill/quickstep_forward", (accessor) ->
                new AttackAnimation(0.12F, 0.3F, 0.2F, 0.8F, 0.8F, DawnDayCollider.BACKHAND_INNATE, biped.get().rootJoint, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.2F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackPhaseProperty.SWING_SOUND,EpicFightSounds.WHOOSH_BIG.get())
                        .addProperty(AttackPhaseProperty.HIT_SOUND,EpicFightSounds.BLUNT_HIT_HARD.get())
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.HIT_BLUNT)
                        .addProperty(AttackAnimationProperty.PLAY_SPEED_MODIFIER, Animations.ReusableSources.CONSTANT_ONE)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SICKLE_ONEHAND_AUTO1 = builder.nextAccessor("biped/combat/sickle_onehand_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.32f, 0.55f, 1.0f, 0.68f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8F)),

                        new AttackAnimation.Phase(0.68f, 0.68f, 0.68f, 0.89f, 1.0f, 5.9f, InteractionHand.MAIN_HAND, biped.get().toolR, DawnDayCollider.SICKLE_LONGER)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8F)))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SICKLE_ONEHAND_AUTO2 = builder.nextAccessor("biped/combat/sickle_onehand_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.32f, 0.55f, 1.1f, 0.75f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.9F)),

                        new AttackAnimation.Phase(0.75f, 0.75f, 0.75f, 0.92f, 1.1f, 5.9f, InteractionHand.MAIN_HAND, biped.get().toolR, DawnDayCollider.SICKLE_LONGER)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.85F)))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SICKLE_ONEHAND_AUTO3 = builder.nextAccessor("biped/combat/sickle_onehand_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.36f, 0.6f, 1.1f, 0.65f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.9F)),

                        new AttackAnimation.Phase(0.65f, 0.65f, 0.65f, 0.82f, 1.1f, 5.9f, InteractionHand.MAIN_HAND, biped.get().toolR, DawnDayCollider.SICKLE_LONGER)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.85F)))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SICKLE_ONEHAND_AUTO4 = builder.nextAccessor("biped/combat/sickle_onehand_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.3F, 0.38F, 0.52F, 0.82F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.4F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SICKLE_ONEHAND_DASH = builder.nextAccessor("biped/combat/sickle_onehand_dash", (accessor) ->
                new DashAttackAnimation(0.12F, 0.3F, 0.36F, 0.57F, 0.62F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.0F))
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SICKLE_ONEHAND_AIRSLASH = builder.nextAccessor("biped/combat/sickle_onehand_airslash", (accessor) ->
                new BasicAttackAnimation(0.12F,0.6f, 0.33F, 0.6F, 1.0F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.STUN_TYPE, StunType.LONG)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SICKLE_DUAL_AUTO1 = builder.nextAccessor("biped/combat/sickle_dual_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.4f, 0.55f, 1.0f, 0.72f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8F)),

                        new AttackAnimation.Phase(0.72f, 0.6f, 0.72f, 0.85f, 1.0f, 5.9f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8F)))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SICKLE_DUAL_AUTO2 = builder.nextAccessor("biped/combat/sickle_dual_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.23f, 0.23f, 0.36f, 1.1f, 0.5f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.7F)),

                        new AttackAnimation.Phase(0.5f, 0.5f, 0.54f, 0.66f, 1.1f, 0.75f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.7F)),

                        new AttackAnimation.Phase(0.75f, 0.75f, 0.8f, 0.95f, 1.1f, 5.9f, InteractionHand.OFF_HAND, biped.get().toolL, DawnDayCollider.SICKLE_LONGER)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.7F))
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.5F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SICKLE_DUAL_AUTO3 = builder.nextAccessor("biped/combat/sickle_dual_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.28f, 0.38f, 1.0f, 0.43f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8F)),

                        new AttackAnimation.Phase(0.63f, 0.6f, 0.53f, 0.7f, 1.0f, 5.9f, InteractionHand.OFF_HAND, biped.get().toolL, DawnDayCollider.SICKLE_LONGER)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8F)))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        SICKLE_DUAL_DASH = builder.nextAccessor("biped/combat/sickle_dual_dash", (accessor) ->
                new DashAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.15f, 0.25f, 1.0f, 0.25f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.6F)),

                        new AttackAnimation.Phase(0.25f, 0.6f, 0.40f, 0.52f, 1.0f, 0.6f, InteractionHand.OFF_HAND, biped.get().toolL, DawnDayCollider.SICKLE_LONGER)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.6F)),

        new AttackAnimation.Phase(0.6f, 0.6f, 0.6f, 0.75f, 1.0f, 5.25f, InteractionHand.MAIN_HAND, biped.get().toolR, DawnDayCollider.SICKLE_LONGER)
                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.6F))

                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.6F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));


        KNIFE_ONEHAND_AUTO1 = builder.nextAccessor("biped/combat/knife_onehand_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.3F, 0.15F, 0.36F, 0.52F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.5F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        KNIFE_ONEHAND_AUTO2 = builder.nextAccessor("biped/combat/knife_onehand_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.3F, 0.19F, 0.4F, 0.52F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.5F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        KNIFE_ONEHAND_AUTO3 = builder.nextAccessor("biped/combat/knife_onehand_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.3F, 0.27F, 0.4F, 0.4F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.BLADE_RUSH_SKILL)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.5F)
                  //      .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        KNIFE_ONEHAND_AUTO4 = builder.nextAccessor("biped/combat/knife_onehand_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.1F, 0.06F, 0.2F, 0.52F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.PARTICLE, EpicFightParticles.EVISCERATE)
                     //   .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.EVISCERATE.get())
                        .addProperty(AttackPhaseProperty.ARMOR_NEGATION_MODIFIER, ValueModifier.adder( 15f))
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.13f))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.5F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        KNIFE_ONEHAND_AUTO5 = builder.nextAccessor("biped/combat/knife_onehand_auto5", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.1F, 0.35F, 0.5F, 0.7F, null, biped.get().toolR, accessor, biped)
                        //   .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.EVISCERATE.get())
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.23f))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.5F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        KNIFE_DUAL_AUTO1 = builder.nextAccessor("biped/combat/knife_dual_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.2f, 0.25f, 0.8f, 0.38f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8f)),

                        new AttackAnimation.Phase(0.381f, 0.4f, 0.45f, 0.6f, 0.65f, 2.5f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_light_slash.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier((float) 1.13))
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.8F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        KNIFE_DUAL_AUTO2 = builder.nextAccessor("biped/combat/knife_dual_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.3f, 0.55f, 0.8f, 0.60f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.7f)),

                        new AttackAnimation.Phase(0.61f, 0.6f, 0.65f, 0.8f, 0.65f, 1.5f, InteractionHand.OFF_HAND, biped.get().toolL, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier((float) 1.13)))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.8F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        KNIFE_DUAL_DASH = builder.nextAccessor("biped/combat/knife_dual_dash", (accessor) ->
                new DashAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.10f, 0.35f, 0.8f, 0.48f, InteractionHand.MAIN_HAND, biped.get().head, DawnDayCollider.KNIFE_DASH)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_dual_slash.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8f)),

                        new AttackAnimation.Phase(0.481f, 0.4f, 0.65f, 0.85f, 0.75f, 1.5f, InteractionHand.OFF_HAND, biped.get().head, DawnDayCollider.KNIFE_DASH)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_heavy_slash.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier((float) 1.23)))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.8F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        KNIFE_DUAL_AIRSLASH = builder.nextAccessor("biped/combat/knife_dual_airslash", (accessor) ->
                new AirSlashAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.10f, 0.35f, 0.5f, 0.48f, InteractionHand.MAIN_HAND, biped.get().head, DawnDayCollider.KNIFE_DASH)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_dual_slash.get()))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        BACKHAND_DASH = builder.nextAccessor("biped/combat/backhand_dash", (accessor) ->
                new DashAttackAnimation(0.12F, 0.0f, 0.25f, 0.4f, 0.6F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier((float) 0.90))
                        .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.2F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        MILADY_DASH_NEW = builder.nextAccessor("biped/combat/milady_dash_new", (accessor) ->
                new DashAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.30f, 0.55f, 0.8f, 0.58f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_dual_slash.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.3f)),

                        new AttackAnimation.Phase(0.581f, 0.5f, 0.65f, 0.9f, 0.95f, 2.5f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, DawnDaySounds.Milady_heavy_slash.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier((float) 0.73)))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.3F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        VITR_AUTO1 = builder.nextAccessor("biped/combat/vit_auto1", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.3F, 0.40F, 0.62F, 0.82F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        VITR_AUTO2 = builder.nextAccessor("biped/combat/vit_auto2", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.30f, 0.55f, 1.6f, 0.58f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_SHARP.get())
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(1.3f)),

                        new AttackAnimation.Phase(0.8f, 0.8f, 0.85f, 1.15f, 1.6f, 1.2f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                ,

                        new AttackAnimation.Phase(1.2f, 1.2f, 1.45f, 1.75f, 1.6f, 3.5f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier((float) 1.23)))

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL,true)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,true)
                        .addProperty(AttackAnimationProperty.NO_GRAVITY_TIME,TimePairList.create(0.2f,1.6f))
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, false));

        VITR_AUTO3 = builder.nextAccessor("biped/combat/vit_auto3", (accessor) ->
                new BasicAttackAnimation(0.12F, 0.3F, 0.4F, 0.7F, 0.88F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        VITR_AUTO4 = builder.nextAccessor("biped/combat/vit_auto4", (accessor) ->
                new BasicAttackAnimation(0.12F, accessor, biped,
                        new AttackAnimation.Phase(0.0f, 0.1f, 0.39f, 0.56f, 1.6f, 0.7f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier(0.8f)),

                        new AttackAnimation.Phase(0.73f, 0.8f, 0.76f, 1.0f, 1.6f, 3.5f, InteractionHand.MAIN_HAND, biped.get().toolR, null)
                                .addProperty(AttackPhaseProperty.DAMAGE_MODIFIER, ValueModifier.multiplier( 1.4f))
                                .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_SHARP.get())
                                .addProperty(AttackPhaseProperty.HIT_SOUND,EpicFightSounds.BLADE_RUSH_FINISHER.get())
                )

                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

        INCISURA_VITREA = builder.nextAccessor("biped/skill/incisura_vitrea", ac ->
                new AttackAnimation(0.1f, 0.2f, 1.1f, 1.4f, 1.6f, InteractionHand.MAIN_HAND, DawnDayCollider.WILDSTRIKES, biped.get().toolR, ac, biped)

                        .addProperty(AttackPhaseProperty.SWING_SOUND, EpicFightSounds.WHOOSH_SHARP.get())
                        .addProperty(AttackPhaseProperty.HIT_SOUND, EpicFightSounds.BLADE_RUSH_FINISHER.get())
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE, true)
                        .addProperty(AttackAnimationProperty.MOVE_VERTICAL, false)
                        .addProperty(AttackAnimationProperty.CANCELABLE_MOVE, false)
                        .addEvents(StaticAnimationProperty.ON_BEGIN_EVENTS, AnimationEvent.SimpleEvent.create(
                                (e, s, p) ->
                                        e.getOriginal().addEffect(new MobEffectInstance(EpicFightMobEffects.STUN_IMMUNITY.get(), 60, 60)), AnimationEvent.Side.SERVER
                        ))
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
        );

        VITR_DASH = builder.nextAccessor("biped/combat/vit_dash", (accessor) ->
                new DashAttackAnimation(0.12F, 0.3F, 0.4F, 0.7F, 0.88F, null, biped.get().toolR, accessor, biped)
                        .addProperty(AttackAnimationProperty.BASIS_ATTACK_SPEED, 1.4F)
                        .addProperty(AttackAnimationProperty.FIXED_MOVE_DISTANCE,false)
                        .addProperty(ActionAnimationProperty.CANCELABLE_MOVE, true));

    }
    private static Vec3 randomOffset(RandomSource random, double minRadius, double maxRadius) {
        Vec3 dir = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian());
        if (dir.lengthSqr() < 1.0E-6D) dir = new Vec3(0, 1, 0);
        dir = dir.normalize();
        double radius = minRadius + random.nextDouble() * (maxRadius - minRadius);
        return dir.scale(radius);
    }

    private static void spawnAbsorb(Level level, RandomSource random, Vec3 center,
                                    ParticleOptions type, int count, double minR, double maxR) {
        for (int i = 0; i < count; i++) {
            Vec3 off = randomOffset(random, minR, maxR);
            level.addParticle(type, center.x, center.y, center.z, off.x, off.y, off.z);
        }
    }

    private static void spawnEmit(Level level, RandomSource random, Vec3 center,
                                  ParticleOptions type, int count, double minR, double maxR) {
        for (int i = 0; i < count; i++) {
            Vec3 off = randomOffset(random, minR, maxR);
            level.addParticle(type,
                    center.x + off.x, center.y + off.y, center.z + off.z,
                    -off.x, -off.y, -off.z);
        }
    }


}

