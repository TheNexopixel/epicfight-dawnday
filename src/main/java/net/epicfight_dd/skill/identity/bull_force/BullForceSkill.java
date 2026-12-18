package net.epicfight_dd.skill.identity.bull_force;

import com.mojang.blaze3d.systems.RenderSystem;
import net.epicfight_dd.compat.ExecutionCheck;
import net.epicfight_dd.skill.DawnDaySkills;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.Tags;
import yesman.epicfight.api.animation.AnimationManager.AnimationAccessor;
import yesman.epicfight.api.animation.types.EntityState;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.utils.LevelUtil;
import yesman.epicfight.client.gui.BattleModeGui;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.gameasset.EpicFightSounds;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.SkillSlots;
import yesman.epicfight.skill.passive.PassiveSkill;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.damagesource.EpicFightDamageSource;
import yesman.epicfight.world.damagesource.EpicFightDamageSources;
import yesman.epicfight.world.damagesource.StunType;

import java.util.List;

public final class BullForceSkill extends PassiveSkill {
    private static final int MAX_BLAST_LEVELS = 16;
    private static final int REGEN_DELAY = 30;
    private static final double HEIGHT = 2.5D;

    private float staminaCost = 6.0F;
    private float breakCooldown = 20.0F;
    private float radius = 5.0F;
    private float bonusRadius = 2.0F;
    private int strongLevels = 12;
    private float neutralizeRange = 2.5F;
    private float bossHealth = 150.0F;
    private float executionWindow = 0.5F;
    private float neutralizePush = 0.15F;
    private float explosionResistance = 0.5F;
    private static final double SLIDE_SCALE = 0.75D;
    private int holdTicks = 10;
    private float damage = 3.0F;
    private float strongDamage = 8.0F;
    private float attackScale = 0.2F;
    private float strongAttackScale = 0.6F;
    private float push = 1.5F;
    private float strongPush = 0.6F;

    public BullForceSkill(SkillBuilder<? extends PassiveSkill> builder) {
        super(builder);
    }

    private static AnimationAccessor<? extends StaticAnimation> animation() {
        return Animations.EVERLASTING_ALLEGIANCE_CATCH;
    }

    @Override
    public void setParams(CompoundTag p) {
        super.setParams(p);
        staminaCost = readFloat(p, "stamina_cost", 6.0F);
        breakCooldown = readFloat(p, "break_cooldown", 20.0F);
        radius = readFloat(p, "radius", 5.0F);
        executionWindow = readFloat(p, "execution_window", 0.5F);
        bonusRadius = readFloat(p, "bonus_radius", 2.0F);
        attackScale = readFloat(p, "attack_scale", 0.3F);
        strongLevels = (int) readFloat(p, "strong_levels", 12.0F);
        neutralizeRange = readFloat(p, "neutralize_range", 2.5F);
        bossHealth = readFloat(p, "boss_health", 150.0F);
        explosionResistance = Math.min(1.0F, readFloat(p, "explosion_resistance", 0.5F));
        holdTicks = Math.max(1, (int) readFloat(p, "hold_ticks", 10.0F));
        damage = readFloat(p, "damage", 3.0F);
        strongDamage = readFloat(p, "strong_damage", 8.0F);
        attackScale = readFloat(p, "attack_scale", 0.2F);
        strongAttackScale = readFloat(p, "strong_attack_scale", 0.6F);
        push = readFloat(p, "push", 1.5F);
        strongPush = readFloat(p, "strong_push", 0.6F);
    }

    private static float readFloat(CompoundTag tag, String key, float fallback) {
        return tag.contains(key) ? Math.max(0.0F, tag.getFloat(key)) : fallback;
    }

    public int getHoldTicks() {
        return holdTicks;
    }

    public float getExplosionResistance() {
        return explosionResistance;
    }

    public static SkillContainer find(Player player) {
        PlayerPatch<?> patch = EpicFightCapabilities.getEntityPatch(player, PlayerPatch.class);
        if (patch == null) return null;
        SkillContainer container = patch.getSkill(DawnDaySkills.BULL_FORCE);
        return container != null && container.getSkill() instanceof BullForceSkill ? container : null;
    }

    public static boolean isStunned(PlayerPatch<?> patch) {
        EntityState state = patch.getEntityState();
        return state.hurt() || state.knockDown();
    }

    public static boolean canBreakExecution(SkillContainer container) {
        return container.getSkill() instanceof BullForceSkill skill
                && ExecutionCheck.canBreak(container.getExecutor(), skill.executionWindow);
    }

    public static boolean canUse(SkillContainer container) {
        PlayerPatch<?> patch = container.getExecutor();
        Player player = patch.getOriginal();
        if (!patch.isEpicFightMode() || !player.isAlive() || player.isSpectator() || container.getStack() <= 0) {
            return false;
        }
        if (ExecutionCheck.isExecuting(player)) return canBreakExecution(container);

        SkillContainer guard = patch.getSkill(SkillSlots.GUARD);
        return isStunned(patch) || patch.getEntityState().canUseSkill() || guard != null && guard.isActivated();
    }

    private static int blastLevels(Player player) {
        int levels = 0;
        for (ItemStack stack : player.getArmorSlots()) {
            levels += EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLAST_PROTECTION, stack);
        }
        return Math.min(MAX_BLAST_LEVELS, levels);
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

    private static double distance(Player player, LivingEntity target) {
        double x = target.getX() - player.getX();
        double z = target.getZ() - player.getZ();
        return Math.max(0.0D, Math.sqrt(x * x + z * z) - target.getBbWidth() * 0.5D);
    }

