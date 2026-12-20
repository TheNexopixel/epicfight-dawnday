package net.dawn_day.events;

import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.config.DawnDayConfigs;
import net.dawn_day.effect.DawnDayEffects;
import net.dawn_day.gameasset.animation.QoLMiscAnimations;
import net.dawn_day.skill.DawnDaySkills;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.api.event.EpicFightEventHooks;
import yesman.epicfight.api.event.types.entity.StunnedEvent;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.HumanoidMobPatch;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;
import yesman.epicfight.world.damagesource.StunType;

import java.util.Objects;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID,bus = EventBusSubscriber.Bus.GAME)
public class ForgeBusEvent {

    public static void register() {
        EpicFightEventHooks.Entity.ON_STUNNED.registerEvent(ForgeBusEvent::overrideKnockDownStun);
    }


        public static void overrideKnockDownStun(StunnedEvent event){

       if(event.getEntityPatch() instanceof ServerPlayerPatch serverPlayerPatch){
            if(event.getStunType().equals(StunType.KNOCKDOWN)){
                serverPlayerPatch.playAnimationSynchronized(QoLMiscAnimations.DAWNDAY_KNOCKDOWN, 0.0f);
            }
        }

    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void rememberDeathSource(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide) return;
        QoLMiscAnimations.rememberDeathSource(event.getEntity(), event.getSource());
    }


    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void giveDeathAnimationToMob(LivingDeathEvent event){
        LivingEntity entity = event.getEntity();
        //This works somehow, but why do I feel so uneasy
        if(!DawnDayConfigs.Common.ENABLE_CUSTOM_MOB_DEATH_ANIM.get() || !(entity instanceof Mob)){
            return;
        }

        if (EpicFightCapabilities.getEntityPatch(entity, LivingEntityPatch.class) instanceof HumanoidMobPatch<?> mobPatch) {
            if (mobPatch.getAnimator().getLivingAnimation(LivingMotions.DEATH,Animations.BIPED_DEATH).equals(Animations.BIPED_DEATH)) {
                mobPatch.getAnimator().addLivingAnimation(LivingMotions.DEATH, QoLMiscAnimations.EXPRESSIVE_DEATH);
              //  AnimUtils.sendDevDebugmsg("mob has been given death animation");
            }
        }

    }


    @SubscribeEvent
    public static void onEquipMentChange(LivingEquipmentChangeEvent event){
        if(event.getSlot().equals(EquipmentSlot.MAINHAND) && event.getEntity().hasEffect(DawnDayEffects.SEPUKKU)){
            LivingEntity target = event.getEntity();
            if(target instanceof ServerPlayer player){
                ServerPlayerPatch playerPatch = EpicFightCapabilities.getServerPlayerPatch(player);
                if (playerPatch != null) {
                    if (!playerPatch.getAdvancedHoldingItemCapability(InteractionHand.MAIN_HAND).isEmpty()
                            && !Objects.equals(playerPatch.getAdvancedHoldingItemCapability(InteractionHand.MAIN_HAND)
                            .getInnateSkill(playerPatch, playerPatch.getValidItemInHand(InteractionHand.MAIN_HAND)), DawnDaySkills.SEPUKKU.get())) {
                        target.removeEffect(DawnDayEffects.SEPUKKU);
                    }
                }
            }
        }
    }


}
