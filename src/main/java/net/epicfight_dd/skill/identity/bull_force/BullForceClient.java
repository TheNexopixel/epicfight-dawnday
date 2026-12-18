package net.epicfight_dd.skill.identity.bull_force;

import com.mojang.blaze3d.platform.InputConstants;
import net.epicfight_dd.EpicFightDawnDay;
import net.epicfight_dd.client.input.DawnKeymappings;
import net.epicfight_dd.network.DDNetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;
import yesman.epicfight.skill.SkillContainer;

@Mod.EventBusSubscriber(modid = EpicFightDawnDay.MODID, value = Dist.CLIENT)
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
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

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
            DDNetworkHandler.INSTANCE.sendToServer(new BullForcePacket());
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