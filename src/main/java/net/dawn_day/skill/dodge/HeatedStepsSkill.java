package net.dawn_day.skill.dodge;

import yesman.epicfight.api.event.EntityEventListener;
import yesman.epicfight.api.event.EpicFightEventHooks;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;

import net.dawn_day.gameasset.SkillSoundEffects;
import net.dawn_day.gameasset.animation.QoLMiscAnimations;
import net.dawn_day.skill.DawnDaySkillDataKeys;
import net.minecraft.client.KeyMapping;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import yesman.epicfight.api.client.input.InputManager;
import yesman.epicfight.client.ClientEngine;
import yesman.epicfight.client.events.engine.ControlEngine;
import yesman.epicfight.client.input.EpicFightKeyMappings;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.registry.entries.EpicFightSkills;
import yesman.epicfight.network.server.SPSkillFeedback;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.SkillSlots;
import yesman.epicfight.skill.dodge.DodgeSkill;
import yesman.epicfight.skill.modules.ChargeableSkill;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.registry.entries.EpicFightMobEffects;
import yesman.epicfight.api.event.types.player.SkillCastEvent;

import java.util.UUID;

public final class HeatedStepsSkill extends DodgeSkill implements ChargeableSkill {
    private static final UUID INPUT = UUID.fromString("fa0f0692-9c54-41f5-b987-24e89f8c72c7");
    private static final UUID CONSUMPTION = UUID.fromString("851ea495-89f7-4513-a0d2-1e97ace4164f");
    private static final String TICKS_KEY = "heated_ticks";
    private static final String EMERGENCY_KEY = "heated_emergency";
    public record TrailParameters(int duration, double radius, float damage, int interval, int burnTicks, float burnChance) { }
    private TrailParameters trail = new TrailParameters(60, .75, 2, 10, 140, .25F);

    public HeatedStepsSkill(DodgeSkill.Builder builder) { super(held(builder)); }
    private static DodgeSkill.Builder held(DodgeSkill.Builder builder) {
        builder.setActivateType(ActivateType.HELD);
        return builder;
    }

    @Override
    public void loadDatapackParameters(CompoundTag parameters) {
        super.loadDatapackParameters(parameters);
        double radius = parameters.contains("trail_radius") ? parameters.getDouble("trail_radius") : .75;
        float damage = parameters.contains("trail_damage") ? parameters.getFloat("trail_damage") : 2;
        float chance = parameters.contains("burn_chance") ? parameters.getFloat("burn_chance") : .25F;
        trail = new TrailParameters(60, Double.isFinite(radius) && radius > 0 ? radius : .75,
                Float.isFinite(damage) && damage >= 0 ? damage : 2, 10, HeatedStepsRules.BURN_TICKS,
                Float.isFinite(chance) ? Math.max(0, Math.min(1, chance)) : .25F);
    }

    @Override
    public void onInitiate(SkillContainer container, EntityEventListener eventListener) {
        super.onInitiate(container, eventListener);
        eventListener.registerEvent(EpicFightEventHooks.Player.CONSUME_SKILL, event -> {
            var patch = container.getExecutor();
            var arguments = event.getArguments();
            if (event.getSkill() != this || event.getResourceType() != Resource.STAMINA) return;
            if (!patch.isHoldingSkill(this) && arguments != null && !isEmergencyRequest(arguments)) {
                event.setAmount(0);
                return;
            }
            if (arguments == null || !arguments.contains(TICKS_KEY) || !patch.isHoldingSkill(this)) return;
            int requested = arguments.getInt(TICKS_KEY);
            int ticks = HeatedStepsRules.validatedTicks(requested, patch.getSkillChargingTicks());
            if (HeatedStepsRules.tier(ticks) == 4) event.setAmount(event.getAmount() * .5F);
        }, this);
        eventListener.registerEvent(EpicFightClientEventHooks.Control.MAPPED_MOVEMENT_INPUT_UPDATE, event -> {
            var patch = container.getExecutor();
            if (patch.isHoldingSkill(this) && patch.getSkillChargingTicks() >= HeatedStepsRules.TAP_TICKS)
                InputManager.setInputState(event.getInputState().withLeftImpulse(0).withForwardImpulse(0)
                        .withUp(false).withDown(false).withLeft(false).withRight(false).withJumping(false));
        }, this);
    }

