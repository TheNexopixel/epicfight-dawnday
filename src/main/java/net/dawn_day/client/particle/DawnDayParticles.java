package net.dawn_day.client.particle;

import net.dawn_day.EpicFightDawnDay;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class DawnDayParticles {
    private DawnDayParticles() {}

    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, EpicFightDawnDay.MODID);

    private static DeferredHolder<ParticleType<?>, ParticleType<?>> register(String name, ParticleType<?> type) {
        return PARTICLES.register(name, () -> type);
    }

    private static DeferredHolder<ParticleType<?>, SimpleParticleType> registerSimple(String name, SimpleParticleType type) {
        return PARTICLES.register(name, () -> type);
    }

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> HUNGER_INDICATOR = registerSimple("hunger_indicator", new SimpleParticleType(false));
}