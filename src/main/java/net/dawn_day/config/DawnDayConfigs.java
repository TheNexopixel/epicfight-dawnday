package net.dawn_day.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;

public class DawnDayConfigs {
    public static void register(ModContainer context) {
        context.registerConfig(ModConfig.Type.COMMON, Common.SPEC);
        context.registerConfig(ModConfig.Type.SERVER, Server.SPEC);
        context.registerConfig(ModConfig.Type.CLIENT, Client.SPEC);
    }

    public static class Common {

        public static final ModConfigSpec.Builder BUILDER =
                new ModConfigSpec.Builder();

        public static final ModConfigSpec.BooleanValue ENABLE_DEATH_SOUND =
                BUILDER
                        .comment("Enable Death Sound Effect (Default: true)")
                        .define("deathsound", true);

        public static final ModConfigSpec.BooleanValue ENABLE_CUSTOM_STUN_ANIMATIONS =
                BUILDER
                        .comment("Enable Custom Stun Animation. Be Aware by disabling this, things may not work well. (Default: true)")
                        .define("custom_stun", true);

        public static final ModConfigSpec.BooleanValue ENABLE_DEATH_PARTICLES =
                BUILDER
                        .comment("Enables the Particles on DawnDays Custom Death Animations (Default: false)")
                        .define("death_particles", false);

        public static final ModConfigSpec.BooleanValue ENABLE_CUSTOM_MOB_DEATH_ANIM =
                BUILDER
                        .comment("Enable custom death animations on humanoid mob (Default: true) <<Only affects mobs with vanilla ef death animation>>")
                        .define("mob_death_anim", true);

        public static final ModConfigSpec.BooleanValue ENABLE_PLAYER_DEATH_ANIMATIONS =
                BUILDER
                        .comment("Enable custom death animations on Players (Default: true)")
                        .define("custom_player_death_anim", true);

        public static final ModConfigSpec.DoubleValue SEPUKKU_ATTACK_DAMAGE =
                BUILDER
                        .comment("Sepukku attack damage multiplier (Default: 0.3)(0.3 = 30%)")
                        .defineInRange("sepukku_attack_damage", 0.3D, -10D, 10D);

        public static final ModConfigSpec.DoubleValue SEPUKKU_IMPACT =
                BUILDER
                        .comment("Sepukku impact bonus(Default: 0.6)")
                        .defineInRange("sepukku_impact", 0.6D, -100D, 100D);

        public static final ModConfigSpec.BooleanValue OVERRIDE_DEFAULT_EXECUTIONS =
                BUILDER
                        .comment("This Option overrides the Executions for Dual Dagger and Onehand Sword (Default: true)")
                        .define("override_default_executions", true);

        public static final ModConfigSpec SPEC = BUILDER.build();

    }

    public static class Server {

        public static final ModConfigSpec.Builder BUILDER =
                new ModConfigSpec.Builder();

        public static final ModConfigSpec.BooleanValue ENABLE_SPECTATOR_RESPAWN =
                BUILDER
                        .comment("Set Gamemode to Spectator when a player respawns (Default: false)")
                        .define("death_spectator", false);

        public static final ModConfigSpec.BooleanValue REMOVE_WOM_TIME_TRAVEL_REQUIREMENT = BUILDER
                .comment("Removes the Shadow Step requirement from Weapons of Miracles Time Travel skill. (Default: false)")
                .define("remove_wom_time_travel_requirement", false);

        public static final ModConfigSpec.BooleanValue REMOVE_WOM_DFB_REQUIREMENT = BUILDER
                .comment("Removes the skill requirement from Weapons of Miracles Dreadful Buster skill. (Default: false)")
                .define("remove_wom_dfb_requirement", false);

        public static final ModConfigSpec SPEC = BUILDER.build();

    }

    public static class Client {

        public static final ModConfigSpec.Builder BUILDER =
                new ModConfigSpec.Builder();

        public static final ModConfigSpec.BooleanValue AUTO_CATEGORIZE_WEAPONS =
                BUILDER
                        .comment("Adds Weapons to Weapon Category, that fixes that you could break blocks with weapons(Default: true)")
                        .define("auto_categorize_weapons", true);

        public static final ModConfigSpec.BooleanValue RANDOM_CUT_PARTICLE_ROTATION =
                BUILDER
                        .comment("BLADE HIT Particles has now random rotation (Default: true)")
                        .define("random_cut_particle_rotation", true);

        public static final ModConfigSpec.BooleanValue DISABLE_TARGET_OUTLINER =
                BUILDER
                        .comment("Disable Epic Fights shitty Red Outline by default (Default: true)")
                        .define("disable_target_outliner", true);

        public static final ModConfigSpec.BooleanValue TARGET_OUTLINER_HANDLED =
                BUILDER
                        .comment("Is for disable_target_outliner if you turn it back on, do not touch this")
                        .define("target_outliner_handled", false);

        public static final ModConfigSpec SPEC = BUILDER.build();

    }
}