    private boolean isBoss(LivingEntity target) {
        return target.getType().is(Tags.EntityTypes.BOSSES) || target.getMaxHealth() >= bossHealth;
    }

    public void use(SkillContainer container, ServerPlayer player) {
        if (!canUse(container)) return;

        PlayerPatch<?> patch = container.getExecutor();
        boolean executed = canBreakExecution(container);
        boolean breaking = executed || isStunned(patch);
        if (!payStamina(patch, player, breaking)) {
            player.displayClientMessage(Component.translatable("message.epicfight_dd.bull_force.no_stamina")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }

        Skill.setSkillMaxResourceSynchronize(container, breaking ? breakCooldown : consumption);
        Skill.setSkillStackSynchronize(container, 0);
        LivingEntity executor = executed ? ExecutionCheck.interrupt(player) : null;
        patch.playAnimationSynchronized(animation(), 0.0F);
        shockwave(player, executor);
    }

    private boolean payStamina(PlayerPatch<?> patch, ServerPlayer player, boolean breaking) {
        if (player.isCreative()) return true;
        if (breaking) {
            patch.setStamina(Math.max(0.0F, patch.getStamina() - staminaCost));
        } else if (!patch.consumeForSkill(this, Resource.STAMINA, staminaCost)) {
            return false;
        }
        patch.setStaminaRegenAwaitTicks(REGEN_DELAY);
        return true;
    }

    private void shockwave(ServerPlayer player, LivingEntity executor) {
        int levels = blastLevels(player);
        boolean strong = levels >= strongLevels;
        float power = levels / (float) MAX_BLAST_LEVELS;
        float range = radius + bonusRadius * power;
        float strength = Mth.lerp(power, push, strongPush);
        float amount = Mth.lerp(power, damage, strongDamage) + Mth.lerp(power, attackScale, strongAttackScale)
                * (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);

        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(range + 2.0D, HEIGHT, range + 2.0D),
                target -> target == executor || isEnemy(player, target) && distance(player, target) <= range
                        && player.hasLineOfSight(target));
        for (LivingEntity target : targets) {
            hit(player, target, amount, strength, strong);
        }

        LevelUtil.circleSlamFracture(player, player.level(), player.position().subtract(0.0D, 1.0D, 0.0D),
                range * (strong ? 0.9D : 0.6D), true, false, false);
        BullForceVisualPacket.send(player, range, strong);
        sound(player, EpicFightSounds.SLAM_HEAVY.get(), 1.0F, strong ? 0.6F : 0.75F);
        sound(player, SoundEvents.GENERIC_EXPLODE, strong ? 1.2F : 0.8F, strong ? 0.5F : 0.6F);
        if (strong) sound(player, SoundEvents.LIGHTNING_BOLT_IMPACT, 1.0F, 0.6F);
    }

    private static void sound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, volume, pitch);
    }

    private void hit(ServerPlayer player, LivingEntity target, float amount, float strength, boolean strong) {
        StunType stun = StunType.LONG;
        if (strong && !(target instanceof Player) && !isBoss(target)) {
            boolean near = distance(player, target) <= neutralizeRange;
            stun = near ? StunType.NEUTRALIZE : StunType.KNOCKDOWN;
            if (near) strength = neutralizePush;
        }

        EpicFightDamageSource source = EpicFightDamageSources.shockwave(player)
                .setStunType(stun)
                .setInitialPosition(player.position());
        target.invulnerableTime = 0;
        if (target.hurt(source, amount)) pushAway(player, target, strength);
    }

    private static void pushAway(ServerPlayer player, LivingEntity target, float strength) {
        double scale = strength * (1.0D - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        if (scale <= 0.0D) return;

        Vec3 direction = target.position().subtract(player.position()).multiply(1.0D, 0.0D, 1.0D);
        if (direction.lengthSqr() < 1.0E-4D) direction = Vec3.directionFromRotation(0.0F, player.getYRot());
        Vec3 motion = direction.normalize().scale(scale);
        double lift = Math.min(0.4D, scale * 0.3D);

        if (!(target instanceof Player) && EpicFightCapabilities.getEntityPatch(target, LivingEntityPatch.class) != null) {
            target.setDeltaMovement(0.0D, lift, 0.0D);
            BullForcePush.start(target, motion.scale(SLIDE_SCALE));
        } else {
            target.setDeltaMovement(motion.x, lift, motion.z);
        }
        target.hasImpulse = true;
        target.hurtMarked = true;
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
        boolean onCooldown = container.getStack() <= 0;
        int ix = (int) x;
        int iy = (int) y;

        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(0, gui.getSlidingProgression(), 0);

        if (onCooldown) RenderSystem.setShaderColor(0.45F, 0.45F, 0.45F, 1.0F);
        graphics.blit(getSkillTexture(), ix, iy, 24, 24, 0, 0, 1, 1, 1, 1);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        if (onCooldown) {
            String text = String.valueOf((int) Math.ceil(container.getNeededResource()));
            graphics.drawString(gui.getFont(), text, ix + (24 - gui.getFont().width(text)) / 2, iy + 8, 0xFFFFFF, true);
        } else if (blastLevels(container.getExecutor().getOriginal()) >= strongLevels) {
            graphics.renderOutline(ix - 1, iy - 1, 26, 26, 0xFFFF8C1A);
        }

        float hold = BullForceClient.holdProgress(holdTicks);
        if (hold > 0.0F) {
            graphics.fill(ix, iy + 22, ix + 24, iy + 24, 0x80000000);
            graphics.fill(ix, iy + 22, ix + Math.round(24 * hold), iy + 24, 0xFFFF8C1A);
        }
        pose.popPose();
    }
}