package net.epicfight_dd.mixin;


import net.epicfight_dd.gameasset.animation.DawnDayCollider;
import net.epicfight_dd.gameasset.animation.WoMCompatAnimations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import reascer.wom.gameasset.WOMAnimations;
import reascer.wom.skill.guard.DreadFullBusterSkill;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.item.CapabilityItem;

@Mixin(value = DreadFullBusterSkill.class, remap = false)
public class DreadFullBusterMixin{

    @Inject(method = "getWindupAnimation", at = @At("HEAD"), cancellable = true)
    private void BusterWindup(CapabilityItem capabilityItem, PlayerPatch<?> playerPatch, CallbackInfoReturnable<AnimationManager.AnimationAccessor<?>> cir) {
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.POLEBLADE) {
            cir.setReturnValue(WoMCompatAnimations.POLEBLADE_BUSTER_WINDUP);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.ATHENA) {
            cir.setReturnValue(WoMCompatAnimations.ATHENA_DFB_WINDUP);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.IRON_FIST) {
            cir.setReturnValue(WoMCompatAnimations.HOOKCLAWS_DFB_WINDUP);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.GLORIA) {
            cir.setReturnValue(WoMCompatAnimations.GLORIA_DFB_WINDUP);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.BAT_LONGER|| capabilityItem.getWeaponCollider() == DawnDayCollider.BAT) {
            cir.setReturnValue(WOMAnimations.GREATSWORD_BUSTER_WINDUP);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.SICKLE) {
            cir.setReturnValue (capabilityItem.getStyle(playerPatch) == CapabilityItem.Styles.TWO_HAND ? WOMAnimations.DUALSWORD_BUSTER_WINDUP : WOMAnimations.SWORD_BUSTER_WINDUP);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.GRIMM) {
            cir.setReturnValue(WoMCompatAnimations.GRIMM_DFB_WINDUP);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.BATTLESTAFF_FULL) {
            cir.setReturnValue(WOMAnimations.STAFF_BUSTER_WINDUP);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.HALBERD || capabilityItem.getWeaponCollider() == DawnDayCollider.WARSICKLE|| capabilityItem.getWeaponCollider() == DawnDayCollider.IUDEX_HALBERD|| capabilityItem.getWeaponCollider() == DawnDayCollider.SCYTHE) {
            cir.setReturnValue(WoMCompatAnimations.HALBERD_DFB_WINDUP);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.NIGHTINGALE) {
            cir.setReturnValue(WoMCompatAnimations.NIGHTINGALE_DFB_WINDUP);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.KNIFE || capabilityItem.getWeaponCollider() == DawnDayCollider.FLORETT) {
            cir.setReturnValue(WOMAnimations.SPEAR_BUSTER_WINDUP);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.LIGHT_GREATSWORD|| capabilityItem.getWeaponCollider() == DawnDayCollider.VITREUS) {
            cir.setReturnValue(WOMAnimations.TACHI_BUSTER_WINDUP);
        }
    }

    @SuppressWarnings("SpellCheckingInspection")
    @Inject(method = "getReleaseAnimataion", at = @At("HEAD"), cancellable = true)
    private void BusterRelease(CapabilityItem capabilityItem, PlayerPatch<?> playerPatch, CallbackInfoReturnable<AnimationManager.AnimationAccessor<? extends StaticAnimation>> cir){
        if(capabilityItem.getWeaponCollider() == DawnDayCollider.POLEBLADE){
            cir.setReturnValue(WoMCompatAnimations.POLEBLADE_BUSTER_RELEASE);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.ATHENA) {
            cir.setReturnValue(WoMCompatAnimations.ATHENA_DFB_RELEASE);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.GLORIA) {
            cir.setReturnValue(WoMCompatAnimations.GLORIA_DFB_RELEASE);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.IRON_FIST) {
            cir.setReturnValue(WoMCompatAnimations.HOOKCLAWS_DFB_RELEASE);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.GRIMM) {
            cir.setReturnValue(WoMCompatAnimations.GRIMM_DFB_RELEASE);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.SICKLE) {
            cir.setReturnValue (capabilityItem.getStyle(playerPatch) == CapabilityItem.Styles.TWO_HAND ? WOMAnimations.DUALSWORD_BUSTER_RELEASE : WOMAnimations.SWORD_BUSTER_RELEASE);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.LIGHT_GREATSWORD || capabilityItem.getWeaponCollider() == DawnDayCollider.VITREUS) {
            cir.setReturnValue(WOMAnimations.TACHI_BUSTER_RELEASE);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.KNIFE || capabilityItem.getWeaponCollider() == DawnDayCollider.FLORETT) {
            cir.setReturnValue(WOMAnimations.SPEAR_BUSTER_RELEASE);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.BAT_LONGER|| capabilityItem.getWeaponCollider() == DawnDayCollider.BAT) {
            cir.setReturnValue(WOMAnimations.GREATSWORD_BUSTER_RELEASE);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.BATTLESTAFF_FULL) {
            cir.setReturnValue(WOMAnimations.STAFF_BUSTER_RELEASE);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.NIGHTINGALE) {
            cir.setReturnValue(WoMCompatAnimations.NIGHTINGALE_DFB_RELEASE);
        }
        if (capabilityItem.getWeaponCollider() == DawnDayCollider.HALBERD || capabilityItem.getWeaponCollider() == DawnDayCollider.IUDEX_HALBERD || capabilityItem.getWeaponCollider() == DawnDayCollider.WARSICKLE|| capabilityItem.getWeaponCollider() == DawnDayCollider.SCYTHE) {
            cir.setReturnValue(WoMCompatAnimations.HALBERD_DFB_RELEASE);
        }
    }
}
