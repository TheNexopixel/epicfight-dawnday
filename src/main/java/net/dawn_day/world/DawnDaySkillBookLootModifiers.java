package net.dawn_day.world;

import java.util.List;
import yesman.epicfight.registry.EpicFightRegistries;

import net.dawn_day.EpicFightDawnDay;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import yesman.epicfight.data.loot.function.SetSkillFunction;
import yesman.epicfight.registry.entries.EpicFightItems;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID)
public final class DawnDaySkillBookLootModifiers {
    private DawnDaySkillBookLootModifiers() {}

    private static final String[] COMMON = {
            EpicFightDawnDay.MODID + ":riposte",
            EpicFightDawnDay.MODID + ":outlasting",
            EpicFightDawnDay.MODID + ":rapid_retreat",
            EpicFightDawnDay.MODID + ":cortisol",
            EpicFightDawnDay.MODID + ":reciprocal",
            EpicFightDawnDay.MODID + ":restocking",
            EpicFightDawnDay.MODID + ":air_dash"
    };

    private static final String[] HOGLIN = {
            EpicFightDawnDay.MODID + ":gorged_bulwark",
            EpicFightDawnDay.MODID + ":final_strength"
    };
    private static final String[] RIPOSTE = {
            EpicFightDawnDay.MODID + ":riposte"
    };
    private static final String[] HONOR_GUARD = {
            EpicFightDawnDay.MODID + ":honor_guard"
    };
    private static final String[] ENDER_DRAGON = {
            EpicFightDawnDay.MODID + ":redemption"
    };
    private static final String[] RAVAGER = {
            EpicFightDawnDay.MODID + ":unstoppable",
            EpicFightDawnDay.MODID + ":bull_force"
    };
    private static final String[] DIVINE_PUNISHMENT = {
            EpicFightDawnDay.MODID + ":divine_punishment",
            EpicFightDawnDay.MODID + ":sanctuary"
    };
    private static final String[] HEATED_STEP = {
            EpicFightDawnDay.MODID + ":heated_step"
    };

    private record ChestEntry(ResourceLocation table, float minRolls, float maxRolls, float chance, String[] skills) {}

    private record MobEntry(ResourceLocation table, float chance, boolean playerKillOnly, String[] skills) {}

    private static final List<ChestEntry> CHESTS = List.of(
            new ChestEntry(BuiltInLootTables.SIMPLE_DUNGEON.location(), 1, 2, 0.15F, COMMON),
            new ChestEntry(BuiltInLootTables.ABANDONED_MINESHAFT.location(), 1, 2, 0.15F, COMMON),
            new ChestEntry(BuiltInLootTables.DESERT_PYRAMID.location(), 1, 2, 0.30F, COMMON),
            new ChestEntry(BuiltInLootTables.JUNGLE_TEMPLE.location(), 1, 2, 0.30F, COMMON),
            new ChestEntry(BuiltInLootTables.VILLAGE_TEMPLE.location(), 1, 1, 0.70F, DIVINE_PUNISHMENT),
            new ChestEntry(BuiltInLootTables.CLERIC_GIFT.location(), 1, 1, 0.70F, DIVINE_PUNISHMENT),
            new ChestEntry(BuiltInLootTables.PILLAGER_OUTPOST.location(), 1, 2, 0.25F, COMMON),
            new ChestEntry(BuiltInLootTables.SHIPWRECK_MAP.location(), 1, 1, 0.15F, COMMON),
            new ChestEntry(BuiltInLootTables.UNDERWATER_RUIN_BIG.location(), 1, 1, 0.20F, COMMON),
            new ChestEntry(BuiltInLootTables.STRONGHOLD_LIBRARY.location(), 1, 3, 0.40F, COMMON),
            new ChestEntry(BuiltInLootTables.WOODLAND_MANSION.location(), 1, 3, 0.40F, COMMON),
            new ChestEntry(BuiltInLootTables.BASTION_TREASURE.location(), 0, 1, 0.10F, HEATED_STEP),
            new ChestEntry(BuiltInLootTables.BASTION_OTHER.location(), 1, 2, 0.35F, COMMON),
            new ChestEntry(BuiltInLootTables.ANCIENT_CITY.location(), 1, 2, 0.35F, COMMON),
            new ChestEntry(BuiltInLootTables.END_CITY_TREASURE.location(), 1, 2, 0.40F, COMMON)
    );

    private static final List<MobEntry> MOBS = List.of(
            new MobEntry(mob("skeleton"), 0.006F, true, RIPOSTE),
            new MobEntry(mob("zombie"), 0.02F, true, RIPOSTE),
            new MobEntry(mob("husk"), 0.01F, true, COMMON),
            new MobEntry(mob("evoker"), 0.1F, true, DIVINE_PUNISHMENT),
            new MobEntry(mob("goat"), 0.04F, true, HONOR_GUARD),
            new MobEntry(mob("stray"), 0.01F, true, COMMON),
            new MobEntry(mob("hoglin"), 0.05F, true, HOGLIN),
            new MobEntry(mob("ravager"), 0.09F, true, RAVAGER),
            new MobEntry(mob("strider"), 0.05F, true, HEATED_STEP),
            new MobEntry(mob("ender_dragon"), 1.0F, true, ENDER_DRAGON),
            new MobEntry(mob("warden"), 1.0F, true, COMMON),
            new MobEntry(mob("zoglin"), 0.7F, true, HOGLIN),
            new MobEntry(mob("elder_guardian"), 0.5F, true, COMMON)
    );

    private static Object[] weighted(String[] skills) {
        java.util.List<Object> list = new java.util.ArrayList<>();
        for (String skill : skills) {
            EpicFightRegistries.SKILL.getHolder(ResourceLocation.parse(skill)).ifPresent(holder -> {
                list.add(1.0F);
                list.add(holder);
            });
        }
        return list.toArray();
    }

    private static ResourceLocation mob(String name) {
        return ResourceLocation.fromNamespaceAndPath("minecraft", "entities/" + name);
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        ResourceLocation name = event.getName();

        for (ChestEntry entry : CHESTS) {
            if (entry.table().equals(name)) {
                event.getTable().addPool(LootPool.lootPool()
                        .setRolls(UniformGenerator.between(entry.minRolls(), entry.maxRolls()))
                        .when(LootItemRandomChanceCondition.randomChance(entry.chance()))
                        .add(LootItem.lootTableItem(EpicFightItems.SKILLBOOK.get())
                                .apply(SetSkillFunction.builder(weighted(entry.skills()))))
                        .build());
            }
        }

        for (MobEntry entry : MOBS) {
            if (entry.table().equals(name)) {
                LootPool.Builder pool = LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(LootItemRandomChanceCondition.randomChance(entry.chance()))
                        .add(LootItem.lootTableItem(EpicFightItems.SKILLBOOK.get())
                                .apply(SetSkillFunction.builder(weighted(entry.skills()))));

                if (entry.playerKillOnly()) {
                    pool.when(LootItemKilledByPlayerCondition.killedByPlayer());
                }
                event.getTable().addPool(pool.build());
            }
        }
    }
}