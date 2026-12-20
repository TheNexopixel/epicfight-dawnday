package net.dawn_day.skill.weapon_passive;

import yesman.epicfight.api.event.EntityEventListener;
import yesman.epicfight.api.event.EpicFightEventHooks;

import java.util.UUID;

import net.dawn_day.effect.DawnDayEffects;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.core.registries.BuiltInRegistries;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.passive.PassiveSkill;

public final class CrumblingStrikeSkill extends PassiveSkill {
    private static final UUID DEAL_UUID = UUID.fromString("c3a85e19-4d72-4b06-9f1e-27d6b8a05c43");

    private float baseChance = 0.05F;
    private float chancePerSweeping = 0.025F;
    private int maxSweepingLevels = 4;
    private int durationTicks = 100;
    private int extensionTicks = 100;
    private int maxDurationTicks = 0;
    private int particleCount = 12;
    private double particleSpeed = 0.08D;

    public CrumblingStrikeSkill(SkillBuilder<?> builder) {
        super(builder);
    }

    @Override
    public void loadDatapackParameters(CompoundTag p) {
        super.loadDatapackParameters(p);
        this.baseChance = p.contains("base_chance") ? p.getFloat("base_chance") : 0.05F;
        this.chancePerSweeping = p.contains("chance_per_sweeping") ? p.getFloat("chance_per_sweeping") : 0.025F;
        this.maxSweepingLevels = p.contains("max_sweeping_levels") ? p.getInt("max_sweeping_levels") : 4;
        this.durationTicks = p.contains("duration_ticks") ? p.getInt("duration_ticks") : 100;
        this.extensionTicks = p.contains("extension_ticks") ? p.getInt("extension_ticks") : 100;
        this.maxDurationTicks = p.contains("max_duration_ticks") ? p.getInt("max_duration_ticks") : 0;
        this.particleCount = p.contains("particle_count") ? p.getInt("particle_count") : 12;
        this.particleSpeed = p.contains("particle_speed") ? p.getDouble("particle_speed") : 0.08D;
    }

    private float chance(ServerPlayer player) {
        int level = net.dawn_day.util.EnchantUtil.level(Enchantments.SWEEPING_EDGE, player.getMainHandItem());
        return this.baseChance + this.chancePerSweeping * Math.min(level, this.maxSweepingLevels);
    }


    private void spawnScrap(LivingEntity target) {
        if (!(target.level() instanceof ServerLevel level)) return;

        level.sendParticles(ParticleTypes.WAX_ON,
                target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                this.particleCount, target.getBbWidth() * 0.4D, target.getBbHeight() * 0.3D,
                target.getBbWidth() * 0.4D, this.particleSpeed);
    }

    @Override
    public void onInitiate(SkillContainer container, EntityEventListener eventListener) {
        super.onInitiate(container, eventListener);

        eventListener.registerEvent(EpicFightEventHooks.Entity.DELIVER_DAMAGE_POST, event -> {
                    if (!(container.getExecutor().getOriginal() instanceof ServerPlayer player)) return;

                    LivingEntity target = event.getTarget();
                    if (target == player || !target.isAlive()) return;

                    net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect = DawnDayEffects.CRUMBLING;
                    MobEffectInstance current = target.getEffect(effect);

                    if (current != null) {
                        int duration = current.getDuration() + this.extensionTicks;
                        if (this.maxDurationTicks > 0) duration = Math.min(duration, this.maxDurationTicks);

                        target.addEffect(new MobEffectInstance(effect, duration, current.getAmplifier(),
                                current.isAmbient(), current.isVisible(), current.showIcon()), player);
                        return;
                    }

                    if (player.getRandom().nextFloat() < this.chance(player)) {
                        target.addEffect(new MobEffectInstance(effect, this.durationTicks, 0, false, true, true), player);
                        this.spawnScrap(target);
                    }
                }
                , this);
    }

    @Override
    public void onRemoved(SkillContainer container) {
        super.onRemoved(container);
    }
}