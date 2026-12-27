package net.dawn_day;

import net.dawn_day.attribute.DawnDayAttributes;
import net.dawn_day.client.particle.DawnDayParticles;
import net.dawn_day.client.sound.DawnDaySounds;
import net.dawn_day.effect.DawnDayEffects;
import net.dawn_day.skill.DawnDaySkillDataKeys;
import net.dawn_day.skill.DawnDaySkills;
import net.dawn_day.world.capabilities.item.DawnDayConditionals;
import net.dawn_day.world.capabilities.item.DawnDayMovesets;
import net.dawn_day.world.capabilities.item.DawnDayWeaponCapabilityPreset;
import net.dawn_day.world.item.DawnDayCreativeTab;
import net.dawn_day.world.item.DawnDayItems;
import net.neoforged.bus.api.IEventBus;

import java.util.function.Consumer;

public enum DawnDayRegisters {
    SOUNDS(DawnDaySounds.SOUNDS::register),
    ATTRIBUTES(DawnDayAttributes.ATTRIBUTES::register),
    ITEMS(DawnDayItems.ITEMS::register),
    CREATIVE_TABS(DawnDayCreativeTab.CREATIVE_MODE_TABS::register),
    SKILL_DATA_KEYS(DawnDaySkillDataKeys.DATA_KEYS::register),
    PARTICLES(DawnDayParticles.PARTICLES::register),
    EFFECTS(DawnDayEffects.EFFECTS::register),
    POTIONS(DawnDayItems.POTIONS::register),
    SKILLS(DawnDaySkills.REGISTRY::register),
    WEAPON_CONDITIONALS(DawnDayConditionals.REGISTRY::register),
    MOVESETS(DawnDayMovesets.REGISTRY::register),
    WEAPON_PRESETS(DawnDayWeaponCapabilityPreset.REGISTRY::register);

    private final Consumer<IEventBus> registrar;

    DawnDayRegisters(Consumer<IEventBus> registrar) {
        this.registrar = registrar;
    }

    public void register(IEventBus modBus) {
        this.registrar.accept(modBus);
    }

    public static void registerAll(IEventBus modBus) {
        for (DawnDayRegisters registry : DawnDayRegisters.values()) {
            EpicFightDawnDay.LOGGER.debug("Registered {}", registry);
            registry.register(modBus);
        }
    }
}