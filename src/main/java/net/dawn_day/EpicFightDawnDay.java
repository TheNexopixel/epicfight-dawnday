package net.dawn_day;

import net.dawn_day.compat.DawnDayCompatibilities;
import net.dawn_day.config.DawnDayConfigs;
import net.dawn_day.compat.DefaultEpicFightSkillCompat;
import net.dawn_day.attribute.DawnDayAttributeIcons;
import net.dawn_day.events.ForgeBusEvent;
import net.dawn_day.api.animation.AnimUtils;
import net.dawn_day.world.capabilities.item.DawnDayWeaponCategories;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import yesman.epicfight.compat.ICompatModule;
import yesman.epicfight.world.capabilities.item.WeaponCategory;

import java.nio.file.Path;
import java.util.Optional;

@Mod(EpicFightDawnDay.MODID)
public class EpicFightDawnDay {
    public static final String MODID = "epicfight_dd";
    public static final Logger LOGGER = LogManager.getLogger("EpicFightDawnDay");

    public static ResourceLocation identifier(String name) {
        return ResourceLocation.fromNamespaceAndPath(MODID, name);
    }

    public EpicFightDawnDay(IEventBus bus, ModContainer container) {
        DawnDayConfigs.register(container);
        DawnDayRegisters.registerAll(bus);

        WeaponCategory.ENUM_MANAGER.registerEnumCls(MODID, DawnDayWeaponCategories.class);
        DefaultEpicFightSkillCompat.register();
        DawnDayAttributeIcons.register();
        ForgeBusEvent.register();
        AnimUtils.register();

        bus.addListener(this::addPackFindersEvent);

        for (DawnDayCompatibilities compat : DawnDayCompatibilities.values()) {
            if (ModList.get().isLoaded(compat.getModId())) {
                ICompatModule.loadCompatModule(bus, compat.getModuleClass());
            }
        }
    }

    private void addPackFindersEvent(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) return;

        addBuiltInPack(event, "Slam High Pitch", Pack.Position.BOTTOM);
        addBuiltInPack(event, "16xTrails", Pack.Position.BOTTOM);
        addBuiltInPack(event, "DawnDay3D Weapon Pack", Pack.Position.TOP);
    }

    private static void addBuiltInPack(AddPackFindersEvent event, String name, Pack.Position position) {
        Path resourcePath = ModList.get().getModFileById(MODID).getFile().findResource("packs/" + name);
        PackLocationInfo location = new PackLocationInfo(name, Component.translatable("pack." + name + ".title"), PackSource.BUILT_IN, Optional.empty());
        Pack pack = Pack.readMetaAndCreate(location, new PathPackResources.PathResourcesSupplier(resourcePath), PackType.CLIENT_RESOURCES, new PackSelectionConfig(false, position, false));

        if (pack != null) {
            event.addRepositorySource(consumer -> consumer.accept(pack));
        }
    }
}
