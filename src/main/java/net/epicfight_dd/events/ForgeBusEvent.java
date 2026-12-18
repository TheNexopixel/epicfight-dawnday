package net.epicfight_dd.events;

import net.epicfight_dd.EpicFightDawnDay;
import net.epicfight_dd.config.DawnDayConfigs;
import net.epicfight_dd.effect.DawnDayEffects;
import net.epicfight_dd.gameasset.animation.QoLMiscAnimations;
import net.epicfight_dd.skill.DawnDaySkills;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.api.forgeevent.EntityStunEvent;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.HumanoidMobPatch;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;
import yesman.epicfight.world.damagesource.StunType;

import java.util.Objects;

@Mod.EventBusSubscriber(modid = EpicFightDawnDay.MODID,bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeBusEvent {

    @SubscribeEvent
    public static void overrideKnockDownStun(EntityStunEvent event){

       if(event.getStunnedEntityPatch() instanceof ServerPlayerPatch serverPlayerPatch){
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
        if(event.getSlot().equals(EquipmentSlot.MAINHAND) && event.getEntity().hasEffect(DawnDayEffects.SEPUKKU.get())){
            LivingEntity target = event.getEntity();
            if(target instanceof ServerPlayer player){
                ServerPlayerPatch playerPatch = EpicFightCapabilities.getServerPlayerPatch(player);
                if (playerPatch != null) {
                    if (!playerPatch.getAdvancedHoldingItemCapability(InteractionHand.MAIN_HAND).isEmpty()
                            && !Objects.equals(playerPatch.getAdvancedHoldingItemCapability(InteractionHand.MAIN_HAND)
                            .getInnateSkill(playerPatch, playerPatch.getValidItemInHand(InteractionHand.MAIN_HAND)), DawnDaySkills.SEPUKKU)) {
                        target.removeEffect(DawnDayEffects.SEPUKKU.get());
                    }
                }
            }
        }
    }


}
