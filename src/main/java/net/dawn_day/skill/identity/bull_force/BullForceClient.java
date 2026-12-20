package net.dawn_day.skill.identity.bull_force;

import net.neoforged.neoforge.network.PacketDistributor;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import com.mojang.blaze3d.platform.InputConstants;
import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.client.input.DawnKeymappings;
import net.dawn_day.network.DDNetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import org.lwjgl.glfw.GLFW;
import yesman.epicfight.skill.SkillContainer;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID, value = Dist.CLIENT)
public final class BullForceClient {
    private static int holdTicks;
    private static boolean sent;

    private BullForceClient() {}

    static float holdProgress(int required) {
        return sent ? 0.0F : Math.min(1.0F, holdTicks / (float) required);
    }

    private static boolean isPressed(Minecraft minecraft) {
        InputConstants.Key key = DawnKeymappings.DEVOTION.getKey();
        if (key.getValue() < 0) return false;

        long window = minecraft.getWindow().getWindow();
        return key.getType() == InputConstants.Type.MOUSE
                ? GLFW.glfwGetMouseButton(window, key.getValue()) == GLFW.GLFW_PRESS
                : InputConstants.isKeyDown(window, key.getValue());
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.screen != null || !isPressed(minecraft)) {
            holdTicks = 0;
            sent = false;
            return;
        }
        if (sent) return;

        SkillContainer container = BullForceSkill.find(player);
        if (container == null || !BullForceSkill.canUse(container)) {
            holdTicks = 0;
            return;
        }

        holdTicks++;
        if (BullForceSkill.isStunned(container.getExecutor())
                || BullForceSkill.canBreakExecution(container)
                || holdTicks >= ((BullForceSkill) container.getSkill()).getHoldTicks()) {
            sent = true;
            PacketDistributor.sendToServer(new BullForcePacket());
        }
    }

    @SubscribeEvent
    public static void onPickBlock(InputEvent.InteractionKeyMappingTriggered event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !event.isPickBlock()) return;
        if (!event.getKeyMapping().getKey().equals(DawnKeymappings.DEVOTION.getKey())) return;

        SkillContainer container = BullForceSkill.find(player);
        if (container != null && container.getExecutor().isEpicFightMode()) event.setCanceled(true);
    }
}