package net.epicfight_dd.attribute;

import net.epicfight_dd.EpicFightDawnDay;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import yesman.epicfight.api.client.forgeevent.AttributeIconRegisterEvent;
import yesman.epicfight.client.gui.screen.SkillBookScreen;

@Mod.EventBusSubscriber(modid = EpicFightDawnDay.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class DawnDayAttributeIcons {
    private static final ResourceLocation ICONS = ResourceLocation.fromNamespaceAndPath(
            EpicFightDawnDay.MODID, "textures/gui/attribute_icons.png");

    private DawnDayAttributeIcons() {}

    @SubscribeEvent
    public static void onRegisterIcons(AttributeIconRegisterEvent event) {
        event.registerAttribute(DawnDayAttributes.HEALING.get(), new SkillBookScreen.TextureInfo(ICONS, 0, 0, 10, 10));
    }
}