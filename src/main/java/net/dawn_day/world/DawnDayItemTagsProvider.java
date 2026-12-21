package net.dawn_day.world;

import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.world.item.DawnDayItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class DawnDayItemTagsProvider extends ItemTagsProvider {

    public DawnDayItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagLookup<Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, EpicFightDawnDay.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        this.tag(ItemTags.SWORDS)
                .add(
                        DawnDayItems.BAT.get(),
                        DawnDayItems.SPIKED_BAT.get(),
                        DawnDayItems.BACKHAND_BLADE.get(),
                        DawnDayItems.BLOOD_RITUS_DAGGER.get(),
                        DawnDayItems.NIGHT_RITUS_DAGGER.get(),
                        DawnDayItems.IRON_FIST.get(),
                        DawnDayItems.HOOKCLAWS.get(),
                        DawnDayItems.POLEBLADE.get(),
                        DawnDayItems.IUDEX_HALBERD.get(),

                        DawnDayItems.DIAMOND_MESSER.get(),
                        DawnDayItems.GOLDEN_MESSER.get(),
                        DawnDayItems.NETHERITE_MESSER.get(),
                        DawnDayItems.IRON_MESSER.get(),

                        DawnDayItems.IRON_SICKLE.get(),
                        DawnDayItems.GOLDEN_SICKLE.get(),
                        DawnDayItems.NETHERITE_SICKLE.get(),
                        DawnDayItems.DIAMOND_SICKLE.get(),

                        DawnDayItems.SABER.get(),

                        DawnDayItems.IRON_KNIFE.get(),
                        DawnDayItems.DIAMOND_KNIFE.get(),
                        DawnDayItems.NETHERITE_KNIFE.get(),
                        DawnDayItems.GOLDEN_KNIFE.get(),

                        DawnDayItems.WOODEN_BATTLESTAFF.get(),
                        DawnDayItems.AMETHYST_BATTLESTAFF.get(),
                        DawnDayItems.IRON_BATTLESTAFF.get(),
                        DawnDayItems.GOLDEN_BATTLESTAFF.get(),
                        DawnDayItems.DIAMOND_BATTLESTAFF.get(),
                        DawnDayItems.NETHERITE_BATTLESTAFF.get(),

                        DawnDayItems.MILADY.get(),
                        DawnDayItems.BONECUTTING_SAW.get(),

                        DawnDayItems.NETHERITE_LIGHT_GREATSWORD.get(),
                        DawnDayItems.DIAMOND_LIGHT_GREATSWORD.get(),
                        DawnDayItems.GOLDEN_LIGHT_GREATSWORD.get(),
                        DawnDayItems.IRON_LIGHT_GREATSWORD.get(),
                        DawnDayItems.WAR_SICKLE.get(),

                        DawnDayItems.DIAMOND_HALBERD.get(),
                        DawnDayItems.GOLDEN_HALBERD.get(),
                        DawnDayItems.IRON_HALBERD.get(),
                        DawnDayItems.NETHERITE_HALBERD.get(),
                        DawnDayItems.STONE_BATTLESTAFF.get(),
                        DawnDayItems.STONE_KNIFE.get(),
                        DawnDayItems.STONE_MESSER.get(),
                        DawnDayItems.STONE_SICKLE.get(),
                        DawnDayItems.STONE_LIGHT_GREATSWORD.get(),
                        DawnDayItems.STONE_HALBERD.get(),
                        DawnDayItems.IRON_FLORETT.get(),
                        DawnDayItems.STONE_FLORETT.get(),
                        DawnDayItems.GOLDEN_FLORETT.get(),
                        DawnDayItems.DIAMOND_FLORETT.get(),
                        DawnDayItems.NETHERITE_FLORETT.get(),
                        DawnDayItems.ECLIPSE.get(),
                        DawnDayItems.BLOOD_KNIFE.get(),
                        DawnDayItems.NEEDLE.get(),
                        DawnDayItems.SANGUINEUS.get(),
                        DawnDayItems.REVENANT.get(),
                        DawnDayItems.ATHENA.get(),
                        DawnDayItems.CRESCENDO.get(),
                        DawnDayItems.GLORIA.get(),
                        DawnDayItems.HORUS_FANG.get(),
                        DawnDayItems.GRIMM.get(),
                        DawnDayItems.NIGHTINGALE.get(),
                        DawnDayItems.TWINBLADE.get(),
                        DawnDayItems.VITREUS.get(),
                        DawnDayItems.SCYTHE.get(),
                        DawnDayItems.BRONZE_SCYTHE.get(),
                        DawnDayItems.RUSTY_LUMBERJACK_AXE.get()
                );
    }
}
