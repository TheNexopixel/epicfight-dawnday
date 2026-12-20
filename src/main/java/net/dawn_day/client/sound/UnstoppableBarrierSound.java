package net.dawn_day.client.sound;

import net.dawn_day.effect.DawnDayEffects;
import net.dawn_day.network.UnstoppableVisualPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;

import java.util.concurrent.ThreadLocalRandom;

public final class UnstoppableBarrierSound extends EntityBoundSoundInstance {
    private final Player player;

    private UnstoppableBarrierSound(Player player) {
        super(SoundEvents.RESPAWN_ANCHOR_AMBIENT, player.getSoundSource(), 0.8F,
                (float) ThreadLocalRandom.current().nextDouble(.96, 1.04), player,
                ThreadLocalRandom.current().nextLong());
        this.player = player;
    }

    public static void play(UnstoppableVisualPacket packet) {
        var minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return;
        var entity = minecraft.level.getEntity(packet.entityId());
        if (entity instanceof Player player && player.getUUID().equals(packet.playerId())
                && player.isAlive() && player.hasEffect(DawnDayEffects.UNSTOPPABLE_BARRIER))
            minecraft.getSoundManager().play(new UnstoppableBarrierSound(player));
    }

    @Override
    public void tick() {
        if (Minecraft.getInstance().level != player.level() || !player.isAlive()
                || !player.hasEffect(DawnDayEffects.UNSTOPPABLE_BARRIER)) {
            stop();
            return;
        }
        super.tick();
    }
}
