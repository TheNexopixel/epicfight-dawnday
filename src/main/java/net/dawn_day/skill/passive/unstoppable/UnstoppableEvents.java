package net.dawn_day.skill.passive.unstoppable;

import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.effect.DawnDayEffects;
import net.dawn_day.network.UnstoppableVisualPacket;
import net.dawn_day.skill.DawnDaySkillDataKeys;
import net.dawn_day.skill.DawnDaySkills;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import yesman.epicfight.registry.entries.EpicFightSkills;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID)
public final class UnstoppableEvents {
    private UnstoppableEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void killed(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer killer && event.getEntity() != killer) {
            var container = container(killer);
            if (container != null && killer.isAlive()) {
                Player player = container.getExecutor().getOriginal();
                UnstoppableSkill.refresh(container);
                int cap = container.getDataManager().getDataValue(DawnDaySkillDataKeys.UNSTOPPABLE_CAP);
                UnstoppableSkill.setStacks(container, UnstoppableRules.kill(UnstoppableSkill.stacks(container), cap,
                        event.getEntity() instanceof Player));
                player.level().playSound(
                        null,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        SoundEvents.END_PORTAL_FRAME_FILL,
                        player.getSoundSource(),
                        1.0F,
                        1.20F
                );
            }
        }
        if (event.getEntity() instanceof ServerPlayer victim) {
            var container = container(victim);
            if (container != null) {
                UnstoppableSkill.setStacks(container, 0);
            }
            UnstoppableSkill.clearEffects(victim);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void barrier(LivingIncomingDamageEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()
                || !(event.getAmount() > 0) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        var container = container(player);
        if (container != null && UnstoppableRules.barrierReady(
                UnstoppableSkill.cappedStacks(container), UnstoppableSkill.remainingCooldown(player))) {
            event.setCanceled(true);
            event.setAmount(0);
            ((UnstoppableSkill) container.getSkill()).startBarrierCooldown(container);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void hurt(LivingIncomingDamageEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof ServerPlayer player) || !(event.getAmount() > 0)) {
            return;
        }
        var container = container(player);
        if (container != null) {
            applyHit(event, container);
        }
    }

    private static void applyHit(LivingIncomingDamageEvent event, SkillContainer container) {
        int current = UnstoppableSkill.cappedStacks(container);
        event.setAmount(event.getAmount() * UnstoppableRules.damageMultiplier(current,
                event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)));
        if (UnstoppableRules.uninterruptedStamina(current)) {
            var patch = container.getServerExecutor();
            if (patch.getStaminaRegenAwaitTicks() > 0 && patch.getStamina() < patch.getMaxStamina()) {
                patch.setStaminaRegenAwaitTicks(0);
            }
        }
        int remaining = Math.max(0, current - 1);
        if (remaining < current && container.getServerExecutor().getSkillContainerFor(EpicFightSkills.ADAPTIVE_SKIN.get())
                .filter(value -> !value.isDisabled()).isPresent()
                && container.getServerExecutor().getOriginal().getRandom().nextInt(3) == 0) {
            remaining = current;
        }
        UnstoppableSkill.setStacks(container, remaining);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            UnstoppableSkill.clearEffects(player);
        }
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && container(player) == null) {
            UnstoppableSkill.clearEffects(player);
        }
    }

    @SubscribeEvent
    public static void tracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer observer && event.getTarget() instanceof ServerPlayer player
                && player.hasEffect(DawnDayEffects.UNSTOPPABLE_BARRIER))
            UnstoppableVisualPacket.barrierFor(observer, player);
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.hasEffect(DawnDayEffects.UNSTOPPABLE_BARRIER))
            UnstoppableVisualPacket.barrierFor(player, player);
    }

    private static SkillContainer container(ServerPlayer player) {
        if (DawnDaySkills.UNSTOPPABLE == null) {
            return null;
        }
        var patch = EpicFightCapabilities.getEntityPatch(player, ServerPlayerPatch.class);
        return patch == null ? null : patch.getSkillContainerFor(DawnDaySkills.UNSTOPPABLE.get())
                .filter(value -> !value.isDisabled() && value.getDataManager().hasData(DawnDaySkillDataKeys.UNSTOPPABLE_STACKS))
                .orElse(null);
    }
}