    @Override
    public boolean resourcePredicate(PlayerPatch<?> patch, SkillCastEvent event) {
        var arguments = event.getArguments();
        if (isEmergencyRequest(arguments)) {
            return canEmergencyDodge(patch) && validDirection(arguments) && super.resourcePredicate(patch, event);
        }
        if (!patch.isHoldingSkill(this) && canEmergencyDodge(patch)) return false;
        return patch.hasStamina(getDefaultConsumptionAmount(patch));
    }

    private boolean canEmergencyDodge(PlayerPatch<?> patch) {
        return !patch.getOriginal().isCreative() && validPlayer(patch) && patch.isEpicFightMode()
                && (patch.getEntityState().hurt() || getConsumption() > patch.getStamina())
                && patch.getSkillContainerFor(EpicFightSkills.EMERGENCY_ESCAPE.get())
                .filter(escape -> !escape.isDisabled() && escape.getStack() > 0).isPresent();
    }

    private boolean validDirection(CompoundTag arguments) {
        int animation = arguments.getInt("direction");
        return animation >= 0 && animation < animations.length && Float.isFinite(arguments.getFloat("yRot"));
    }

    public static boolean isEmergencyRequest(CompoundTag arguments) {
        return arguments != null && arguments.getBoolean(EMERGENCY_KEY) && arguments.contains("direction");
    }

    @OnlyIn(Dist.CLIENT)
    public boolean sendEmergencyDodge(SkillContainer container, ControlEngine engine) {
        if (!canEmergencyDodge(container.getExecutor())) return false;
        container.getDataManager().setData(DawnDaySkillDataKeys.HEATED_STEPS_RESULT_UNTIL, 0);
        CompoundTag arguments = new CompoundTag();
        super.gatherArguments(container, engine, arguments);
        arguments.putBoolean(EMERGENCY_KEY, true);
        engine.addPacketToSend(super.getExecutionPacket(container, arguments));
        return true;
    }

    @Override @OnlyIn(Dist.CLIENT)
    public KeyMapping getKeyMapping() { return EpicFightKeyMappings.DODGE; }

    @Override @OnlyIn(Dist.CLIENT)
    public void gatherHoldArguments(SkillContainer container, ControlEngine engine, CompoundTag arguments) {
        engine.setHoldingKey(container.getSlot(), getKeyMapping());
        container.getExecutor().startSkillHolding(this);
    }

    @Override
    public void startHolding(SkillContainer container) {
        container.getDataManager().setData(DawnDaySkillDataKeys.HEATED_STEPS_RESULT, -1);
        container.getDataManager().setData(DawnDaySkillDataKeys.HEATED_STEPS_RESULT_UNTIL, 0);
    }

    @Override
    public void holdTick(SkillContainer container) {
        ChargeableSkill.super.holdTick(container);
        var patch = container.getExecutor();
        if (patch.isLogicalClient()) {
            if (patch.getSkillChargingTicks() == HeatedStepsRules.TAP_TICKS)
                SkillSoundEffects.heatedMeter(patch.getOriginal());
            return;
        }
        int ticks = patch.getSkillChargingTicks();
        if (!validPlayer(patch) || !patch.isEpicFightMode()
                || ticks <= HeatedStepsRules.TAP_TICKS && !patch.getEntityState().canUseSkill()
                || ticks > HeatedStepsRules.TAP_TICKS && !charging(patch)) {
            cancelOnServer(container, (CompoundTag) null);
            return;
        }
        if (ticks == HeatedStepsRules.TAP_TICKS)
            patch.playAnimationSynchronized(QoLMiscAnimations.HEATED_STEP_CHARGING, 0);
        if (ticks >= HeatedStepsRules.TAP_TICKS) {
            if (!patch.getOriginal().isCreative()
                    && (!patch.consumeForSkill(this, Resource.STAMINA, patch.getModifiedStaminaConsume(.05F))
                    || patch.getStamina() <= 0)) {
                cancelOnServer(container, (CompoundTag) null);
                return;
            }
            patch.resetActionTick();
            var immunity = patch.getOriginal().getEffect(EpicFightMobEffects.STUN_IMMUNITY);
            if (immunity == null || !immunity.isInfiniteDuration() && immunity.getDuration() <= 1)
                patch.getOriginal().addEffect(new MobEffectInstance(EpicFightMobEffects.STUN_IMMUNITY, 2, 0, false, false, false));
            Vec3 velocity = patch.getOriginal().getDeltaMovement();
            patch.getOriginal().setDeltaMovement(0, velocity.y, 0);
        }
    }

