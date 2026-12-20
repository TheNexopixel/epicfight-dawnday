package net.dawn_day.skill.guard;

import net.dawn_day.gameasset.animation.DawnDayAnimations;
import net.dawn_day.world.capabilities.item.DawnDayWeaponCategories;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import yesman.epicfight.api.animation.AnimationManager.AnimationAccessor;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.utils.LevelUtil;
import yesman.epicfight.registry.entries.EpicFightSkills;
import yesman.epicfight.registry.entries.EpicFightParticles;
import yesman.epicfight.particle.HitParticleType;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillCategories;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.registry.entries.EpicFightSkillDataKeys;
import yesman.epicfight.skill.SkillSlots;
import yesman.epicfight.skill.guard.GuardSkill;
import yesman.epicfight.skill.passive.ForbiddenStrengthSkill;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.capabilities.item.CapabilityItem.WeaponCategories;
import yesman.epicfight.world.capabilities.item.WeaponCapability;
import yesman.epicfight.api.event.types.entity.TakeDamageEvent;

import java.util.List;

public class HonorGuardSkill extends GuardSkill {
    private static final float MIN_RESOURCE = 0.001F;

    private float buildupPerDamage = 1.6F;
    private float shockwaveRadius = 4.0F;
    private float shockwaveStrengthPerPenalty = 1.0F;
    private float shockwaveMaxStrength = 4.0F;
    private float minStamina = 1.0F;

    public static GuardSkill.Builder createHonorGuardBuilder(java.util.function.Function<GuardSkill.Builder, ? extends GuardSkill> constructor) {
        return new GuardSkill.Builder(constructor)
                .addGuardMotion(WeaponCategories.FIST, (item, player) ->
                        isFistAllowed(item, player) ? null : DawnDayAnimations.IRON_FIST_GUARD_HIT)

                .addGuardMotion(DawnDayWeaponCategories.IRON_FIST, (item, player) -> DawnDayAnimations.IRON_FIST_GUARD_HIT)
                .addGuardBreakMotion(DawnDayWeaponCategories.IRON_FIST, (item, player) -> DawnDayAnimations.IRON_FIST_GUARD_BREAK)
                .addGuardMotion(DawnDayWeaponCategories.CLAWS, (item, player) -> DawnDayAnimations.HOOKCLAWS_GUARD_HIT)

                .addGuardBreakMotion(DawnDayWeaponCategories.CLAWS, (item, player) -> DawnDayAnimations.HOOKCLAWS_NEUTRALIZE)

                .addGuardMotion(DawnDayWeaponCategories.GLORIA, (item, player) -> DawnDayAnimations.GLORIA_GUARD_HIT)
                .addGuardBreakMotion(DawnDayWeaponCategories.GLORIA, (item, player) -> DawnDayAnimations.IRON_FIST_GUARD_BREAK)





                .setCategory(SkillCategories.GUARD)
                .setActivateType(ActivateType.HELD)
                .setResource(Resource.STAMINA);
    }

    private static boolean isFistAllowed(CapabilityItem item, PlayerPatch<?> player) {
        return !player.getOriginal().getMainHandItem().isEmpty() && !(item instanceof WeaponCapability);
    }

    public HonorGuardSkill(GuardSkill.Builder builder) {
        super(builder);
    }

    @Override
    public void loadDatapackParameters(CompoundTag parameters) {
        super.loadDatapackParameters(parameters);
        this.shockwaveRadius = parameters.contains("shockwave_radius") ? parameters.getFloat("shockwave_radius") : 4.0F;
        this.shockwaveStrengthPerPenalty = parameters.contains("shockwave_strength_per_penalty") ? parameters.getFloat("shockwave_strength_per_penalty") : 0.6F;
        this.shockwaveMaxStrength = parameters.contains("shockwave_max_strength") ? parameters.getFloat("shockwave_max_strength") : 3.0F;
        this.buildupPerDamage = parameters.contains("buildup_per_damage") ? parameters.getFloat("buildup_per_damage") : 1.0F;
        this.minStamina = parameters.contains("min_stamina") ? parameters.getFloat("min_stamina") : 1.0F;
    }

