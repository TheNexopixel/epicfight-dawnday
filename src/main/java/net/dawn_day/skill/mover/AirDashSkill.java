package net.dawn_day.skill.mover;

import net.neoforged.neoforge.network.PacketDistributor;

import yesman.epicfight.api.event.EntityEventListener;
import yesman.epicfight.api.event.EpicFightEventHooks;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;

import net.dawn_day.effect.DawnDayEffects;
import net.dawn_day.gameasset.animation.QoLMiscAnimations;
import net.dawn_day.network.AirDashPacket;
import net.dawn_day.network.DDNetworkHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import yesman.epicfight.api.client.input.InputManager;
import yesman.epicfight.api.client.input.action.MinecraftInputAction;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

// THIS CODE WAS MADE MOSTLY BY AI
// gez. Nexo

public class AirDashSkill extends Skill {
    private static final UUID EVENT_UUID =
            UUID.fromString("c78e7b20-2f5b-4d5d-a6a3-83bfc11e9041");

    private static final String DASH_USED =
            "epicfight_dd_air_dash_used";

    private double dashPower = 0.65D;
    private float staminaCost = 4.0F;

    private static class DashState {
        private boolean jumpPressedLastTick = false;
    }


    private final Map<SkillContainer, DashState> states =
            new WeakHashMap<>();

    private DashState getState(SkillContainer container) {
        return states.computeIfAbsent(
                container,
                key -> new DashState()
        );
    }

    public AirDashSkill(SkillBuilder<?> builder) {
        super(builder);
    }

    @Override
    public void loadDatapackParameters(CompoundTag parameters) {
        super.loadDatapackParameters(parameters);

        if (parameters.contains("dash_power")) {
            this.dashPower = parameters.getDouble("dash_power");
        }

        if (parameters.contains("consumption")) {
            this.staminaCost = parameters.getFloat("consumption");
        }
    }

    @Override
    public void onInitiate(SkillContainer container, EntityEventListener eventListener) {
        super.onInitiate(container, eventListener);

        getState(container);



        eventListener.registerEvent(EpicFightClientEventHooks.Control.MAPPED_MOVEMENT_INPUT_UPDATE, event -> {
                    var playerPatch = container.getExecutor();
                    var player = playerPatch.getOriginal();

                    if (!player.level().isClientSide) {
                        return;
                    }

                    if(player.isCreative()) {
                        return;
                    }

                    DashState state = getState(container);

                    boolean jumpPressed = isJumpPressed();
                    boolean justPressed =
                            jumpPressed && !state.jumpPressedLastTick;

                    state.jumpPressedLastTick = jumpPressed;

                    if (!justPressed) {
                        return;
                    }

                    if (player.onGround()
                            || player.getVehicle() != null
                            || player.getAbilities().flying
                            || playerPatch.getEntityState().inaction()
                            || playerPatch.isHoldingAny()) {
                        return;
                    }

                    PacketDistributor.sendToServer(
                            new AirDashPacket()
                    );
                }
        , this);

        eventListener.registerEvent(EpicFightEventHooks.Entity.ON_FALL, event -> {
                    DashState state = getState(container);
                    state.jumpPressedLastTick = false;
                }
        , this);
    }

    @Override
    public void onRemoved(SkillContainer container) {
        super.onRemoved(container);

        states.remove(container);



    }

    @Override
    public boolean canExecute(SkillContainer container) {
        return false;
    }

    @OnlyIn(Dist.CLIENT)
    private static boolean isJumpPressed() {
        return InputManager.isActionActive(
                MinecraftInputAction.JUMP
        );
    }

    public void performServerDash(
            ServerPlayerPatch playerPatch,
            SkillContainer container
    ) {
        ServerPlayer player =
                (ServerPlayer) playerPatch.getOriginal();

        if (player.level().isClientSide) {
            return;
        }

        if (player.onGround()
                || player.getVehicle() != null
                || player.getAbilities().flying
                || player.isUnderWater()
                || player.isSpectator()
                || playerPatch.getEntityState().inaction()
                || playerPatch.isHoldingAny()) {
            return;
        }

        if (player.getPersistentData().getBoolean(DASH_USED)) {
            return;
        }

        if (!playerPatch.hasStamina(staminaCost)) {
            return;
        }

        Vec3 look = player.getLookAngle();
        Vec3 horizontal = new Vec3(look.x, 0.0D, look.z);

        if (horizontal.lengthSqr() < 1.0E-6D) {
            return;
        }

        horizontal = horizontal.normalize().scale(dashPower);

        playerPatch.setStamina(
                playerPatch.getStamina() - staminaCost
        );

        if (player.hasEffect(DawnDayEffects.ENDURANCE)){
            playerPatch.setStaminaRegenAwaitTicks(15);
        } else{
            playerPatch.setStaminaRegenAwaitTicks(40);
        }
        player.addEffect(
                new MobEffectInstance(
                        MobEffects.MOVEMENT_SPEED,
                        10,
                        2,
                        false,
                        false,
                        false
                )
        );

        Vec3 velocity = player.getDeltaMovement();

        player.setDeltaMovement(
                velocity.x + horizontal.x,
                velocity.y,
                velocity.z + horizontal.z
        );

        player.hurtMarked = true;

        playerPatch.playAnimationSynchronized(
                QoLMiscAnimations.AIR_DASH,
                0.1F
        );
        player.getPersistentData().putBoolean(DASH_USED, true);
    }
}