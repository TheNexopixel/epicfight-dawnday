package net.epicfight_dd.gameasset.animation.execution;



import net.epicfight_dd.EpicFightDawnDay;
import net.epicfight_dd.gameasset.animation.QoLMiscAnimations;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.shelmarow.combat_evolution.execution.ExecutionTypeManager;
import  net.shelmarow.combat_evolution.execution.ExecutionTypeManager.Type;
import yesman.epicfight.gameasset.Armatures;

import java.util.Map;
@SuppressWarnings({"removal", "deprecation"})
public class DawnDayExecution_TYPES {





    public static final Type KNEE_STOMP = ExecutionTypeManager.creatExecutionType(
            ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID,"knee_stomp_type"),
            DawnDayExecAnims.EXECUTION_KNEE_STOMP,
            DawnDayExecAnims.EXECUTED_FIST_FULL,
            new Vec3(0.201, 0.0, 1.90), -90.1f, 87
    );

    public static final Type NAOYA = ExecutionTypeManager.creatExecutionType(
            ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID,"naoya_type"),
            DawnDayExecAnims.NAOYA_EXEC,
            DawnDayExecAnims.NAOYA_EXEC_HIT,
            new Vec3(0.201d,0.0d,0.0d), 180.0f, 90,
            Map.of(Armatures.BIPED.registryName(), QoLMiscAnimations.DEATH_SOUL1)

    );

    public static final Type BATTLESTAFF = ExecutionTypeManager.creatExecutionType(
            ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID,"battlestaff_type"),
            DawnDayExecAnims.BATTLESTAFF_EXECUTE,
            DawnDayExecAnims.BATTLESTAFF_EXECUTED,
            new Vec3(1.35, 0.0F, 0.0F), 0.0F, 80
    );
    public static final Type HOOKCLAWS = ExecutionTypeManager.creatExecutionType(
            ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID,"hookclaws_dual_type"),
            DawnDayExecAnims.HOOKCLAWS_EXECUTE,
            DawnDayExecAnims.HOOKCLAWS_EXECUTED,
            new Vec3(6.4, 0.0F, 0.0F), 0.0F, 180
    );


    public static final Type MILADY_DUAL = ExecutionTypeManager.creatExecutionType(
            ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID,"milady_dual_type"),
            DawnDayExecAnims.MILADY_EXECUTION_DUAL,
            DawnDayExecAnims.MILADY_EXECUTION_HIT_SPECIAL,
            new Vec3(1.35, 0.0F, 0.0F), 0.0F, 50
    );
    public static final Type IRON_FIST = ExecutionTypeManager.creatExecutionType(
            ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID,"iron_fist_type"),
            DawnDayExecAnims.IRON_FIST_EXECUTE,
            DawnDayExecAnims.IRON_FIST_EXECUTED,
            new Vec3(0.4, 0.0F, 0.0F), 0.0F, 115
    );
    public static final Type KNIFE_DUAL = ExecutionTypeManager.creatExecutionType(
            ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID,"knife_dual_type"),
            DawnDayExecAnims.KNIFE_EXECUTE,
            DawnDayExecAnims.KNIFE_EXECUTED,
            new Vec3(2.95, 0.0F, 0.0F), 0.0F, 215
    );
    public static final Type GREAT_SCYTHE = ExecutionTypeManager.creatExecutionType(
            ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID,"great_scythe_type"),
            DawnDayExecAnims.SCYTHE_EXECUTE,
            DawnDayExecAnims.SCYTHE_EXECUTED,
            new Vec3(4.2, 0.0F, 0.0F), 0.0F, 125
    );
    public static final Type LIGHT_GREATSWORD = ExecutionTypeManager.creatExecutionType(
            ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID,"lightgreatsword_type"),
            DawnDayExecAnims.LIGHT_GREATSWORD_EXECUTE,
            DawnDayExecAnims.LIGHT_GREATSWORD_EXECUTED,
            new Vec3(2.0, 0.0F, 0.0F), 0.0F, 132
    );
    public static final Type DUAL_RITUAL_DAGGER = ExecutionTypeManager.creatExecutionType(
            ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID,"ritual_dagger_dual_type"),
            DawnDayExecAnims.RITUS_DAGGER_DUAL_EXECUTE,
            DawnDayExecAnims.RITUS_DAGGER_DUAL_EXECUTED,
            new Vec3(1.50, 0.0F, 0.0F), 0F, 112
    );

    public static final Type ONEHANDED_RITUAL_DAGGER = ExecutionTypeManager.creatExecutionType(
            ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID,"ritual_dagger_onehand_type"),
            DawnDayExecAnims.RITUS_DAGGER_EXECUTE,
            DawnDayExecAnims.RITUS_DAGGER_EXECUTED,
            new Vec3(0.6, 0.0F, 0.0F), 0.0F, 112
    );
    public static final Type RUSTY_AXE = ExecutionTypeManager.creatExecutionType(
            ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID,"rusty_axe_type"),
            DawnDayExecAnims.RUSTY_AXE_EXECUTE,
            DawnDayExecAnims.RUSTY_AXE_EXECUTED,
            new Vec3(3.3, 0.0F, 0.0F), 0.0F, 172,
            Map.of(Armatures.BIPED.registryName(), DawnDayExecAnims.RUSTY_AXE_EXECUTED_KILLED)
    );
    public static final Type GRIMM = ExecutionTypeManager.creatExecutionType(
            ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID,"grimm_type"),
            DawnDayExecAnims.GRIMM_EXECUTE,
            DawnDayExecAnims.RUSTY_AXE_EXECUTED,
            new Vec3(3.3, 0.0F, 0.0F), 0.0F, 172
    );
    public static final Type TWINBLADE = ExecutionTypeManager.creatExecutionType(
            ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID,"twinblade_type"),
            DawnDayExecAnims.TWINBLADE_EXECUTE,
            DawnDayExecAnims.TWINBLADE_EXECUTED,
            new Vec3(2.7, 0.0F, 0.0F), 0.0F, 90
    );
    public static final Type LIGHTGREATSWORD_SWORD = ExecutionTypeManager.creatExecutionType(
            ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID,"light_greatsword_ochs_type"),
            DawnDayExecAnims.LG_SW_EXECUTE,
            DawnDayExecAnims.LG_SW_EXECUTED,
            new Vec3(2.55, 0.0F, 0.0F), 0.0F, 112
    );
    public static final Type POLEBLADE = ExecutionTypeManager.creatExecutionType(
            ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID,"poleblade_type"),
            DawnDayExecAnims.POLEBLADE_EXECUTE,
            DawnDayExecAnims.POLEBLADE_EXECUTED,
            new Vec3(2.55, 0.0F, 0.0F), 0.0F, 130,
            Map.of(Armatures.BIPED.registryName(), QoLMiscAnimations.DEATH_MOB_GENERIC11)
    );
    public static final Type TEST_ASSASINATION = ExecutionTypeManager.creatAssassinationType(
            ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID,"test_assasination"),
            DawnDayExecAnims.POLEBLADE_EXECUTE,
            DawnDayExecAnims.POLEBLADE_EXECUTED,
            new Vec3(2.55, 0.0F, 0.0F), 0.0F, 70,
            Map.of(Armatures.BIPED.registryName(), QoLMiscAnimations.DEATH_MOB_GENERIC11)
    );





}
