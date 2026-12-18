package net.epicfight_dd.skill.identity;

import com.mojang.blaze3d.systems.RenderSystem;
import net.epicfight_dd.client.sound.DawnDaySounds;
import net.epicfight_dd.effect.DawnDayEffects;
import net.epicfight_dd.network.DevotionVisualPacket;
import net.epicfight_dd.skill.DawnDaySkillDataKeys;
import net.epicfight_dd.skill.DawnDaySkills;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import yesman.epicfight.api.animation.AnimationPlayer;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.client.gui.BattleModeGui;
import yesman.epicfight.gameasset.EpicFightSkills;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.passive.PassiveSkill;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.damagesource.EpicFightDamageTypeTags;
import yesman.epicfight.world.entity.DeathHarvestOrb;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

public final class DevotionSkill extends PassiveSkill {
    private static final UUID BONUS_UUID = UUID.fromString("c1d5a7de-6b1f-4c39-8f0a-2e94b7d3a651");
    private static final int REFRESH_INTERVAL = 10;
    private static final int VISUAL_INTERVAL = 3;
    private static final int REGEN_DELAY = 30;
    private static final int HEALTH_INTERVAL = 40;
    private static final int MAX_ARMOR = 20;
    private static final float MIN_HEALTH = 2.0F;

    private static final Map<UUID, Set<LivingEntity>> MARKS = new HashMap<>();
    private static final Set<LivingEntity> STRIKING = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<LivingEntity, Long> LAST_REFLECT = new WeakHashMap<>();

    private double range = 8.0D;
    private double leashRange = 24.0D;
    private float reduction = 0.7F;
    private float reductionPerArmor = 0.025F;
    private float transfer = 0.714F;
    private float maxStolenPerTarget = 8.0F;
    private float maxBonus = 8.0F;
    private float staminaPerSecond = 1.5F;
    private float enduranceMultiplier = 0.5F;
    private float healthPerSecond = 0.5F;
    private int holdTicks = 10;
    private int reflectInterval = 8;
    private float staminaPerHealth = 0.05F;

    public DevotionSkill(SkillBuilder<? extends PassiveSkill> builder) {
        super(builder);
    }

    @Override
    public void setParams(CompoundTag p) {
        super.setParams(p);
        range = readFloat(p, "range", 8.0F);
        leashRange = readFloat(p, "leash_range", 24.0F);
        staminaPerHealth = readFloat(p, "stamina_per_health", 0.05F);
        reduction = readFloat(p, "reduction", 0.7F);
        reductionPerArmor = readFloat(p, "reduction_per_armor", 0.025F);
        transfer = readFloat(p, "transfer", 0.714F);
        maxStolenPerTarget = readFloat(p, "max_stolen_per_target", 8.0F);
        maxBonus = readFloat(p, "max_bonus", 8.0F);
        staminaPerSecond = readFloat(p, "stamina_per_second", 1.5F);
        enduranceMultiplier = readFloat(p, "endurance_multiplier", 0.5F);
        healthPerSecond = readFloat(p, "health_per_second", 0.5F);
        holdTicks = Math.max(1, (int) readFloat(p, "hold_ticks", 10.0F));
        reflectInterval = (int) readFloat(p, "reflect_interval_ticks", 8.0F);
    }

    private static float readFloat(CompoundTag tag, String key, float fallback) {
        return tag.contains(key) ? Math.max(0.0F, tag.getFloat(key)) : fallback;
    }

    public int getHoldTicks() {
        return holdTicks;
    }

    public static SkillContainer find(Player player) {
        PlayerPatch<?> patch = EpicFightCapabilities.getEntityPatch(player, PlayerPatch.class);
        if (patch == null) return null;
        SkillContainer container = patch.getSkill(DawnDaySkills.DEVOTION);
        return container != null && container.getSkill() instanceof DevotionSkill ? container : null;
    }

