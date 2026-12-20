package net.dawn_day.events;

import net.dawn_day.config.DawnDayConfigs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber
public class RespawnEvent {
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {

        if (DawnDayConfigs.Server.ENABLE_SPECTATOR_RESPAWN.get().equals(true)) {

            if (!(event.getEntity() instanceof ServerPlayer player)) {
                return;
            }

            player.setGameMode(GameType.SPECTATOR);
        }
    }
}