    private static boolean hasForbiddenStrength(PlayerPatch<?> patch) {
        boolean[] found = {false};
        patch.getPlayerSkills().listSkillContainers().forEach(skillContainer -> {
            if (skillContainer.getSkill() instanceof ForbiddenStrengthSkill) {
                found[0] = true;
            }
        });
        return found[0];
    }

    private boolean hasEnoughStamina(PlayerPatch<?> patch) {
        if (patch.getOriginal().isCreative() || hasForbiddenStrength(patch)) return true;
        return patch.getStamina() >= Math.max(this.minStamina, 0.01F);
    }

    @Override
    public boolean isExecutableState(PlayerPatch<?> executor) {
        return super.isExecutableState(executor) && this.hasEnoughStamina(executor);
    }

    @Override
    public boolean canExecute(SkillContainer container) {
        PlayerPatch<?> patch = container.getExecutor();
        return super.canExecute(container)
                && this.hasEnoughStamina(patch)
                && !prefersInteraction(patch.getOriginal());
    }


    private static boolean prefersInteraction(Player player) {
        if (player.isSecondaryUseActive()) return false;

        HitResult hit = player.pick(player.blockInteractionRange(), 1.0F, false);
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) return false;

        Level level = player.level();
        BlockPos pos = blockHit.getBlockPos();
        BlockState state = level.getBlockState(pos);

