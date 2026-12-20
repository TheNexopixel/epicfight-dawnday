package net.epicfight_dd.events;

import net.epicfight_dd.EpicFightDawnDay;
import net.epicfight_dd.world.item.DawnDayItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.crafting.StrictNBTIngredient;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod.EventBusSubscriber(modid = EpicFightDawnDay.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEvents {
    private static final Item[] CONTAINERS = {Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION};

    @SubscribeEvent
    public static void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModEvents::registerBrewing);
    }

    private static void registerBrewing() {

        base(DawnDayItems.VITALITY.get(), DawnDayItems.CITRINE.get(), DawnDayItems.VITALITY.get());
        variants(DawnDayItems.VITALITY.get(), DawnDayItems.VITALITY_LONG.get(), DawnDayItems.VITALITY_STRONG.get());

        base(Potions.REGENERATION, DawnDayItems.RUBY.get(), DawnDayItems.HEART_STOP.get());
        variants(Potions.REGENERATION, DawnDayItems.HEART_STOP_LONG.get(), DawnDayItems.HEART_STOP_STRONG.get());

        base(Potions.AWKWARD, DawnDayItems.PERIDOT.get(), DawnDayItems.STAMINAREGEN.get());
        variants(DawnDayItems.STAMINAREGEN.get(), DawnDayItems.STAMINAREGEN_LONG.get(), DawnDayItems.STAMINAREGEN_STRONG.get());
        allContainers(DawnDayItems.STAMINAREGEN.get(), Items.WITHER_ROSE, DawnDayItems.EXHAUSTED.get());
        variants(DawnDayItems.EXHAUSTED.get(), DawnDayItems.EXHAUSTED_LONG.get(), DawnDayItems.EXHAUSTED_STRONG.get());

        base(Potions.AWKWARD, DawnDayItems.MALACHITE.get(), DawnDayItems.MAXSTAMINA.get());
        variants(DawnDayItems.MAXSTAMINA.get(), DawnDayItems.MAXSTAMINA_LONG.get(), DawnDayItems.MAXSTAMINA_STRONG.get());

        base(Potions.AWKWARD, DawnDayItems.RUBY.get(), DawnDayItems.POWERPOTION.get());

        base(Potions.STRONG_HEALING, Items.WITHER_ROSE, DawnDayItems.CURSED.get());
        variants(DawnDayItems.CURSED.get(), DawnDayItems.CURSED_LONG.get(), DawnDayItems.CURSED_STRONG.get());

        base(Potions.MUNDANE, DawnDayItems.JADE.get(), DawnDayItems.SWEEPING.get());

        base(Potions.AWKWARD, DawnDayItems.AMBER.get(), DawnDayItems.IMPACTPOTION.get());
        variants(DawnDayItems.IMPACTPOTION.get(), DawnDayItems.IMPACTPOTION_LONG.get(), DawnDayItems.IMPACTPOTION_STRONG.get());

        base(Potions.THICK, DawnDayItems.RUSTED_METAL_PLATE.get(), DawnDayItems.CRUMBLING.get());
        variants(DawnDayItems.CRUMBLING.get(), DawnDayItems.CRUMBLING_LONG.get(), DawnDayItems.CRUMBLING_STRONG.get());

        base(Potions.THICK, DawnDayItems.METAL_PLATE.get(), DawnDayItems.STUNARMOR.get());
        variants(DawnDayItems.STUNARMOR.get(), DawnDayItems.STUNARMOR_LONG.get(), DawnDayItems.STUNARMOR_STRONG.get());

        base(Potions.THICK, DawnDayItems.TANZANITE.get(), DawnDayItems.FORTIFIED.get());
        variants(DawnDayItems.FORTIFIED.get(), DawnDayItems.FORTIFIED_LONG.get(), DawnDayItems.FORTIFIED_STRONG.get());

        base(Potions.THICK, DawnDayItems.JADE.get(), DawnDayItems.SHIELDING.get(0).get());
        for (int level = 0; level < DawnDayItems.SHIELDING_MAX_AMPLIFIER; level++) {
            allContainers(DawnDayItems.SHIELDING.get(level).get(), Items.GLOWSTONE_DUST,
                    DawnDayItems.SHIELDING.get(level + 1).get());
        }
    }

    private static ItemStack stack(Item container, Potion potion) {
        return PotionUtils.setPotion(new ItemStack(container), potion);
    }

    private static void recipe(Item container, Potion from, Item ingredient, Potion to) {
        BrewingRecipeRegistry.addRecipe(
                StrictNBTIngredient.of(stack(container, from)),
                Ingredient.of(ingredient),
                stack(container, to));
    }

    private static void base(Potion from, Item ingredient, Potion to) {
        recipe(Items.POTION, from, ingredient, to);
    }

    private static void allContainers(Potion from, Item ingredient, Potion to) {
        for (Item container : CONTAINERS) {
            recipe(container, from, ingredient, to);
        }
    }

    private static void variants(Potion from, Potion longer, Potion stronger) {
        allContainers(from, Items.REDSTONE, longer);
        allContainers(from, Items.GLOWSTONE_DUST, stronger);
    }
}