package net.dawn_day.attribute;

import net.dawn_day.EpicFightDawnDay;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;
import yesman.epicfight.api.client.event.types.registry.RegisterAttributeIconEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import yesman.epicfight.client.gui.screen.SkillBookScreen;

public final class DawnDayAttributeIcons {
    private static final ResourceLocation ICONS = ResourceLocation.fromNamespaceAndPath(
            EpicFightDawnDay.MODID, "textures/gui/attribute_icons.png");

    private DawnDayAttributeIcons() {}

    public static void register() {
        if (FMLEnvironment.dist.isClient()) {
            EpicFightClientEventHooks.Registry.ATTRIBUTE_ICON.registerEvent(DawnDayAttributeIcons::onRegisterIcons);
        }
    }

    public static void onRegisterIcons(RegisterAttributeIconEvent event) {
        event.registerAttribute(DawnDayAttributes.HEALING, new SkillBookScreen.TextureInfo(ICONS, 0, 0, 10, 10));
    }
}