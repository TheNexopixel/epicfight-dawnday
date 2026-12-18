package net.epicfight_dd.skill.identity.bull_force;

import net.epicfight_dd.EpicFightDawnDay;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import yesman.epicfight.skill.SkillContainer;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = EpicFightDawnDay.MODID)
public final class BullForceEvents {
    private static final Map<ServerPlayer, Vec3> BRACED = new HashMap<>();

    private BullForceEvents() {}

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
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
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || BRACED.isEmpty()) return;
        BRACED.forEach((player, motion) -> {
            if (player.isRemoved()) return;
            player.setDeltaMovement(motion);
            player.connection.send(new ClientboundSetEntityMotionPacket(player));
        });
        BRACED.clear();
    }
}