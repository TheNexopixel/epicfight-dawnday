package net.epicfight_dd.events;

import net.epicfight_dd.EpicFightDawnDay;
import net.epicfight_dd.world.item.DawnDayItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

    @SubscribeEvent
    public static void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {


            ItemStack awkwardPotion = PotionUtils.setPotion(
                    new ItemStack(Items.POTION),
                    Potions.AWKWARD);

            ItemStack thickpotion = PotionUtils.setPotion(
                    new ItemStack(Items.POTION),
                    Potions.THICK);

            // HEARTSTOP

            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.REGENERATION)),
                    Ingredient.of(DawnDayItems.RUBY.get()),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.HEART_STOP.get()));

            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.REGENERATION)),
                    Ingredient.of(Items.REDSTONE),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.HEART_STOP_LONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), Potions.REGENERATION)),
                    Ingredient.of(Items.REDSTONE),
                    PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION),DawnDayItems.HEART_STOP_LONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.REGENERATION)),
                    Ingredient.of(Items.GLOWSTONE_DUST),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.HEART_STOP_STRONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), Potions.REGENERATION)),
                    Ingredient.of(Items.GLOWSTONE_DUST),
                    PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION),DawnDayItems.HEART_STOP_STRONG.get()));

            // ENDURANCE
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(awkwardPotion),
                    Ingredient.of(DawnDayItems.PERIDOT.get()),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.STAMINAREGEN.get()));



            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.STAMINAREGEN.get())),
                    Ingredient.of(Items.REDSTONE),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.STAMINAREGEN_LONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), DawnDayItems.STAMINAREGEN.get())),
                    Ingredient.of(Items.REDSTONE),
                    PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION),DawnDayItems.STAMINAREGEN_LONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.STAMINAREGEN.get())),
                    Ingredient.of(Items.GLOWSTONE_DUST),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.STAMINAREGEN_STRONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), DawnDayItems.STAMINAREGEN.get())),
                    Ingredient.of(Items.GLOWSTONE_DUST),
                    PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION),DawnDayItems.STAMINAREGEN_STRONG.get()));

            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.STAMINAREGEN.get())),
                    Ingredient.of(Items.WITHER_ROSE),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.EXHAUSTED.get()));

            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), DawnDayItems.STAMINAREGEN.get())),
                    Ingredient.of(Items.WITHER_ROSE),
                    PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION),DawnDayItems.EXHAUSTED.get()));

            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.LINGERING_POTION), DawnDayItems.STAMINAREGEN.get())),
                    Ingredient.of(Items.WITHER_ROSE),
                    PotionUtils.setPotion(new ItemStack(Items.LINGERING_POTION),DawnDayItems.EXHAUSTED.get()));

            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.EXHAUSTED.get())),
                    Ingredient.of(Items.REDSTONE),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.EXHAUSTED_LONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), DawnDayItems.EXHAUSTED.get())),
                    Ingredient.of(Items.REDSTONE),
                    PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION),DawnDayItems.EXHAUSTED_LONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.EXHAUSTED.get())),
                    Ingredient.of(Items.GLOWSTONE_DUST),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.EXHAUSTED_STRONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), DawnDayItems.EXHAUSTED.get())),
                    Ingredient.of(Items.GLOWSTONE_DUST),
                    PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION),DawnDayItems.EXHAUSTED_STRONG.get()));

            // Stamina Potion
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.AWKWARD)),
                    Ingredient.of(DawnDayItems.MALACHITE.get()),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.MAXSTAMINA.get()));

            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.MAXSTAMINA.get())),
                    Ingredient.of(Items.REDSTONE),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.MAXSTAMINA_LONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), DawnDayItems.MAXSTAMINA.get())),
                    Ingredient.of(Items.REDSTONE),
                    PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION),DawnDayItems.MAXSTAMINA_LONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.MAXSTAMINA.get())),
                    Ingredient.of(Items.GLOWSTONE_DUST),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.MAXSTAMINA_STRONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), DawnDayItems.MAXSTAMINA.get())),
                    Ingredient.of(Items.GLOWSTONE_DUST),
                    PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION),DawnDayItems.MAXSTAMINA_STRONG.get()));

            // POWER
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.AWKWARD)),
                    Ingredient.of(DawnDayItems.RUBY.get()),
                    PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.POWERPOTION.get())
            );
            // MORTAL CURSE
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.STRONG_HEALING)),
                    Ingredient.of(Items.WITHER_ROSE),
                    PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.CURSED.get()));

            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.CURSED.get())),
                    Ingredient.of(Items.REDSTONE),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.CURSED_LONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), DawnDayItems.CURSED.get())),
                    Ingredient.of(Items.REDSTONE),
                    PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION),DawnDayItems.CURSED_LONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.CURSED.get())),
                    Ingredient.of(Items.GLOWSTONE_DUST),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.CURSED_STRONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), DawnDayItems.CURSED.get())),
                    Ingredient.of(Items.GLOWSTONE_DUST),
                    PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION),DawnDayItems.CURSED_STRONG.get()));
            // ACCELERATION
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.MUNDANE)),
                    Ingredient.of(DawnDayItems.JADE.get()),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.SWEEPING.get()));
            // IMPACT
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.AWKWARD)),
                    Ingredient.of(DawnDayItems.AMBER.get()),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.IMPACTPOTION.get()));

            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.IMPACTPOTION.get())),
                    Ingredient.of(Items.REDSTONE),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.IMPACTPOTION_LONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), DawnDayItems.IMPACTPOTION.get())),
                    Ingredient.of(Items.REDSTONE),
                    PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION),DawnDayItems.IMPACTPOTION_LONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.IMPACTPOTION.get())),
                    Ingredient.of(Items.GLOWSTONE_DUST),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.IMPACTPOTION_STRONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), DawnDayItems.IMPACTPOTION.get())),
                    Ingredient.of(Items.GLOWSTONE_DUST),
                    PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION),DawnDayItems.IMPACTPOTION_STRONG.get()));
            // CRUMBLING
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(thickpotion),
                    Ingredient.of(DawnDayItems.RUSTED_METAL_PLATE.get()),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.CRUMBLING.get()));

            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.CRUMBLING.get())),
                    Ingredient.of(Items.REDSTONE),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.CRUMBLING_LONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), DawnDayItems.CRUMBLING.get())),
                    Ingredient.of(Items.REDSTONE),
                    PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION),DawnDayItems.CRUMBLING_LONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.CRUMBLING.get())),
                    Ingredient.of(Items.GLOWSTONE_DUST),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.CRUMBLING_STRONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), DawnDayItems.CRUMBLING.get())),
                    Ingredient.of(Items.GLOWSTONE_DUST),
                    PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION),DawnDayItems.CRUMBLING_STRONG.get()));

            // STUNARMOR
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(thickpotion),
                    Ingredient.of(DawnDayItems.METAL_PLATE.get()),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.STUNARMOR.get()));

            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.STUNARMOR.get())),
                    Ingredient.of(Items.REDSTONE),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.STUNARMOR_LONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), DawnDayItems.STUNARMOR.get())),
                    Ingredient.of(Items.REDSTONE),
                    PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION),DawnDayItems.STUNARMOR_LONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.STUNARMOR.get())),
                    Ingredient.of(Items.GLOWSTONE_DUST),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.STUNARMOR_STRONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), DawnDayItems.STUNARMOR.get())),
                    Ingredient.of(Items.GLOWSTONE_DUST),
                    PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION),DawnDayItems.STUNARMOR_STRONG.get()));


            // FORTIFIED
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(thickpotion),
                    Ingredient.of(DawnDayItems.TANZANITE.get()),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.FORTIFIED.get()));

            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.FORTIFIED.get())),
                    Ingredient.of(Items.REDSTONE),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.FORTIFIED_LONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), DawnDayItems.FORTIFIED.get())),
                    Ingredient.of(Items.REDSTONE),
                    PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION),DawnDayItems.FORTIFIED_LONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.FORTIFIED.get())),
                    Ingredient.of(Items.GLOWSTONE_DUST),
                    PotionUtils.setPotion(new ItemStack(Items.POTION),DawnDayItems.FORTIFIED_STRONG.get()));
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(
                            PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), DawnDayItems.FORTIFIED.get())),
                    Ingredient.of(Items.GLOWSTONE_DUST),
                    PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION),DawnDayItems.FORTIFIED_STRONG.get()));

            // SHIELDING
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(thickpotion),
                    Ingredient.of(DawnDayItems.JADE.get()),
                    PotionUtils.setPotion(new ItemStack(Items.POTION), DawnDayItems.SHIELDING.get(0).get()));

            for (Item container : new Item[]{Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION}) {
                for (int level = 0; level < DawnDayItems.SHIELDING_MAX_AMPLIFIER; level++) {
                    BrewingRecipeRegistry.addRecipe(
                            StrictNBTIngredient.of(PotionUtils.setPotion(new ItemStack(container),
                                    DawnDayItems.SHIELDING.get(level).get())),
                            Ingredient.of(Items.GLOWSTONE_DUST),
                            PotionUtils.setPotion(new ItemStack(container),
                                    DawnDayItems.SHIELDING.get(level + 1).get()));
                }
            }
        });
    }
}
