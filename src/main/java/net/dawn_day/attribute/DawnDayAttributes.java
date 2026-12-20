package net.dawn_day.attribute;

import net.dawn_day.EpicFightDawnDay;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class DawnDayAttributes {
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, EpicFightDawnDay.MODID);
    private static final List<DeferredHolder<Attribute, Attribute>> REGISTERED_ATTRIBUTES = new ArrayList<>();

    public static final DeferredHolder<Attribute, Attribute> HEALING = register("healing", new RangedAttribute("attribute.name.epicfight_dd.healing", 1, 0, 1024).setSyncable(true));

    private DawnDayAttributes() {}

    private static <T extends Attribute> DeferredHolder<Attribute, Attribute> register(String name, T attribute) {
        DeferredHolder<Attribute, Attribute> holder = ATTRIBUTES.register(name, () -> attribute);
        REGISTERED_ATTRIBUTES.add(holder);
        return holder;
    }

    @SubscribeEvent
    public static void onAttributeModify(EntityAttributeModificationEvent event) {
        for (var type : event.getTypes()) {
            for (DeferredHolder<Attribute, Attribute> attribute : REGISTERED_ATTRIBUTES) {
                if (!event.has(type, attribute)) {
                    event.add(type, attribute);
                }
            }
        }
    }
}
