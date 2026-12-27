package net.dawn_day.world.capabilities.item;

import net.minecraft.world.InteractionHand;
import yesman.epicfight.api.animation.AnimationManager.AnimationAccessor;
import yesman.epicfight.api.animation.LivingMotion;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.item.WeaponCapability;

import java.util.HashMap;
import java.util.Map;

public class DawnDayWeaponCapability extends WeaponCapability {

    protected DawnDayWeaponCapability(WeaponCapability.Builder builder) {
        super(builder);
    }

    public static WeaponCapability.Builder builder() {
        return WeaponCapability.builder().constructor(DawnDayWeaponCapability::new);
    }

    @Override
    public Map<LivingMotion, AnimationAccessor<? extends StaticAnimation>> getLivingMotionModifier(LivingEntityPatch<?> entityPatch, InteractionHand hand) {
        if (hand == InteractionHand.OFF_HAND && !entityPatch.isMirrorMode()) return new HashMap<>();
        return super.getLivingMotionModifier(entityPatch, hand);
    }
}
