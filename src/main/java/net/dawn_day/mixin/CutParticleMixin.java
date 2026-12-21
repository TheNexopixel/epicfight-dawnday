package net.dawn_day.mixin;

import net.dawn_day.config.DawnDayConfigs;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.client.particle.CutParticle;

@Mixin(value = CutParticle.class, remap = false)
public abstract class CutParticleMixin extends TextureSheetParticle {

    protected CutParticleMixin(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void epicfight_dd_randomRoll(ClientLevel level, double x, double y, double z, SpriteSet sprites, CallbackInfo ci) {
        if (!DawnDayConfigs.Client.RANDOM_CUT_PARTICLE_ROTATION.get()) return;
        float roll = this.random.nextFloat() * ((float) Math.PI * 2.0F);
        this.oRoll = roll;
        this.roll = roll;
    }
}