    @Override @OnlyIn(Dist.CLIENT)
    public CustomPacketPayload getExecutionPacket(SkillContainer container, CompoundTag arguments) {
        int ticks = Math.max(0, container.getExecutor().getSkillChargingTicks());
        freeze(container, ticks);
        CompoundTag tag = arguments == null ? new CompoundTag() : arguments;
        tag.putInt(TICKS_KEY, ticks);
        return super.getExecutionPacket(container, tag);
    }

    @Override
    public void executeOnServer(SkillContainer container, CompoundTag buffer) {
        var patch = container.getServerExecutor();
        if (isEmergencyRequest(buffer) && !patch.isHoldingSkill(this)) {
            if (!patch.getOriginal().isCreative() && validDirection(buffer)) performDodge(container, buffer, 0);
            return;
        }
        if (buffer == null || !buffer.contains(TICKS_KEY) || !patch.isHoldingSkill(this)) return;
        int animation = buffer.getInt("direction");
        float yaw = buffer.getFloat("yRot");
        int requested = buffer.getInt(TICKS_KEY);
        int elapsed = patch.getSkillChargingTicks();
        if (animation < 0 || animation >= animations.length || !Float.isFinite(yaw) || requested < 0
                || !validPlayer(patch) || !patch.isEpicFightMode()
                || elapsed < HeatedStepsRules.TAP_TICKS && !patch.getEntityState().canUseSkill()
                || elapsed > HeatedStepsRules.TAP_TICKS && !charging(patch)) {
            cancelOnServer(container, (CompoundTag) null);
            return;
        }
        int ticks = HeatedStepsRules.validatedTicks(requested, elapsed);
        if (!patch.getOriginal().isCreative() && !patch.consumeForSkill(this, Resource.STAMINA, buffer)) {
            cancelOnServer(container, (CompoundTag) null);
            return;
        }
        container.getDataManager().setData(DawnDaySkillDataKeys.HEATED_STEPS_RESULT, ticks);
        performDodge(container, buffer, HeatedStepsRules.tier(ticks));
    }

    private void performDodge(SkillContainer container, CompoundTag buffer, int tier) {
        container.getDataManager().setDataSync(DawnDaySkillDataKeys.HEATED_STEPS_TIER, tier);
        super.executeOnServer(container, buffer);
        TrailParameters active = tier >= 3
                ? new TrailParameters(90, trail.radius() * 1.5, trail.damage(), trail.interval(), trail.burnTicks(), trail.burnChance()) : trail;
        HeatedStepsTrail.begin(container, active, tier);
        SkillSoundEffects.heatedStep(container.getServerExecutor().getOriginal(), tier);
    }

    @Override
    public void onStopHolding(SkillContainer container, SPSkillFeedback feedback) {
        feedback.arguments().putInt(TICKS_KEY, container.getDataManager().getDataValue(DawnDaySkillDataKeys.HEATED_STEPS_RESULT));
    }

    @Override @OnlyIn(Dist.CLIENT)
    public void executeOnClient(SkillContainer container, CompoundTag buffer) {
        if (buffer == null || !buffer.contains(TICKS_KEY)) return;
        freeze(container, buffer.getInt(TICKS_KEY));
    }

