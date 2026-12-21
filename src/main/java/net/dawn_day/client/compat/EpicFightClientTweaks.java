package net.dawn_day.client.compat;

import java.util.List;

import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.config.DawnDayConfigs;
import net.dawn_day.world.item.DawnDayItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import yesman.epicfight.client.gui.screen.config.ItemsPreferenceScreen;
import yesman.epicfight.config.ClientConfig;
import yesman.epicfight.world.item.WeaponItem;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class EpicFightClientTweaks {

    private EpicFightClientTweaks() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            try {
                categorizeWeapons();
            } catch (RuntimeException e) {
                EpicFightDawnDay.LOGGER.warn("HOT! Wait no? Could not apply DawnDay Weapons to Weapon Category! Call 911", e);
            }
            try {
                disableTargetOutliner();
            } catch (RuntimeException e) {
                EpicFightDawnDay.LOGGER.warn("Someone messed up and DawnDay was not able to disable the stupid outline! What a fricking mess!", e);
            }
        });
    }

    private static void categorizeWeapons() {
        if (!DawnDayConfigs.Client.AUTO_CATEGORIZE_WEAPONS.get()) return;

        if (ClientConfig.combatCategorizedItems.isEmpty() && ClientConfig.miningCategorizedItems.isEmpty()) {
            ItemsPreferenceScreen.resetItems();
        }

        boolean changed = false;
        for (var holder : DawnDayItems.ITEMS.getEntries()) {
            Item item = holder.get();
            if (!(item instanceof SwordItem) && !(item instanceof WeaponItem)) continue;
            if (ClientConfig.combatCategorizedItems.contains(item) || ClientConfig.miningCategorizedItems.contains(item)) continue;
            ClientConfig.combatCategorizedItems.add(item);
            changed = true;
        }

        if (!changed) return;

        List<String> combat = ClientConfig.combatCategorizedItems.stream().map(i -> BuiltInRegistries.ITEM.getKey(i).toString()).toList();
        List<String> mining = ClientConfig.miningCategorizedItems.stream().map(i -> BuiltInRegistries.ITEM.getKey(i).toString()).toList();
        ClientConfig.COMBAT_CATEGORIZED_ITEMS.set(combat);
        ClientConfig.MINING_CATEGORIZED_ITEMS.set(mining);
        ClientConfig.COMBAT_CATEGORIZED_ITEMS.save();
    }

    private static void disableTargetOutliner() {
        if (!DawnDayConfigs.Client.DISABLE_TARGET_OUTLINER.get()) return;
        if (DawnDayConfigs.Client.TARGET_OUTLINER_HANDLED.get()) return;

        ClientConfig.ENABLE_TARGET_ENTITY_GUIDE.set(false);
        ClientConfig.ENABLE_TARGET_ENTITY_GUIDE.save();
        ClientConfig.enableTargetEntityGuide = false;

        DawnDayConfigs.Client.TARGET_OUTLINER_HANDLED.set(true);
        DawnDayConfigs.Client.TARGET_OUTLINER_HANDLED.save();
    }
}
