package net.dawn_day.client.gui;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import com.mojang.blaze3d.systems.RenderSystem;
import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.skill.DawnDaySkillDataKeys;
import net.dawn_day.skill.dodge.HeatedStepsRules;
import net.dawn_day.skill.dodge.HeatedStepsSkill;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import yesman.epicfight.client.ClientEngine;
import yesman.epicfight.main.EpicFightMod;
import yesman.epicfight.network.EpicFightNetworkManager;
import yesman.epicfight.network.client.CPSkillRequest;
import yesman.epicfight.skill.SkillSlots;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID, value = Dist.CLIENT)
public final class HeatedStepsMeter {
    private static final ResourceLocation METER = texture("charge_bar");
    private static final ResourceLocation TRIGGER = texture("charge_bar_trigger");
    private static final ResourceLocation SELECTED = texture("charge_bar_trigger_activated");
    private static final ResourceLocation EPIC_FIGHT_CHARGING_BAR = EpicFightMod.identifier("charging_bar");
    private HeatedStepsMeter() {}

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
                var mc = Minecraft.getInstance();
        if (mc.player == null) return;
        var patch = EpicFightCapabilities.getLocalPlayerPatch(mc.player);
        if (patch == null) return;
        var container = patch.getSkill(SkillSlots.DODGE);
        if (!(container.getSkill() instanceof HeatedStepsSkill skill) || !patch.isHoldingSkill(skill)) return;
        if (mc.screen == null && mc.player.isAlive() && patch.isEpicFightMode()) return;
        EpicFightNetworkManager.sendToServer(new CPSkillRequest(SkillSlots.DODGE, CPSkillRequest.WorkType.CANCEL));
        patch.resetHolding();
        yesman.epicfight.client.events.engine.ControlEngine.getInstance().releaseAllServedKeys();
        container.getDataManager().setData(DawnDaySkillDataKeys.HEATED_STEPS_RESULT_UNTIL, 0);
    }

    @SubscribeEvent
    public static void hideEpicFightChargingBar(RenderGuiLayerEvent.Pre event) {
        if (!EPIC_FIGHT_CHARGING_BAR.equals(event.getName())) return;
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        var patch = EpicFightCapabilities.getLocalPlayerPatch(player);
        if (patch != null && patch.getHoldingSkill() instanceof HeatedStepsSkill) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null || mc.options.hideGui || mc.player.isSpectator()) return;
        var patch = EpicFightCapabilities.getLocalPlayerPatch(mc.player);
        if (patch == null) return;
        var container = patch.getSkill(SkillSlots.DODGE);
        if (!(container.getSkill() instanceof HeatedStepsSkill skill)) return;
        boolean holding = patch.isHoldingSkill(skill);
        float ticks = holding ? patch.getSkillChargingTicks(event.getPartialTick().getGameTimeDeltaPartialTick(true))
                : container.getDataManager().getDataValue(DawnDaySkillDataKeys.HEATED_STEPS_RESULT);
        if (ticks < HeatedStepsRules.TAP_TICKS || !holding && mc.player.tickCount
                >= container.getDataManager().getDataValue(DawnDaySkillDataKeys.HEATED_STEPS_RESULT_UNTIL)) return;
        var graphics = event.getGuiGraphics();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        float scale = 1.5F;
        graphics.pose().pushPose();
        graphics.pose().translate((mc.getWindow().getGuiScaledWidth() - 64 * scale) / 2,
                mc.getWindow().getGuiScaledHeight() - 75, 0);
        graphics.pose().scale(scale, scale, 1);
        graphics.blit(METER, 0, 0, 0, 0, 64, 8, 64, 8);
        graphics.pose().translate(HeatedStepsRules.marker(ticks) - 3.5F, -2.5F, 0);
        graphics.blit(holding ? TRIGGER : SELECTED, 0, 0, 0, 0, 7, 13, 7, 13);
        graphics.pose().popPose();
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "textures/gui/" + name + ".png");
    }
}