    private static int marks(SkillContainer container) {
        return container.getDataManager().getDataValue(DawnDaySkillDataKeys.DEVOTION_MARKS.get());
    }

    private static float bonus(SkillContainer container) {
        return container.getDataManager().getDataValue(DawnDaySkillDataKeys.DEVOTION_BONUS.get());
    }

    public static boolean canToggle(SkillContainer container) {
        Player player = container.getExecutor().getOriginal();
        return container.getExecutor().isEpicFightMode() && player.isAlive() && !player.isSpectator()
                && (marks(container) > 0 || container.getStack() > 0);
    }

    static Player markedBy(LivingEntity entity) {
        for (Map.Entry<UUID, Set<LivingEntity>> entry : MARKS.entrySet()) {
            if (entry.getValue().contains(entity)) return entity.level().getPlayerByUUID(entry.getKey());
        }
        return null;
    }

    private static boolean isStriking(LivingEntity target) {
        LivingEntityPatch<?> patch = EpicFightCapabilities.getEntityPatch(target, LivingEntityPatch.class);
        if (patch == null || patch.getEntityState().getLevel() < 2) return false;

        AnimationPlayer animationPlayer = patch.getAnimator().getPlayerFor(null);
        return animationPlayer != null && animationPlayer.getRealAnimation().get() instanceof AttackAnimation;
    }

    private void watchAttacks(Set<LivingEntity> targets, ServerPlayer owner) {
        for (LivingEntity target : targets) {
            if (!isStriking(target)) {
                STRIKING.remove(target);
            } else if (STRIKING.add(target)) {
                reflect(target, owner);
            }
        }
    }

