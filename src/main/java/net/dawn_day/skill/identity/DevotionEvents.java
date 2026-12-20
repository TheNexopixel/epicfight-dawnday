package net.dawn_day.skill.identity;

import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.skill.DawnDaySkills;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import yesman.epicfight.skill.SkillContainer;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID)
public final class DevotionEvents {
    private DevotionEvents() {}

    private static void reflect(LivingEntity attacker) {
        if (attacker.level().isClientSide || !(DawnDaySkills.DEVOTION.get() instanceof DevotionSkill skill)) return;
        Player owner = DevotionSkill.markedBy(attacker);
        if (owner != null) skill.reflect(attacker, owner);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void onAttack(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        if (source.getDirectEntity() instanceof Projectile) return;
        if (source.getEntity() instanceof LivingEntity attacker && attacker != event.getEntity()) reflect(attacker);
    }

    @SubscribeEvent
    public static void onShoot(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || event.loadedFromDisk()) return;
        if (!(event.getEntity() instanceof Projectile projectile)) return;
        if (projectile instanceof FishingHook || projectile instanceof ThrownEnderpearl) return;
        if (projectile.getOwner() instanceof LivingEntity shooter) reflect(shooter);
    }

    @SubscribeEvent
    public static void onHurt(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide) return;
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) return;
        if (!(DawnDaySkills.DEVOTION.get() instanceof DevotionSkill skill)) return;
        if (DevotionSkill.markedBy(attacker) == null) return;
        event.setAmount(event.getAmount() * (1.0F - skill.reductionFor(attacker)));
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        end(event.getEntity());

        Entity cause = event.getSource().getEntity();
        if (cause == null && event.getSource().is(DamageTypes.WITHER)) cause = event.getEntity().getKillCredit();
        if (!(cause instanceof ServerPlayer killer)) return;

        SkillContainer container = DevotionSkill.find(killer);
        if (container != null) {
            ((DevotionSkill) container.getSkill()).rewardKill(container, killer, event.getEntity(), event.getSource());
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        end(event.getEntity());
    }

    private static void end(Entity entity) {
        if (!(entity instanceof ServerPlayer player)) return;
        SkillContainer container = DevotionSkill.find(player);
        if (container != null) ((DevotionSkill) container.getSkill()).end(container, player);
    }
}