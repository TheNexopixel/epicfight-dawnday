package net.dawn_day.skill.identity.bull_force;

import net.neoforged.neoforge.event.tick.ServerTickEvent;

import net.dawn_day.EpicFightDawnDay;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import yesman.epicfight.skill.SkillContainer;

import java.util.HashMap;
import java.util.Map;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID)
public final class BullForceEvents {
    private static final Map<ServerPlayer, Vec3> BRACED = new HashMap<>();

    private BullForceEvents() {}

    @SubscribeEvent
    public static void onHurt(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!event.getSource().is(DamageTypeTags.IS_EXPLOSION)) return;

        SkillContainer container = BullForceSkill.find(player);
        if (container == null) return;
        event.setAmount(event.getAmount() * (1.0F - ((BullForceSkill) container.getSkill()).getExplosionResistance()));
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (event.getLevel().isClientSide) return;
        for (Entity entity : event.getAffectedEntities()) {
            if (entity instanceof ServerPlayer player && BullForceSkill.find(player) != null) {
                BRACED.putIfAbsent(player, player.getDeltaMovement());
            }
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (BRACED.isEmpty()) return;
        BRACED.forEach((player, motion) -> {
            if (player.isRemoved()) return;
            player.setDeltaMovement(motion);
            player.connection.send(new ClientboundSetEntityMotionPacket(player));
        });
        BRACED.clear();
    }
}