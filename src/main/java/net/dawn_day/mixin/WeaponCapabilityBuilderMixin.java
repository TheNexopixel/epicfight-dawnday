package net.dawn_day.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.world.capabilities.item.WeaponCapability;

@Mixin(value = WeaponCapability.Builder.class, remap = false)
public abstract class WeaponCapabilityBuilderMixin {
    @Redirect(method = "livingMotionModifier", at = @At(value = "INVOKE", target = "Lyesman/epicfight/api/animation/AnimationManager;checkNull(Lyesman/epicfight/api/asset/AssetAccessor;)Z"))
    private boolean epicfight_dd_allowUnloadedAccessor(AssetAccessor<?> accessor) {
        return accessor == null;
    }
}
