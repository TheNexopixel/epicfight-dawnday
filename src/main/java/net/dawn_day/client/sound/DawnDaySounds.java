package net.dawn_day.client.sound;

import net.dawn_day.EpicFightDawnDay;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;

public class DawnDaySounds {

    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "epicfight_dd");


    public static final DeferredHolder<SoundEvent, SoundEvent> Milady_light_slash = registerSound("sfx.milady_slash");
    public static final DeferredHolder<SoundEvent, SoundEvent> Milady_heavy_slash = registerSound("sfx.milady_heavy_slash");
    public static final DeferredHolder<SoundEvent, SoundEvent> Milady_dual_slash = registerSound("sfx.milady_dual_slash");
    public static final DeferredHolder<SoundEvent, SoundEvent> piercing_fang = registerSound("sfx.piercing_fang");
    public static final DeferredHolder<SoundEvent, SoundEvent> milady_light_sweep = registerSound("sfx.milady_extra_light");
    public static final DeferredHolder<SoundEvent, SoundEvent> battlestaff_swing = registerSound("sfx.battlestaff_swing");
    public static final DeferredHolder<SoundEvent, SoundEvent> guard_break = registerSound("sfx.guard_break");
    public static final DeferredHolder<SoundEvent, SoundEvent> GLORIA_ULT_1 = registerSound("sfx.gloria_ult_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> poise_break = registerSound("sfx.poise_break");
    public static final DeferredHolder<SoundEvent, SoundEvent> GUARD_COUNTER = registerSound("sfx.guard_counter");
    public static final DeferredHolder<SoundEvent, SoundEvent> REDEMPTION = registerSound("sfx.redemption");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHIELD_APPLY = registerSound("sfx.shield_apply");
    public static final DeferredHolder<SoundEvent, SoundEvent> SHIELD_WORN_OFF = registerSound("sfx.shield_worn_off");
    public static final DeferredHolder<SoundEvent, SoundEvent> GRAB_MOB = registerSound("sfx.grab_mob");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCYTHE_SWING = registerSound("sfx.scythe_swing");
    public static final DeferredHolder<SoundEvent, SoundEvent> SCYTHE_SWING_HEAVY = registerSound("sfx.scythe_swing_heavy");
    public static final DeferredHolder<SoundEvent, SoundEvent> soft_wipe = registerSound("sfx.soft_wipe");
    public static final DeferredHolder<SoundEvent, SoundEvent> Light_Punch = registerSound("sfx.light_punch");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRITICAL_HIT = registerSound("sfx.critical_hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> PULL_OUT = registerSound("sfx.pull_out");
    public static final DeferredHolder<SoundEvent, SoundEvent> KILLED1 = registerSound("sfx.killed1");
    public static final DeferredHolder<SoundEvent, SoundEvent> KILLED2 = registerSound("sfx.killed2");
    public static final DeferredHolder<SoundEvent, SoundEvent> KILLED3 = registerSound("sfx.killed3");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAINED = registerSound("sfx.drained");
    public static final DeferredHolder<SoundEvent, SoundEvent> CURSED1 = registerSound("sfx.cursed_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> CURSED2 = registerSound("sfx.cursed_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> BEAST_EYE_1 = registerSound("sfx.beast_eye_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> BEAST_EYE_2 = registerSound("sfx.beast_eye_2");




    private static DeferredHolder<SoundEvent, SoundEvent> registerSound(String name) {
        ResourceLocation res = ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, name);
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(res));
    }
}
