package net.dawn_day.skill.identity;

import net.neoforged.neoforge.network.PacketDistributor;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.client.input.DawnKeymappings;
import net.dawn_day.network.DDNetworkHandler;
import net.dawn_day.network.DevotionPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import yesman.epicfight.skill.SkillContainer;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID, value = Dist.CLIENT)
public final class DevotionClient {
    private static int holdTicks;
    private static boolean sent;

    private DevotionClient() {}

    static float holdProgress(int required) {
        return sent ? 0.0F : Math.min(1.0F, holdTicks / (float) required);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.screen != null || !DawnKeymappings.DEVOTION.isDown()) {
            holdTicks = 0;
            sent = false;
            return;
        }
        if (sent) return;

        SkillContainer container = DevotionSkill.find(player);
        if (container == null || !DevotionSkill.canToggle(container)) {
            holdTicks = 0;
            return;
        }

        if (++holdTicks >= ((DevotionSkill) container.getSkill()).getHoldTicks()) {
            sent = true;
            PacketDistributor.sendToServer(new DevotionPacket());
        }
    }

    @SubscribeEvent
    public static void onPickBlock(InputEvent.InteractionKeyMappingTriggered event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !event.isPickBlock()) return;
        if (!event.getKeyMapping().getKey().equals(DawnKeymappings.DEVOTION.getKey())) return;

        SkillContainer container = DevotionSkill.find(player);
        if (container != null && container.getExecutor().isEpicFightMode()) event.setCanceled(true);
    }
}