        return state.getMenuProvider(level, pos) != null
                || level.getBlockEntity(pos) != null
                || state.is(BlockTags.DOORS)
                || state.is(BlockTags.TRAPDOORS)
                || state.is(BlockTags.FENCE_GATES)
                || state.is(BlockTags.BUTTONS)
                || state.is(BlockTags.BEDS)
                || state.is(Blocks.LEVER);
    }

    @Override
    public void updateContainer(SkillContainer container) {
        super.updateContainer(container);

        PlayerPatch<?> patch = container.getExecutor();
        boolean empty = patch.getOriginal().getMainHandItem().isEmpty();

        if (patch.isLogicalClient()) {
            if (container.isActivated() && empty) {
                patch.getAnimator().addLivingAnimation(LivingMotions.BLOCK, DawnDayAnimations.IRON_FIST_GUARD);
            }
            if (container.isActivated() && !this.hasEnoughStamina(patch)) {
                container.deactivate();
                patch.resetHolding();
            }
            return;
        }

        if (container.isActivated() && !this.hasEnoughStamina(patch)) {
            this.cancelOnServer(container, (CompoundTag) null);
        }
    }

    @Override
    public void guard(SkillContainer container, CapabilityItem itemCapability, ServerPlayerPatch playerpatch, TakeDamageEvent.Income event,
                      float knockback, float impact, boolean advanced) {
        DamageSource damageSource = event.getDamageSource();
        Entity offender = getOffender(damageSource);
        if (offender == null || !this.isBlockableSource(damageSource, advanced)) return;
        float penalty = container.getDataManager().getDataValue(EpicFightSkillDataKeys.PENALTY) + this.getPenalizer(itemCapability);
        float consumeAmount = penalty * impact;

        ServerPlayer owner = playerpatch.getOriginal();
        boolean creative = owner.isCreative();
        boolean forbidden = hasForbiddenStrength(playerpatch);
        float staminaBefore = playerpatch.getStamina();


        boolean afforded = playerpatch.consumeForSkill(this, Skill.Resource.STAMINA, consumeAmount, !forbidden && !creative, null);

        float threshold = Math.max(this.minStamina, 0.01F);
        boolean broken = !creative && playerpatch.getStamina() < threshold
                && (!forbidden || staminaBefore >= threshold);

        if (!afforded && !broken) return;

        if (broken) {
            this.shockwave(owner, penalty);
        }


        playerpatch.playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, -0.05F, 0.1F);
        ServerPlayer serverPlayer = playerpatch.getOriginal();
        EpicFightParticles.AIR_BURST.get().spawnParticleWithArgument(serverPlayer.serverLevel(),
                HitParticleType.FRONT_OF_EYES, HitParticleType.ZERO, serverPlayer, offender);

        playerpatch.knockBackEntity(offender.position(), knockback);
        container.getDataManager().setDataSync(EpicFightSkillDataKeys.PENALTY, penalty);
        container.getDataManager().setDataSync(EpicFightSkillDataKeys.PENALTY_RESTORE_COUNTER, serverPlayer.tickCount);

        AnimationAccessor<? extends StaticAnimation> animation =
                this.getGuardMotion(container, playerpatch, itemCapability, BlockType.GUARD);
        if (animation != null) {
            playerpatch.playAnimationSynchronized(animation, 0.0F);
        }

        this.addBuildup(playerpatch, event.getDamage());
        this.dealEvent(playerpatch, event, advanced);

        if (broken && !forbidden) {
            this.cancelOnServer(container, (CompoundTag) null);
        }
    }

    @Override
    public Skill getPriorSkill() {
        return EpicFightSkills.GUARD.get();
    }


    private void addBuildup(PlayerPatch<?> playerpatch, float damage) {
        SkillContainer innate = playerpatch.getSkill(SkillSlots.WEAPON_INNATE);
        if (innate == null || innate.getSkill() == null || innate.isFull()) return;

        int maxStack = innate.getSkill().getMaxStack();
        float max = innate.getMaxResource();
        int stack = innate.getStack();

        if (max <= 0.0F) {
            Skill.setSkillStackSynchronize(innate, Math.min(maxStack, stack + 1));
            return;
        }

        float value = innate.getResource() + damage * this.buildupPerDamage;

        if (value < max) {
            Skill.setSkillConsumptionSynchronize(innate, Math.max(MIN_RESOURCE, value));
            return;
        }

        stack = Math.min(maxStack, stack + 1);
        Skill.setSkillStackSynchronize(innate, stack);
        Skill.setSkillConsumptionSynchronize(innate,
                stack >= maxStack ? max : Math.max(MIN_RESOURCE, Math.min(value - max, max - MIN_RESOURCE)));
    }
    private void shockwave(ServerPlayer player, float penalty) {
        if (!(player.level() instanceof ServerLevel level)) return;

        float strength = Math.min(this.shockwaveMaxStrength, this.shockwaveStrengthPerPenalty * penalty);
        double radius = this.shockwaveRadius;
        Vec3 origin = player.position();

        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(radius),
                entity -> entity != player && entity.isAlive() && entity.distanceToSqr(player) <= radius * radius);

        for (LivingEntity target : targets) {
            LivingEntityPatch<?> targetPatch = EpicFightCapabilities.getEntityPatch(target, LivingEntityPatch.class);
            if (targetPatch != null) {
                targetPatch.knockBackEntity(origin, strength);
            } else {
                target.knockback(strength, player.getX() - target.getX(), player.getZ() - target.getZ());
            }
            target.hurtMarked = true;
        }

        LevelUtil.circleSlamFracture(player, level, origin.subtract(0.0D, 1.0D, 0.0D), radius, true, false, false);

        int points = 48;
        double speed = radius / 8.5D;
        for (int i = 0; i < points; i++) {
            double angle = Math.PI * 2.0D * i / points;
            double x = Math.cos(angle);
            double z = Math.sin(angle);
            level.sendParticles(ParticleTypes.POOF, player.getX() + x * 0.6D, player.getY() + 0.15D,
                    player.getZ() + z * 0.6D, 0, x, 0.02D, z, speed);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.0F, 1.1F);
    }
}