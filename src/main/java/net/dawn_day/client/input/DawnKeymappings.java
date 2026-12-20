package net.dawn_day.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import net.dawn_day.EpicFightDawnDay;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import yesman.epicfight.client.input.CombatKeyMapping;
import yesman.epicfight.client.input.EpicFightInputCategories;

import java.util.ArrayList;
import java.util.List;


@SuppressWarnings("UnstableApiUsage")
@EventBusSubscriber(modid = EpicFightDawnDay.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class DawnKeymappings {

    private static final List<KeyMapping> REGISTERED_KEYMAPPINGS = new ArrayList<>();

    private static CombatKeyMapping registerCombat(String description, int keyCode, String category) {
        CombatKeyMapping keyMapping = new CombatKeyMapping(description, keyCode, category);
        REGISTERED_KEYMAPPINGS.add(keyMapping);
        return keyMapping;
    }
    private static CombatKeyMapping registerCombatMouse(String description, int button, String category) {
        CombatKeyMapping keyMapping = new CombatKeyMapping(description, InputConstants.Type.MOUSE, button, category);
        REGISTERED_KEYMAPPINGS.add(keyMapping);
        return keyMapping;
    }

    public static final KeyMapping SWITCH_STANCE = registerCombat("WingStance Mode", InputConstants.KEY_J, EpicFightInputCategories.COMBAT);
    public static final KeyMapping DEVOTION = registerCombatMouse("key.epicfight_dd.devotion", InputConstants.MOUSE_BUTTON_MIDDLE, EpicFightInputCategories.COMBAT);

    @SubscribeEvent
    public static void registerKeyZ(RegisterKeyMappingsEvent event){
        for (KeyMapping keyMapping : REGISTERED_KEYMAPPINGS) {
            event.register(keyMapping);
        }
    }


}
