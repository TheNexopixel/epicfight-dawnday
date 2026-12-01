package net.epicfight_dd.skill.skill_compats;

import net.epicfight_dd.world.capabilities.item.DawnDayWeaponCategories;
import net.epicfight_dd.world.item.DawnDayItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import nexo.better_axe.skill.AxemanSkill;
import yesman.epicfight.api.client.forgeevent.WeaponCategoryIconRegisterEvent;
import yesman.epicfight.api.forgeevent.SkillBuildEvent;
import yesman.epicfight.compat.ICompatModule;

public class BetterAxeCompat implements ICompatModule {

    @SubscribeEvent
    public static void OnAxeMasterSkillBuilder(SkillBuildEvent.ModRegistryWorker.SkillCreateEvent<AxemanSkill.Builder> event) {
        if (event.getRegistryName().equals(ResourceLocation.fromNamespaceAndPath("better_axe","axe_master"))) {
            AxemanSkill.Builder builder = event.getSkillBuilder();
            builder
                    .addAvailableWeaponCategory(DawnDayWeaponCategories.MORNINGSTAR);
        }
    }

    @Override
    public void onModEventBus(IEventBus eventBus) {
        eventBus.addGenericListener(AxemanSkill.Builder.class,
                EventPriority.NORMAL,
                BetterAxeCompat::OnAxeMasterSkillBuilder);
    }

    @Override
    public void onForgeEventBus(IEventBus iEventBus) {

    }

    @Override
    public void onModEventBusClient(IEventBus eventBus) {
        eventBus.addListener(BetterAxeCompat::onIconCreate);
    }


    @Override
    public void onForgeEventBusClient(IEventBus iEventBus) {

    }
    @OnlyIn(Dist.CLIENT)
    public static void onIconCreate(WeaponCategoryIconRegisterEvent icon){

        icon.registerCategory(DawnDayWeaponCategories.MORNINGSTAR, new ItemStack(DawnDayItems.GRIMM.get()));
    }
}
