package net.epicfight_dd.skill.identity;

import com.mojang.blaze3d.systems.RenderSystem;
import net.epicfight_dd.client.sound.DawnDaySounds;
import net.epicfight_dd.gameasset.animation.QoLMiscAnimations;
import net.epicfight_dd.network.SanctuaryVisualPacket;
import net.epicfight_dd.skill.CustomCooldownSkill;
import net.epicfight_dd.skill.DawnDaySkillDataKeys;
import net.epicfight_dd.skill.DawnDaySkills;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.api.utils.AttackResult;
import yesman.epicfight.client.gui.BattleModeGui;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.SkillDataKey;
import yesman.epicfight.skill.SkillSlots;
import yesman.epicfight.skill.passive.PassiveSkill;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.entity.eventlistener.PlayerEventListener;
import yesman.epicfight.world.entity.eventlistener.PlayerEventListener.EventType;

import java.util.UUID;

public final class SanctuarySkill extends PassiveSkill implements CustomCooldownSkill {
    private static final UUID EVENT_UUID = UUID.fromString("5f0c7c1e-2b94-4e0d-9a37-61d8e4b7c215");
    private static final String COOLDOWN_UNTIL = "epicfight_dd.sanctuary.cooldown_until";
    private static final String COMBAT_UNTIL = "epicfight_dd.sanctuary.combat_until";

    private static final int SYNC_INTERVAL = 20;
    private static final double CALM_RANGE = 48.0D;

    private int durationTicks = 1440;
    private int cooldownTicks = 3600;
    private int interruptCooldownTicks = 200;
    private int combatLockTicks = 160;
    private int castTimeoutTicks = 60;
    private int holdTicks = 10;

    public SanctuarySkill(SkillBuilder<? extends PassiveSkill> builder) {
        super(builder);
    }
    @Override
    public void scaleCooldown(SkillContainer container, float factor) {
        if (!(container.getExecutor().getOriginal() instanceof ServerPlayer player)) return;
        int left = remaining(player, COOLDOWN_UNTIL);
        if (left <= 0) return;

        int reduced = Math.round(left * factor);
        startTimer(player, COOLDOWN_UNTIL, reduced);
        set(container, DawnDaySkillDataKeys.SANCTUARY_COOLDOWN.get(), reduced, true);
    }

    @Override
    public void setParams(CompoundTag p) {
        super.setParams(p);
        durationTicks = readInt(p, "duration_ticks", 1440);
        cooldownTicks = readInt(p, "cooldown_ticks", 3600);
        interruptCooldownTicks = readInt(p, "interrupt_cooldown_ticks", 200);
        combatLockTicks = readInt(p, "combat_lock_ticks", 160);
        castTimeoutTicks = readInt(p, "cast_timeout_ticks", 60);
        holdTicks = readInt(p, "hold_ticks", 10);
    }

    private static int readInt(CompoundTag tag, String key, int fallback) {
        return tag.contains(key) ? Math.max(1, tag.getInt(key)) : fallback;
    }

    public int getHoldTicks() {
        return holdTicks;
    }


    public static SkillContainer find(Player player) {
        PlayerPatch<?> patch = EpicFightCapabilities.getEntityPatch(player, PlayerPatch.class);
        if (patch == null) return null;
        SkillContainer container = patch.getSkill(DawnDaySkills.SANCTUARY);
        return container != null && container.getSkill() instanceof SanctuarySkill ? container : null;
    }

    private static int get(SkillContainer container, SkillDataKey<Integer> key) {
        Integer value = container.getDataManager().getDataValue(key);
        return value == null ? 0 : value;
    }

    private static void set(SkillContainer container, SkillDataKey<Integer> key, int value, boolean sync) {
        if (sync) {
            container.getDataManager().setDataSync(key, value);
        } else {
            container.getDataManager().setData(key, value);
        }
    }

    private static int active(SkillContainer container) {
        return get(container, DawnDaySkillDataKeys.SANCTUARY_TICKS.get());
    }

    private static int casting(SkillContainer container) {
        return get(container, DawnDaySkillDataKeys.SANCTUARY_CAST.get());
    }