    void reflect(LivingEntity attacker, Player owner) {
        long time = attacker.level().getGameTime();
        Long last = LAST_REFLECT.get(attacker);
        if (last != null && time - last < reflectInterval) return;

        float damage = attackOf(attacker) * reductionFor(attacker) * (1.0F - transfer);
        if (damage <= 0.0F || !attacker.isAlive()) return;
        LAST_REFLECT.put(attacker, time);

        int invulnerable = attacker.invulnerableTime;
        attacker.invulnerableTime = 0;
        attacker.setLastHurtByPlayer(owner);
        attacker.hurt(attacker.damageSources().wither(), damage);
        attacker.invulnerableTime = invulnerable;

        attacker.level().playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(),
                SoundEvents.WITHER_HURT, attacker.getSoundSource(), 0.4F, 1.3F);
        if (attacker.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SMOKE, attacker.getX(), attacker.getY(0.5D), attacker.getZ(),
                    15, attacker.getBbWidth() * 0.4D, attacker.getBbHeight() * 0.3D, attacker.getBbWidth() * 0.4D, 0.02D);
        }
    }

    private static float attackOf(LivingEntity target) {
        return target.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE)
                ? (float) target.getAttributeValue(Attributes.ATTACK_DAMAGE) : 0.0F;
    }

    float reductionFor(LivingEntity target) {
        int armor = Math.min(MAX_ARMOR, target.getArmorValue());
        float percent = Mth.clamp(reduction - armor * reductionPerArmor, 0.0F, 1.0F);
        float attack = attackOf(target);
        return attack > 0.0F ? Math.min(percent, maxStolenPerTarget / attack) : percent;
    }

    private static boolean isAlly(ServerPlayer player, LivingEntity target) {
        if (player.isAlliedTo(target)) return true;
        return target instanceof OwnableEntity pet && pet.getOwner() != null
                && (pet.getOwner() == player || player.isAlliedTo(pet.getOwner()));
    }

    private static boolean isEnemy(ServerPlayer player, LivingEntity target) {
        if (target == player || !target.isAlive() || isAlly(player, target)) return false;
        if (target instanceof Player other) {
            return !other.isCreative() && !other.isSpectator() && player.canHarmPlayer(other);
        }
        return target instanceof Enemy
                || target instanceof Mob mob && mob.getTarget() == player
                || target.getLastHurtByMob() == player;
    }

    public void toggle(SkillContainer container, ServerPlayer player) {
        if (!canToggle(container)) return;
        if (MARKS.containsKey(player.getUUID())) {
            end(container, player);
            return;
        }

        PlayerPatch<?> patch = container.getExecutor();
        if (patch.getEntityState().hurt()) return;
        if (!player.isCreative() && patch.getStamina() < staminaPerSecond && !canPayHealth(patch, player)) {
            message(player, "no_stamina");
            return;
        }

        Set<LivingEntity> targets = new HashSet<>(player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(range),
                target -> player.distanceToSqr(target) <= range * range
                        && isEnemy(player, target) && player.hasLineOfSight(target)));
        if (targets.isEmpty()) {
            message(player, "no_target");
            return;
        }

        MARKS.put(player.getUUID(), targets);
        refresh(container, player, targets);
        DevotionVisualPacket.send(player, targets);
        sound(player, DawnDaySounds.CURSED1.get(), 0.6F);
    }

    private static boolean hasSkill(PlayerPatch<?> patch, Skill skill) {
        return skill != null && patch.getSkill(skill) != null;
    }

    private float healthCost() {
        return healthPerSecond * HEALTH_INTERVAL / 20.0F;
    }

    private boolean canPayHealth(PlayerPatch<?> patch, ServerPlayer player) {
        return hasSkill(patch, EpicFightSkills.FORBIDDEN_STRENGTH)
                && player.getHealth() - healthCost() >= MIN_HEALTH;
    }

    private boolean payUpkeep(PlayerPatch<?> patch, ServerPlayer player) {
        patch.setStaminaRegenAwaitTicks(REGEN_DELAY);

        float stamina = patch.getStamina();
        if (stamina > 0.0F) {
            float cost = staminaPerSecond / 20.0F;
            if (player.hasEffect(DawnDayEffects.ENDURANCE.get())) cost *= enduranceMultiplier;
            patch.setStamina(stamina - cost);
            return stamina > cost || canPayHealth(patch, player);
        }

        if (!canPayHealth(patch, player)) return false;
        return player.tickCount % HEALTH_INTERVAL != 0
                || patch.consumeForSkill(this, Resource.STAMINA, healthCost());
    }

    void rewardKill(SkillContainer container, ServerPlayer player, LivingEntity target, DamageSource source) {
        Set<LivingEntity> targets = MARKS.get(player.getUUID());
        if (targets == null) return;

        PlayerPatch<?> patch = container.getExecutor();
        if (targets.contains(target)) {
            patch.setStamina(patch.getStamina() + target.getMaxHealth() * staminaPerHealth);
        }

        if (hasSkill(patch, EpicFightSkills.DEATH_HARVEST) && !source.is(EpicFightDamageTypeTags.WEAPON_INNATE)) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.WITHER_AMBIENT, SoundSource.PLAYERS, 0.3F, 1.25F);
            player.level().addFreshEntity(new DeathHarvestOrb(player, target.getX(), target.getY(0.5D), target.getZ(),
                    (int) player.getAttributeValue(Attributes.ATTACK_DAMAGE)));
        }
    }

    void end(SkillContainer container, ServerPlayer player) {
        if (MARKS.remove(player.getUUID()) == null) return;

        var attack = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null) attack.removeModifier(BONUS_UUID);

        if (player.connection == null) return;
        var data = container.getDataManager();
        data.setDataSync(DawnDaySkillDataKeys.DEVOTION_MARKS.get(), 0);
        data.setDataSync(DawnDaySkillDataKeys.DEVOTION_BONUS.get(), 0.0F);
        Skill.setSkillStackSynchronize(container, 0);
        sound(player, SoundEvents.BEACON_DEACTIVATE, 0.6F);
    }

    private void refresh(SkillContainer container, ServerPlayer player, Set<LivingEntity> targets) {
        float sum = 0.0F;
        for (LivingEntity target : targets) {
            sum += attackOf(target) * reductionFor(target) * transfer;
        }
        float bonus = Math.min(maxBonus, sum);

        var data = container.getDataManager();
        if (marks(container) != targets.size()) {
            data.setDataSync(DawnDaySkillDataKeys.DEVOTION_MARKS.get(), targets.size());
        }

        var attack = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack == null) return;
        AttributeModifier current = attack.getModifier(BONUS_UUID);
        if (current != null && Math.abs(current.getAmount() - bonus) < 0.01D) return;

        attack.removeModifier(BONUS_UUID);
        attack.addTransientModifier(new AttributeModifier(BONUS_UUID, "Devotion bonus", bonus,
                AttributeModifier.Operation.ADDITION));
        data.setDataSync(DawnDaySkillDataKeys.DEVOTION_BONUS.get(), bonus);
    }

    @Override
    public void updateContainer(SkillContainer container) {
        super.updateContainer(container);

        if (!(container.getExecutor().getOriginal() instanceof ServerPlayer player)) return;
        Set<LivingEntity> targets = MARKS.get(player.getUUID());
        if (targets == null) return;

        boolean changed = targets.removeIf(target -> !target.isAlive() || target.isRemoved()
                || target.level() != player.level()
                || target.distanceToSqr(player) > leashRange * leashRange);

        PlayerPatch<?> patch = container.getExecutor();
        boolean paid = player.isCreative() || payUpkeep(patch, player);

        if (targets.isEmpty() || !paid) {
            end(container, player);
            return;
        }

        watchAttacks(targets, player);
        if (changed || player.tickCount % REFRESH_INTERVAL == 0) refresh(container, player, targets);
        if (player.tickCount % VISUAL_INTERVAL == 0) DevotionVisualPacket.send(player, targets);
    }

    @Override
    public void onRemoved(SkillContainer container) {
        if (container.getExecutor().getOriginal() instanceof ServerPlayer player) end(container, player);
        super.onRemoved(container);
    }

    private static void message(ServerPlayer player, String key) {
        player.displayClientMessage(
                Component.translatable("message.epicfight_dd.devotion." + key).withStyle(ChatFormatting.GRAY), true);
    }

    private static void sound(ServerPlayer player, SoundEvent sound, float pitch) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, 1.0F, pitch);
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
        int marks = marks(container);
        boolean onCooldown = marks <= 0 && container.getStack() <= 0;
        int ix = (int) x;
        int iy = (int) y;

        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(0, gui.getSlidingProgression(), 0);

        if (onCooldown) RenderSystem.setShaderColor(0.45F, 0.45F, 0.45F, 1.0F);
        graphics.blit(getSkillTexture(), ix, iy, 24, 24, 0, 0, 1, 1, 1, 1);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        if (marks > 0) {
            text(gui, graphics, "x" + marks, ix, iy + 3, 0xC0C0C0);
            text(gui, graphics, String.format("+%.1f", bonus(container)), ix, iy + 15, 0xFF6060);
        } else if (onCooldown) {
            text(gui, graphics, String.valueOf((int) Math.ceil(container.getNeededResource())), ix, iy + 15, 0xFFFFFF);
        }

        float hold = DevotionClient.holdProgress(holdTicks);
        if (hold > 0.0F) {
            graphics.fill(ix, iy + 22, ix + 24, iy + 24, 0x80000000);
            graphics.fill(ix, iy + 22, ix + Math.round(24 * hold), iy + 24, 0xFFB03030);
        }
        pose.popPose();
    }

    @OnlyIn(Dist.CLIENT)
    private static void text(BattleModeGui gui, GuiGraphics graphics, String text, int x, int y, int color) {
        graphics.drawString(gui.getFont(), text, x + (24 - gui.getFont().width(text)) / 2, y, color, true);
    }
}