package net.epicfight_dd.gameasset.animation.optional;



import net.minecraft.world.phys.Vec3;
import  net.shelmarow.combat_evolution.execution.ExecutionTypeManager.Type;

public class DawnDayExecution_TYPES {



    // FLIP X AND Z if attacker / victim goes in opposite directions and too forward than supposed to be
    // and possibly flip rot
    public static final Type KNEE_STOMP = new Type(
            DawnDayExecAnims.EXECUTION_KNEE_STOMP,
            DawnDayExecAnims.EXECUTED_FIST_FULL,
            new Vec3(0.201, 0.0, 1.90), -90.1f, 87
    );

    public static final Type NAOYA = new Type(
            DawnDayExecAnims.NAOYA_EXEC,
            DawnDayExecAnims.NAOYA_EXEC_HIT,
            new Vec3(0.201d,0.0d,0.0d), 180.0f, 90
    );

    public static final Type BATTLESTAFF = new Type(
            DawnDayExecAnims.BATTLESTAFF_EXECUTE,
            DawnDayExecAnims.BATTLESTAFF_EXECUTED,
            new Vec3(1.35, 0.0F, 0.0F), 0.0F, 80
    );
    public static final Type HOOKCLAWS = new Type(
            DawnDayExecAnims.HOOKCLAWS_EXECUTE,
            DawnDayExecAnims.HOOKCLAWS_EXECUTED,
            new Vec3(6.4, 0.0F, 0.0F), 0.0F, 180
    );


    public static final Type MILADY_DUAL = new Type(
            DawnDayExecAnims.MILADY_EXECUTION_DUAL,
            DawnDayExecAnims.MILADY_EXECUTION_HIT_SPECIAL,
            new Vec3(1.35, 0.0F, 0.0F), 0.0F, 50
    );
    public static final Type IRON_FIST = new Type(
            DawnDayExecAnims.IRON_FIST_EXECUTE,
            DawnDayExecAnims.IRON_FIST_EXECUTED,
            new Vec3(0.4, 0.0F, 0.0F), 0.0F, 115
    );
    public static final Type KNIFE_DUAL = new Type(
            DawnDayExecAnims.KNIFE_EXECUTE,
            DawnDayExecAnims.KNIFE_EXECUTED,
            new Vec3(2.95, 0.0F, 0.0F), 0.0F, 215
    );
    public static final Type GREAT_SCYTHE = new Type(
            DawnDayExecAnims.SCYTHE_EXECUTE,
            DawnDayExecAnims.SCYTHE_EXECUTED,
            new Vec3(4.2, 0.0F, 0.0F), 0.0F, 125
    );
    public static final Type LIGHT_GREATSWORD = new Type(
            DawnDayExecAnims.LIGHT_GREATSWORD_EXECUTE,
            DawnDayExecAnims.LIGHT_GREATSWORD_EXECUTED,
            new Vec3(2.0, 0.0F, 0.0F), 0.0F, 132
    );
    public static final Type DUAL_RITUAL_DAGGER = new Type(
            DawnDayExecAnims.RITUS_DAGGER_DUAL_EXECUTE,
            DawnDayExecAnims.RITUS_DAGGER_DUAL_EXECUTED,
            new Vec3(1.50, 0.0F, 0.0F), 0F, 112
    );

    public static final Type ONEHANDED_RITUAL_DAGGER = new Type(
            DawnDayExecAnims.RITUS_DAGGER_EXECUTE,
            DawnDayExecAnims.RITUS_DAGGER_EXECUTED,
            new Vec3(0.6, 0.0F, 0.0F), 0.0F, 112
    );
    public static final Type RUSTY_AXE = new Type(
            DawnDayExecAnims.RUSTY_AXE_EXECUTE,
            DawnDayExecAnims.RUSTY_AXE_EXECUTED,
            new Vec3(3.3, 0.0F, 0.0F), 0.0F, 172
    );
    public static final Type GRIMM = new Type(
            DawnDayExecAnims.GRIMM_EXECUTE,
            DawnDayExecAnims.RUSTY_AXE_EXECUTED,
            new Vec3(3.3, 0.0F, 0.0F), 0.0F, 172
    );
    public static final Type TWINBLADE = new Type(
            DawnDayExecAnims.TWINBLADE_EXECUTE,
            DawnDayExecAnims.TWINBLADE_EXECUTED,
            new Vec3(2.7, 0.0F, 0.0F), 0.0F, 90
    );
    public static final Type LIGHTGREATSWORD_SWORD = new Type(
            DawnDayExecAnims.LG_SW_EXECUTE,
            DawnDayExecAnims.LG_SW_EXECUTED,
            new Vec3(2.55, 0.0F, 0.0F), 0.0F, 112
    );
    public static final Type POLEBLADE = new Type(
            DawnDayExecAnims.POLEBLADE_EXECUTE,
            DawnDayExecAnims.POLEBLADE_EXECUTED,
            new Vec3(2.55, 0.0F, 0.0F), 0.0F, 130
    );





}