    private static int cooldown(SkillContainer container) {
        return get(container, DawnDaySkillDataKeys.SANCTUARY_COOLDOWN.get());
    }

    private static int combat(SkillContainer container) {
        return get(container, DawnDaySkillDataKeys.SANCTUARY_COMBAT.get());
    }

    public static boolean isProtected(Player player) {
        SkillContainer container = find(player);
        return container != null && active(container) > 0;
    }

    public static boolean canStart(SkillContainer container) {
        PlayerPatch<?> patch = container.getExecutor();
        Player player = patch.getOriginal();
        return active(container) <= 0 && casting(container) <= 0
                && cooldown(container) <= 0 && combat(container) <= 0
                && patch.isEpicFightMode() && player.isAlive() && !player.isSpectator()
                && player.isShiftKeyDown() && player.onGround() && !player.isPassenger()
                && player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty();
    }

    private static CompoundTag persisted(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG)) {
            root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        }
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }

    private static int remaining(ServerPlayer player, String key) {
        return (int) Math.max(0L, persisted(player).getLong(key) - player.level().getGameTime());
    }

    private static void startTimer(ServerPlayer player, String key, int ticks) {
        persisted(player).putLong(key, player.level().getGameTime() + ticks);
    }


    @Override
    public void onInitiate(SkillContainer container) {
        super.onInitiate(container);
        PlayerEventListener listener = container.getExecutor().getEventListener();

        listener.addEventListener(EventType.SKILL_CAST_EVENT, EVENT_UUID, event -> {
            if (!container.getExecutor().isLogicalClient()) return;
            var slot = event.getSkillContainer().getSlot();
            if (slot != SkillSlots.BASIC_ATTACK && slot != SkillSlots.WEAPON_INNATE) return;
            if (canStart(container) || SanctuaryClient.isAttackSuppressed()) event.setCanceled(true);
        });

        listener.addEventListener(EventType.ANIMATION_BEGIN_EVENT, EVENT_UUID, event -> {
            if (container.getExecutor().getOriginal() instanceof ServerPlayer player
                    && event.getAnimation() instanceof AttackAnimation) {
                breakProtection(container, player);
            }
        });

        listener.addEventListener(EventType.TAKE_DAMAGE_EVENT_ATTACK, EVENT_UUID, event -> {
            if (active(container) <= 0) return;
            if (!SanctuaryEvents.isBlocked(container.getExecutor().getOriginal(), event.getDamageSource())) return;
            event.setCanceled(true);
            event.setResult(AttackResult.ResultType.MISSED);
            SanctuaryEvents.notifyAttacker(event.getDamageSource());
        });

        if (container.getExecutor().getOriginal() instanceof ServerPlayer player) {
            set(container, DawnDaySkillDataKeys.SANCTUARY_TICKS.get(), 0, false);
            set(container, DawnDaySkillDataKeys.SANCTUARY_CAST.get(), 0, false);
            set(container, DawnDaySkillDataKeys.SANCTUARY_COOLDOWN.get(), remaining(player, COOLDOWN_UNTIL), false);
            set(container, DawnDaySkillDataKeys.SANCTUARY_COMBAT.get(), remaining(player, COMBAT_UNTIL), false);
        }
    }

    @Override
    public void onRemoved(SkillContainer container) {
        PlayerEventListener listener = container.getExecutor().getEventListener();
        listener.removeListener(EventType.SKILL_CAST_EVENT, EVENT_UUID);
        listener.removeListener(EventType.ANIMATION_BEGIN_EVENT, EVENT_UUID);
        listener.removeListener(EventType.TAKE_DAMAGE_EVENT_ATTACK, EVENT_UUID);

        if (container.getExecutor().getOriginal() instanceof ServerPlayer player) {
            endSilently(container, player);
        }
        super.onRemoved(container);
    }


    public void startCast(SkillContainer container) {
        PlayerPatch<?> patch = container.getExecutor();
        if (!canStart(container) || !patch.getEntityState().canUseSkill()) return;

        set(container, DawnDaySkillDataKeys.SANCTUARY_CAST.get(), castTimeoutTicks, true);
        patch.playAnimationSynchronized(QoLMiscAnimations.SANCTUARY_CAST, 0.0F);
    }

    public static void applyFromAnimation(LivingEntityPatch<?> patch) {
        if (!(patch.getOriginal() instanceof ServerPlayer player)) return;
        SkillContainer container = find(player);
        if (container == null || casting(container) <= 0 || !player.isAlive()) return;

        int duration = ((SanctuarySkill) container.getSkill()).durationTicks;
        set(container, DawnDaySkillDataKeys.SANCTUARY_CAST.get(), 0, true);
        set(container, DawnDaySkillDataKeys.SANCTUARY_TICKS.get(), duration, true);
        calmMobs(player);
        burst(player, 40);
        sound(player, SoundEvents.BEACON_ACTIVATE, 1.4F);
    }

    void interrupt(SkillContainer container, ServerPlayer player) {
        if (casting(container) <= 0) return;
        finish(container, player, interruptCooldownTicks);
        sound(player, SoundEvents.FIRE_EXTINGUISH, 1.2F);
        message(player, "interrupted", ChatFormatting.RED);
    }

    void breakProtection(SkillContainer container, ServerPlayer player) {
        if (active(container) <= 0) return;
        finish(container, player, cooldownTicks);
        burst(player, 25);
        sound(player, DawnDaySounds.SHIELD_WORN_OFF.get(), 0.7F);
        message(player, "broken", ChatFormatting.RED);
    }

    void endSilently(SkillContainer container, ServerPlayer player) {
        if (active(container) > 0) {
            finish(container, player, cooldownTicks);
        } else if (casting(container) > 0) {
            finish(container, player, interruptCooldownTicks);
        }
    }

    void enterCombat(SkillContainer container, ServerPlayer player) {
        startTimer(player, COMBAT_UNTIL, combatLockTicks);
        boolean first = combat(container) <= 0;
        set(container, DawnDaySkillDataKeys.SANCTUARY_COMBAT.get(), combatLockTicks, first);
    }

    private static void finish(SkillContainer container, ServerPlayer player, int cooldown) {
        boolean sync = player.connection != null;
        if (sync && active(container) > 0) SanctuaryVisualPacket.send(player, false);

        startTimer(player, COOLDOWN_UNTIL, cooldown);
        set(container, DawnDaySkillDataKeys.SANCTUARY_TICKS.get(), 0, sync);
        set(container, DawnDaySkillDataKeys.SANCTUARY_CAST.get(), 0, sync);
        set(container, DawnDaySkillDataKeys.SANCTUARY_COOLDOWN.get(), cooldown, sync);
    }

    private static void calmMobs(ServerPlayer player) {
        for (Mob mob : player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(CALM_RANGE))) {
            if (mob.getTarget() == player) {
                mob.setTarget(null);
                if (mob instanceof NeutralMob neutral) neutral.stopBeingAngry();
            }

            var brain = mob.getBrain();
            if (brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
                    && brain.getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null) == player) {
                brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
            }
            if (mob instanceof Warden warden) warden.clearAnger(player);
        }
    }

    @Override
    public void updateContainer(SkillContainer container) {
        super.updateContainer(container);

        if (container.getExecutor().isLogicalClient()) {
            countDown(container, DawnDaySkillDataKeys.SANCTUARY_TICKS.get());
            countDown(container, DawnDaySkillDataKeys.SANCTUARY_CAST.get());
            countDown(container, DawnDaySkillDataKeys.SANCTUARY_COOLDOWN.get());
            countDown(container, DawnDaySkillDataKeys.SANCTUARY_COMBAT.get());
            return;
        }

        ServerPlayer player = container.getServerExecutor().getOriginal();
        boolean tickSync = player.tickCount % SYNC_INTERVAL == 0;

        int cast = casting(container);
        if (cast == 1) {
            interrupt(container, player);
        } else if (cast > 1) {
            set(container, DawnDaySkillDataKeys.SANCTUARY_CAST.get(), cast - 1, false);
        }

        int left = active(container);
        if (left == 1) {
            finish(container, player, cooldownTicks);
            sound(player, SoundEvents.BEACON_DEACTIVATE, 1.2F);
            message(player, "expired", ChatFormatting.GRAY);
        } else if (left > 1) {
            set(container, DawnDaySkillDataKeys.SANCTUARY_TICKS.get(), left - 1, tickSync);
            if (tickSync) calmMobs(player);
            SanctuaryVisualPacket.send(player, true);
        }

        mirror(container, DawnDaySkillDataKeys.SANCTUARY_COOLDOWN.get(), remaining(player, COOLDOWN_UNTIL), tickSync);
        mirror(container, DawnDaySkillDataKeys.SANCTUARY_COMBAT.get(), remaining(player, COMBAT_UNTIL), tickSync);
    }

    private static void countDown(SkillContainer container, SkillDataKey<Integer> key) {
        int value = get(container, key);
        if (value > 0) set(container, key, value - 1, false);
    }

    private static void mirror(SkillContainer container, SkillDataKey<Integer> key, int value, boolean tickSync) {
        int shown = get(container, key);
        if (shown == 0 && value == 0 && !tickSync) return;
        set(container, key, value, tickSync || (value == 0) != (shown == 0));
    }


    private static void message(ServerPlayer player, String key, ChatFormatting color) {
        if (player.connection == null) return;
        player.displayClientMessage(
                Component.translatable("message.epicfight_dd.sanctuary." + key).withStyle(color), true);
    }

    private static void sound(ServerPlayer player, SoundEvent sound, float pitch) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, 1.0F, pitch);
    }


    private static void burst(ServerPlayer player, int count) {
        player.serverLevel().sendParticles(ParticleTypes.END_ROD,
                player.getX(), player.getY() + player.getBbHeight() * 0.5D, player.getZ(),
                count, 0.3D, 0.5D, 0.3D, 0.12D);
    }


    @OnlyIn(Dist.CLIENT)
    @Override
    public boolean shouldDraw(SkillContainer container) {
        return !container.isDisabled();
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void drawOnGui(BattleModeGui gui, SkillContainer container, GuiGraphics graphics,
                          float x, float y, float partialTick) {
        int left = active(container);
        int cooldown = cooldown(container);
        int combat = combat(container);
        boolean casting = casting(container) > 0;
        int ix = (int) x;
        int iy = (int) y;

        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(0, gui.getSlidingProgression(), 0);

        if (left > 0 || casting) {
            RenderSystem.setShaderColor(1.0F, 0.85F, 0.4F, 1.0F);
        } else if (cooldown > 0) {
            RenderSystem.setShaderColor(0.45F, 0.45F, 0.45F, 1.0F);
        } else if (combat > 0) {
            RenderSystem.setShaderColor(0.9F, 0.4F, 0.4F, 1.0F);
        }
        graphics.blit(getSkillTexture(), ix, iy, 24, 24, 0, 0, 1, 1, 1, 1);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        if (left > 0) {
            seconds(gui, graphics, left, ix, iy + 15, 0xFFD86A);
        } else if (cooldown > 0) {
            seconds(gui, graphics, cooldown, ix, iy + 15, 0xFFFFFF);
        }
        if (combat > 0 && left <= 0) {
            seconds(gui, graphics, combat, ix, iy + 3, 0xFF6060);
        }

        float hold = SanctuaryClient.holdProgress(holdTicks);
        if (hold > 0.0F) {
            graphics.fill(ix, iy + 22, ix + 24, iy + 24, 0x80000000);
            graphics.fill(ix, iy + 22, ix + Math.round(24 * hold), iy + 24, 0xFFFFD86A);
        }
        pose.popPose();
    }

    @OnlyIn(Dist.CLIENT)
    private static void seconds(BattleModeGui gui, GuiGraphics graphics, int ticks, int x, int y, int color) {
        String text = String.valueOf((ticks + 19) / 20);
        graphics.drawString(gui.getFont(), text, x + (24 - gui.getFont().width(text)) / 2, y, color, true);
    }
}