    private static void freeze(SkillContainer container, int ticks) {
        container.getDataManager().setData(DawnDaySkillDataKeys.HEATED_STEPS_RESULT, ticks);
        container.getDataManager().setData(DawnDaySkillDataKeys.HEATED_STEPS_RESULT_UNTIL,
                container.getExecutor().getOriginal().tickCount + HeatedStepsRules.RESULT_TICKS);
    }

    @Override
    public void cancelOnServer(SkillContainer container, CompoundTag buffer) {
        var patch = container.getExecutor();
        if (!patch.isHoldingSkill(this)) return;
        boolean idle = charging(patch);
        patch.resetHolding();
        super.cancelOnServer(container, buffer);
        if (idle) patch.playAnimationSynchronized(Animations.BIPED_IDLE, 0);
    }

    @Override @OnlyIn(Dist.CLIENT)
    public void cancelOnClient(SkillContainer container, CompoundTag buffer) {
        super.cancelOnClient(container, buffer);
        if (container.getExecutor().isHoldingSkill(this)) {
            container.getExecutor().resetHolding();
            yesman.epicfight.client.events.engine.ControlEngine.getInstance().releaseAllServedKeys();
        }
        container.getDataManager().setData(DawnDaySkillDataKeys.HEATED_STEPS_RESULT_UNTIL, 0);
    }

    @Override
    public void updateContainer(SkillContainer container) {
        super.updateContainer(container);
        if (!container.getExecutor().isLogicalClient()) {
            HeatedStepsTrail.follow(container);
            if (!rolling(container.getExecutor()) && container.getDataManager().getDataValue(DawnDaySkillDataKeys.HEATED_STEPS_TIER) != 0)
                container.getDataManager().setDataSync(DawnDaySkillDataKeys.HEATED_STEPS_TIER, 0);
        }
    }

    @Override
    public void onRemoved(SkillContainer container) {
        clear(container);
        super.onRemoved(container);
    }

    @Override
    public void onReset(SkillContainer container) {
        clear(container);
        super.onReset(container);
    }

    private void clear(SkillContainer container) {
        var patch = container.getExecutor();
        if (patch.isHoldingSkill(this)) {
            boolean idle = charging(patch);
            patch.resetHolding();
            if (idle && !patch.isLogicalClient() && patch.getOriginal().isAlive())
                patch.playAnimationSynchronized(Animations.BIPED_IDLE, 0);
        }
        if (container.getExecutor().getOriginal() instanceof ServerPlayer player) HeatedStepsTrail.clear(player);
    }

    private static boolean validPlayer(PlayerPatch<?> patch) {
        var player = patch.getOriginal();
        return player.isAlive() && !player.isRemoved() && !player.isSpectator() && player.onGround()
                && !player.isInWaterOrBubble() && !player.onClimbable() && player.getVehicle() == null;
    }

    private static boolean charging(LivingEntityPatch<?> patch) {
        return patch.getAnimator().getPlayerFor(null).getAnimation().get().getRealAnimation()
                == QoLMiscAnimations.HEATED_STEP_CHARGING;
    }

    public static boolean rolling(LivingEntityPatch<?> patch) {
        var animation = patch.getAnimator().getPlayerFor(null).getAnimation().get().getRealAnimation();
        return animation == QoLMiscAnimations.HEATED_STEP_FORWARD || animation == QoLMiscAnimations.HEATED_STEP_BACKWARD;
    }

    public static float distanceScale(LivingEntityPatch<?> patch) {
        if (!(patch instanceof PlayerPatch<?> player)) return 1;
        var container = player.getSkill(SkillSlots.DODGE);
        if (container == null || !(container.getSkill() instanceof HeatedStepsSkill)) return 1;
        return HeatedStepsRules.distance(container.getDataManager().getDataValue(DawnDaySkillDataKeys.HEATED_STEPS_TIER));
    }
    @Override
    public Skill getPriorSkill() {
        return EpicFightSkills.STEP.get();
    }

    @Override public int getMinChargingTicks() { return -1; }
    @Override public int getMaxChargingTicks() { return Integer.MAX_VALUE; }
    @Override public int getAllowedMaxChargingTicks() { return Integer.MAX_VALUE - 1; }
}
