package net.dawn_day.events;

import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.world.item.DawnDayItems;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID)
public class ModEvents {

    @SubscribeEvent
    public static void onRegisterBrewingRecipes(RegisterBrewingRecipesEvent event) {
        var builder = event.getBuilder();

        builder.addMix(Potions.AWKWARD, DawnDayItems.CITRINE.get(), DawnDayItems.VITALITY);
        builder.addMix(DawnDayItems.VITALITY, Items.REDSTONE, DawnDayItems.VITALITY_LONG);
        builder.addMix(DawnDayItems.VITALITY, Items.GLOWSTONE_DUST, DawnDayItems.VITALITY_STRONG);
        builder.addMix(Potions.REGENERATION, DawnDayItems.RUBY.get(), DawnDayItems.HEART_STOP);
        builder.addMix(Potions.REGENERATION, Items.REDSTONE, DawnDayItems.HEART_STOP_LONG);
        builder.addMix(Potions.REGENERATION, Items.GLOWSTONE_DUST, DawnDayItems.HEART_STOP_STRONG);
        builder.addMix(Potions.AWKWARD, DawnDayItems.PERIDOT.get(), DawnDayItems.STAMINAREGEN);
        builder.addMix(DawnDayItems.STAMINAREGEN, Items.REDSTONE, DawnDayItems.STAMINAREGEN_LONG);
        builder.addMix(DawnDayItems.STAMINAREGEN, Items.GLOWSTONE_DUST, DawnDayItems.STAMINAREGEN_STRONG);
        builder.addMix(DawnDayItems.STAMINAREGEN, Items.WITHER_ROSE, DawnDayItems.EXHAUSTED);
        builder.addMix(DawnDayItems.EXHAUSTED, Items.REDSTONE, DawnDayItems.EXHAUSTED_LONG);
        builder.addMix(DawnDayItems.EXHAUSTED, Items.GLOWSTONE_DUST, DawnDayItems.EXHAUSTED_STRONG);
        builder.addMix(Potions.AWKWARD, DawnDayItems.MALACHITE.get(), DawnDayItems.MAXSTAMINA);
        builder.addMix(DawnDayItems.MAXSTAMINA, Items.REDSTONE, DawnDayItems.MAXSTAMINA_LONG);
        builder.addMix(DawnDayItems.MAXSTAMINA, Items.GLOWSTONE_DUST, DawnDayItems.MAXSTAMINA_STRONG);
        builder.addMix(Potions.AWKWARD, DawnDayItems.RUBY.get(), DawnDayItems.POWERPOTION);
        builder.addMix(Potions.STRONG_HEALING, Items.WITHER_ROSE, DawnDayItems.CURSED);
        builder.addMix(DawnDayItems.CURSED, Items.REDSTONE, DawnDayItems.CURSED_LONG);
        builder.addMix(DawnDayItems.CURSED, Items.GLOWSTONE_DUST, DawnDayItems.CURSED_STRONG);
        builder.addMix(Potions.MUNDANE, DawnDayItems.JADE.get(), DawnDayItems.SWEEPING);
        builder.addMix(Potions.AWKWARD, DawnDayItems.AMBER.get(), DawnDayItems.IMPACTPOTION);
        builder.addMix(DawnDayItems.IMPACTPOTION, Items.REDSTONE, DawnDayItems.IMPACTPOTION_LONG);
        builder.addMix(DawnDayItems.IMPACTPOTION, Items.GLOWSTONE_DUST, DawnDayItems.IMPACTPOTION_STRONG);
        builder.addMix(Potions.THICK, DawnDayItems.RUSTED_METAL_PLATE.get(), DawnDayItems.CRUMBLING);
        builder.addMix(DawnDayItems.CRUMBLING, Items.REDSTONE, DawnDayItems.CRUMBLING_LONG);
        builder.addMix(DawnDayItems.CRUMBLING, Items.GLOWSTONE_DUST, DawnDayItems.CRUMBLING_STRONG);
        builder.addMix(Potions.THICK, DawnDayItems.METAL_PLATE.get(), DawnDayItems.STUNARMOR);
        builder.addMix(DawnDayItems.STUNARMOR, Items.REDSTONE, DawnDayItems.STUNARMOR_LONG);
        builder.addMix(DawnDayItems.STUNARMOR, Items.GLOWSTONE_DUST, DawnDayItems.STUNARMOR_STRONG);
        builder.addMix(Potions.THICK, DawnDayItems.TANZANITE.get(), DawnDayItems.FORTIFIED);
        builder.addMix(DawnDayItems.FORTIFIED, Items.REDSTONE, DawnDayItems.FORTIFIED_LONG);
        builder.addMix(DawnDayItems.FORTIFIED, Items.GLOWSTONE_DUST, DawnDayItems.FORTIFIED_STRONG);
        builder.addMix(Potions.THICK, DawnDayItems.JADE.get(), DawnDayItems.SHIELDING.get(0));

        for (int level = 0; level < DawnDayItems.SHIELDING_MAX_AMPLIFIER; level++) {
            builder.addMix(DawnDayItems.SHIELDING.get(level), Items.GLOWSTONE_DUST, DawnDayItems.SHIELDING.get(level + 1));
        }
    }
}
