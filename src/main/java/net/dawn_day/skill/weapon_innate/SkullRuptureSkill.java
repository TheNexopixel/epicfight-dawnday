package net.dawn_day.skill.weapon_innate;

import yesman.epicfight.api.event.EntityEventListener;
import yesman.epicfight.api.event.EpicFightEventHooks;

import net.dawn_day.client.sound.DawnDaySounds;
import net.dawn_day.gameasset.animation.QoLMiscAnimations;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import yesman.epicfight.api.animation.AnimationPlayer;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.weaponinnate.SimpleWeaponInnateSkill;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;

import java.util.UUID;


public class SkullRuptureSkill extends SimpleWeaponInnateSkill {

    private static final UUID EVENT_UUID = UUID.fromString("14f18523-752f-46ca-9f40-40aba3ad25f0");
    private static final UUID PP_UUID = UUID.fromString("24a1145e-53da-42fa-bdc8-16da30e34217");

    public SkullRuptureSkill(Builder builder) {
        super(builder);
    }


    @Override
    public void onInitiate(SkillContainer container, EntityEventListener eventListener) {
        super.onInitiate(container, eventListener);

        eventListener.registerEvent(EpicFightEventHooks.Entity.DELIVER_DAMAGE_INCOME, (event) -> {

            if (event.getTarget() instanceof ServerPlayer targetPlayer) {

                ServerPlayerPatch targetPatch = EpicFightCapabilities.getServerPlayerPatch(targetPlayer);

                ServerPlayerPatch serverPlayerPatch = container.getServerExecutor();

                AnimationPlayer animationPlayer = serverPlayerPatch.getServerAnimator().animationPlayer;
                boolean isInExecution = animationPlayer.getRealAnimation().equals(this.attackAnimation);

                if (isInExecution) {
                    if (targetPatch != null) {
                        try {
                            targetPatch.getEventListener().registerContextAwareEvent(EpicFightEventHooks.Entity.TAKE_DAMAGE_INCOME, (evt, context) -> {
                                if (evt.isParried()) {
                                    serverPlayerPatch.playAnimationSynchronized(QoLMiscAnimations.BATTLE$TAFF_PARRIED,0.1f);

                                    serverPlayerPatch.getOriginal().level().playSound(
                                            null,
                                            serverPlayerPatch.getOriginal().getOnPos(),
                                            DawnDaySounds.guard_break.get()
                                            , SoundSource.PLAYERS,
                                            100f,
                                            1f
                                            );

                                }

                                MinecraftServer server = targetPatch.getOriginal().server;
                                int curr_tick_cnt = server.getTickCount();
                                server.tell(new TickTask(curr_tick_cnt + 20, () ->
                                        targetPatch.getEventListener().removeListenersBelongTo(this)));

                            }, this);

                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    }
                }


            }


        }, this);

    }

    @Override
    public void onRemoved(SkillContainer container) {
        super.onRemoved(container);

    }
}
