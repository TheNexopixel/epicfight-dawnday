package net.epicfight_dd.skill.identity;

import net.epicfight_dd.EpicFightDawnDay;
import net.epicfight_dd.network.DDNetworkHandler;
import net.epicfight_dd.network.SanctuaryPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import yesman.epicfight.api.client.input.InputManager;
import yesman.epicfight.api.client.input.action.EpicFightInputAction;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;

@Mod.EventBusSubscriber(modid = EpicFightDawnDay.MODID, value = Dist.CLIENT)
public final class SanctuaryClient {
    private static final int RELEASE_GRACE_TICKS = 5;

    private static int holdTicks;
    private static int suppressTicks;
    private static boolean sent;

    private SanctuaryClient() {}

    static boolean isAttackSuppressed() {
        return suppressTicks > 0;
    }

    static float holdProgress(int required) {
        return sent ? 0.0F : Math.min(1.0F, holdTicks / (float) required);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (suppressTicks > 0) suppressTicks--;

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        boolean held = player != null && minecraft.screen == null
                && InputManager.isActionActive(EpicFightInputAction.ATTACK);
        if (!held) {
            holdTicks = 0;
            sent = false;
            return;
        }
        if (sent) {
            suppressTicks = RELEASE_GRACE_TICKS;
            return;
        }

        LocalPlayerPatch patch = EpicFightCapabilities.getLocalPlayerPatch(player);
        SkillContainer container = SanctuarySkill.find(player);
        if (patch == null || container == null || !SanctuarySkill.canStart(container)
                || !patch.canPlayAttackAnimation()) {
            holdTicks = 0;
            return;
        }

        if (++holdTicks >= ((SanctuarySkill) container.getSkill()).getHoldTicks()) {
            sent = true;
            suppressTicks = RELEASE_GRACE_TICKS;
            DDNetworkHandler.INSTANCE.sendToServer(new SanctuaryPacket(true));
        }
    }

    @SubscribeEvent
    public static void onEmptySwing(PlayerInteractEvent.LeftClickEmpty event) {
        if (SanctuarySkill.isProtected(event.getEntity())) {
            DDNetworkHandler.INSTANCE.sendToServer(new SanctuaryPacket(false));
        }
    }
}