package net.epicfight_dd.gameasset.animation;

import net.epicfight_dd.gameasset.animation.execution.DawnDayExecAnims;
import net.minecraftforge.fml.ModList;
import net.shelmarow.combat_evolution.CombatEvolution;
import reascer.wom.main.WeaponsOfMinecraft;
import yesman.epicfight.api.animation.AnimationManager;


public class AnimationBuildNexus {
// we register like this to manage animations more easily

    public static void buildAnimations(AnimationManager.AnimationBuilder builder) {

        DawnDayAnimations.build(builder); // use this builder from this and put it there


            QoLMiscAnimations.animBuild(builder);


        WingStanceAnims.build(builder);

        if (ModList.get().isLoaded(CombatEvolution.MOD_ID)) {
            DawnDayExecAnims.build(builder);
        }
        if (ModList.get().isLoaded(WeaponsOfMinecraft.MODID)) {
            WoMCompatAnimations.build(builder);
        }
    }


}
