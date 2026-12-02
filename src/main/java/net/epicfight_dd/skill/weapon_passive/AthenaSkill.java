package net.epicfight_dd.skill.weapon_passive;

import java.util.UUID;

import net.epicfight_dd.EpicFightDawnDay;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.passive.PassiveSkill;
import yesman.epicfight.world.entity.eventlistener.PlayerEventListener;

@Mod.EventBusSubscriber(modid = EpicFightDawnDay.MODID)
public final class AthenaSkill extends PassiveSkill {
    private static final UUID DEAL_UUID = UUID.fromString("8e4c2a71-3b95-4d06-a1f8-6c0d9b5e2a37");

    private static final class Params {
        static volatile ResourceLocation effectId = ResourceLocation.fromNamespaceAndPath("epicfight_dd", "bruising");
        static volatile float baseChance = 0.15F;
        static volatile float chancePerSweeping = 0.10F;
        static volatile int maxSweepingLevels = 4;
        static volatile int maxAmplifier = 2;
        static volatile int durationTicks = 200;
        static volatile int maxDurationTicks = 0;
        static volatile float damageBonusPerLevel = 0.10F;
    }

    public AthenaSkill(SkillBuilder<? extends PassiveSkill> builder) {
        super(builder);
    }

    @Override
    public void setParams(CompoundTag p) {
        super.setParams(p);
        if (p.contains("effect_id")) {
            ResourceLocation id = ResourceLocation.tryParse(p.getString("effect_id"));
            if (id != null) Params.effectId = id;
        }
        Params.baseChance = p.contains("base_chance") ? p.getFloat("base_chance") : 0.15F;
        Params.chancePerSweeping = p.contains("chance_per_sweeping") ? p.getFloat("chance_per_sweeping") : 0.10F;
        Params.maxSweepingLevels = p.contains("max_sweeping_levels") ? p.getInt("max_sweeping_levels") : 4;
        Params.maxAmplifier = p.contains("max_amplifier") ? p.getInt("max_amplifier") : 2;
        Params.durationTicks = p.contains("duration_ticks") ? p.getInt("duration_ticks") : 200;
        Params.maxDurationTicks = p.contains("max_duration_ticks") ? p.getInt("max_duration_ticks") : 0;
        Params.damageBonusPerLevel = p.contains("damage_bonus_per_level") ? p.getFloat("damage_bonus_per_level") : 0.10F;
    }

    private static MobEffect effect() {
        return ForgeRegistries.MOB_EFFECTS.getValue(Params.effectId);
    }

    private static float chance(ServerPlayer player) {
        int level = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SWEEPING_EDGE, player.getMainHandItem());
        return Params.baseChance + Params.chancePerSweeping * Math.min(level, Params.maxSweepingLevels);
    }

    @Override
    public void onInitiate(SkillContainer container) {
        super.onInitiate(container);

        container.getExecutor().getEventListener().addEventListener(
                PlayerEventListener.EventType.DEAL_DAMAGE_EVENT_DAMAGE,
                DEAL_UUID,
                event -> {
                    if (!(container.getExecutor().getOriginal() instanceof ServerPlayer player)) return;

                    LivingEntity target = event.getTarget();
                    MobEffect effect = effect();
                    if (effect == null || target == player || !target.isAlive()) return;
                    if (player.getRandom().nextFloat() >= chance(player)) return;

                    MobEffectInstance current = target.getEffect(effect);
                    int amplifier = current == null ? 0 : Math.min(Params.maxAmplifier, current.getAmplifier() + 1);
                    int duration = (current == null ? 0 : current.getDuration()) + Params.durationTicks;
                    if (Params.maxDurationTicks > 0) duration = Math.min(duration, Params.maxDurationTicks);

                    target.addEffect(new MobEffectInstance(effect, duration, amplifier, false, true, true), player);
                });
    }

    @Override
    public void onRemoved(SkillContainer container) {
        container.getExecutor().getEventListener().removeListener(
                PlayerEventListener.EventType.DEAL_DAMAGE_EVENT_DAMAGE, DEAL_UUID);
        super.onRemoved(container);
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onLivingHurt(LivingHurtEvent event) {
        MobEffect effect = effect();
        if (effect == null) return;

        MobEffectInstance crippled = event.getEntity().getEffect(effect);
        if (crippled == null) return;

        float bonus = Params.damageBonusPerLevel * (crippled.getAmplifier() + 1);
        event.setAmount(event.getAmount() * (1.0F + bonus));
    }
}