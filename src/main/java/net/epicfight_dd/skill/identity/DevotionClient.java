package net.epicfight_dd.skill.identity;

import net.epicfight_dd.EpicFightDawnDay;
import net.epicfight_dd.client.input.DawnKeymappings;
import net.epicfight_dd.network.DDNetworkHandler;
import net.epicfight_dd.network.DevotionPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import yesman.epicfight.skill.SkillContainer;

@Mod.EventBusSubscriber(modid = EpicFightDawnDay.MODID, value = Dist.CLIENT)
public final class DevotionClient {
    private static int holdTicks;
    private static boolean sent;

    private DevotionClient() {}

    static float holdProgress(int required) {
        return sent ? 0.0F : Math.min(1.0F, holdTicks / (float) required);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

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
            DDNetworkHandler.INSTANCE.sendToServer(new DevotionPacket());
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