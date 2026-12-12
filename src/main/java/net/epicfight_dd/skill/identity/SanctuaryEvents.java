package net.epicfight_dd.skill.identity;

import net.epicfight_dd.EpicFightDawnDay;
import net.epicfight_dd.network.SanctuaryVisualPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import yesman.epicfight.skill.SkillContainer;

@Mod.EventBusSubscriber(modid = EpicFightDawnDay.MODID)
public final class SanctuaryEvents {
    private SanctuaryEvents() {}

    static boolean isBlocked(Player player, DamageSource source) {
        return source.getEntity() instanceof LivingEntity attacker && attacker != player
                && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    static void notifyAttacker(DamageSource source) {
        if (source.getEntity() instanceof ServerPlayer attacker) {
            attacker.displayClientMessage(Component.translatable("message.epicfight_dd.sanctuary.protected")
                    .withStyle(ChatFormatting.GOLD), true);
        }
    }

    public static void breakFor(Entity entity) {
        if (!(entity instanceof ServerPlayer player)) return;
        SkillContainer container = SanctuarySkill.find(player);
        if (container != null) {
            ((SanctuarySkill) container.getSkill()).breakProtection(container, player);
        }
    }

    private static ServerPlayer responsiblePlayer(DamageSource source) {
        Entity entity = source.getEntity();
        if (entity instanceof OwnableEntity pet && pet.getOwner() != null) {
            entity = pet.getOwner();
        }
        return entity instanceof ServerPlayer player ? player : null;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!isBlocked(player, event.getSource()) || !SanctuarySkill.isProtected(player)) return;
        event.setCanceled(true);
        notifyAttacker(event.getSource());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHurt(LivingHurtEvent event) {
        if (event.getAmount() <= 0.0F) return;
        DamageSource source = event.getSource();

        if (event.getEntity() instanceof ServerPlayer victim
                && source.getEntity() != null && source.getEntity() != victim) {
            SkillContainer container = SanctuarySkill.find(victim);
            if (container != null) {
                SanctuarySkill skill = (SanctuarySkill) container.getSkill();
                skill.enterCombat(container, victim);
                skill.interrupt(container, victim);
            }
        }

        ServerPlayer offender = responsiblePlayer(source);
        if (offender == null || offender == event.getEntity() || source.is(DamageTypes.THORNS)) return;

        SkillContainer container = SanctuarySkill.find(offender);
        if (container != null) {
            SanctuarySkill skill = (SanctuarySkill) container.getSkill();
            skill.enterCombat(container, offender);
            skill.breakProtection(container, offender);
        }
    }

    @SubscribeEvent
    public static void onVanillaAttack(AttackEntityEvent event) {
        breakFor(event.getEntity());
    }

    @SubscribeEvent
    public static void onShoot(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || event.loadedFromDisk()) return;
        if (event.getEntity() instanceof AbstractArrow arrow && arrow.getOwner() != null) {
            breakFor(arrow.getOwner());
        }
    }

    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (event.getNewTarget() instanceof ServerPlayer player && SanctuarySkill.isProtected(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) end(player);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) end(player);
    }

    private static void end(ServerPlayer player) {
        SkillContainer container = SanctuarySkill.find(player);
        if (container != null) {
            ((SanctuarySkill) container.getSkill()).endSilently(container, player);
        }
    }
    @SubscribeEvent
    public static void onTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer observer && event.getTarget() instanceof ServerPlayer player
                && SanctuarySkill.isProtected(player)) {
            SanctuaryVisualPacket.show(observer, player);
        }
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && SanctuarySkill.isProtected(player)) {
            SanctuaryVisualPacket.show(player, player);
        }
    }
}