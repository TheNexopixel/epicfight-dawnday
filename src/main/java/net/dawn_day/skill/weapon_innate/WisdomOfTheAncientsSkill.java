package net.dawn_day.skill.weapon_innate;

import yesman.epicfight.api.event.EntityEventListener;
import yesman.epicfight.api.event.EpicFightEventHooks;

import com.mojang.blaze3d.systems.RenderSystem;
import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.skill.CustomCooldownSkill;
import net.dawn_day.skill.DawnDaySkillDataKeys;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.core.registries.BuiltInRegistries;
import yesman.epicfight.api.utils.math.ValueModifier;
import yesman.epicfight.client.gui.BattleModeGui;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.weaponinnate.WeaponInnateSkill;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class WisdomOfTheAncientsSkill extends WeaponInnateSkill implements CustomCooldownSkill {
    private static final String COOLDOWN_UNTIL = "epicfight_dd.wisdom.cooldown_until";
    private static final UUID CONSUME_EVENT_UUID = UUID.fromString("4c9e2b60-7a13-4d85-b2f1-9e6a0d3c5b74");
    private static final UUID REDUCTION_UUID = UUID.fromString("a17d5c38-2e94-4b60-8f13-d6c0e9b25a71");
    private static final Map<UUID, SkillContainer> CONTAINERS = new ConcurrentHashMap<>();
    private static final Map<UUID, Wave> WAVES = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> MARKED = new ConcurrentHashMap<>();

    private static final class Wave {
        final double x;
        final double y;
        final double z;
        final boolean expanding;
        int tick;

        Wave(double x, double y, double z, boolean expanding) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.expanding = expanding;
        }
    }

    private static final class Params {
        static volatile ResourceLocation crippleEffectId =
                ResourceLocation.fromNamespaceAndPath("epicfight_dd", "bruising");
        static volatile int durationTicks = 600;
        static volatile int cooldownTicks = 2400;
        static volatile double radius = 16.0D;
        static volatile int refreshInterval = 10;
        static volatile int glowTicks = 30;
        static volatile float glowingBonus = 0.30F;
        static volatile float crippledBonus = 0.60F;
        static volatile int waveTicks = 20;
        static volatile int waveParticlesPerTick = 30;
        static volatile float damageReduction = 0.50F;
        static volatile int auraInterval = 2;
        static volatile int auraParticles = 4;
        static volatile double auraRadius = 0.9D;
    }

    private static final int TEXT_OFFSET_X = 12;
    private static final int TEXT_OFFSET_Y = 15;

    public WisdomOfTheAncientsSkill(WeaponInnateSkill.Builder<?> builder) {
        super(builder);
    }

    @Override
    public void loadDatapackParameters(CompoundTag p) {
        super.loadDatapackParameters(p);
        if (p.contains("cripple_effect_id")) {
            ResourceLocation id = ResourceLocation.tryParse(p.getString("cripple_effect_id"));
            if (id != null) Params.crippleEffectId = id;
        }
        Params.durationTicks = p.contains("duration_ticks") ? p.getInt("duration_ticks") : 600;
        Params.cooldownTicks = p.contains("cooldown_ticks") ? p.getInt("cooldown_ticks") : 2400;
        Params.radius = p.contains("radius") ? p.getDouble("radius") : 16.0D;
        Params.refreshInterval = Math.max(1, p.contains("refresh_interval") ? p.getInt("refresh_interval") : 10);
        Params.glowTicks = p.contains("glow_ticks") ? p.getInt("glow_ticks") : 30;
        Params.glowingBonus = p.contains("glowing_bonus") ? p.getFloat("glowing_bonus") : 0.30F;
        Params.crippledBonus = p.contains("crippled_bonus") ? p.getFloat("crippled_bonus") : 0.60F;
        Params.waveTicks = Math.max(1, p.contains("wave_ticks") ? p.getInt("wave_ticks") : 20);
        Params.waveParticlesPerTick = p.contains("wave_particles_per_tick") ? p.getInt("wave_particles_per_tick") : 30;
    }

    private static int remaining(SkillContainer container) {
        Integer value = container.getDataManager().getDataValue(DawnDaySkillDataKeys.WISDOM_TICKS);
        return value == null ? 0 : value;
    }

    private static int cooldown(SkillContainer container) {
        Integer value = container.getDataManager().getDataValue(DawnDaySkillDataKeys.WISDOM_COOLDOWN);
        return value == null ? 0 : value;
    }

    private static void storeTimer(SkillContainer container, int value, boolean sync) {
        if (sync) {
            container.getDataManager().setDataSync(DawnDaySkillDataKeys.WISDOM_TICKS, value);
        } else {
            container.getDataManager().setData(DawnDaySkillDataKeys.WISDOM_TICKS, value);
        }
    }

    private static void storeCooldown(SkillContainer container, int value, boolean sync) {
        if (sync) {
            container.getDataManager().setDataSync(DawnDaySkillDataKeys.WISDOM_COOLDOWN, value);
        } else {
            container.getDataManager().setData(DawnDaySkillDataKeys.WISDOM_COOLDOWN, value);
        }
    }

    private static int remainingCooldown(ServerPlayer player) {
        long left = player.getPersistentData().getLong(COOLDOWN_UNTIL) - player.level().getGameTime();
        return (int) Math.max(0L, left);
    }

    private static void writeCooldown(ServerPlayer player) {
        player.getPersistentData().putLong(COOLDOWN_UNTIL, player.level().getGameTime() + Params.cooldownTicks);
    }

    private static net.minecraft.core.Holder<MobEffect> crippleEffect() {
        return BuiltInRegistries.MOB_EFFECT.getHolder(Params.crippleEffectId).orElse(null);
    }

    @Override
    public void onInitiate(SkillContainer container, EntityEventListener eventListener) {
        super.onInitiate(container, eventListener);

        eventListener.registerEvent(EpicFightEventHooks.Player.CONSUME_SKILL, event -> {
                    if (event.getSkill() == this) {
                        event.setResourceType(Skill.Resource.NONE);
                    }
                }, this);
        eventListener.registerEvent(EpicFightEventHooks.Entity.TAKE_DAMAGE_PRE, event -> {
                    if (remaining(container) > 0) {
                        event.attachValueModifier(ValueModifier.multiplier(1.0F - Params.damageReduction));
                    }
                }, this);

        if (container.getExecutor().getOriginal() instanceof ServerPlayer player) {
            CONTAINERS.put(player.getUUID(), container);
            storeTimer(container, 0, false);
            storeCooldown(container, remainingCooldown(player), false);
        }
    }

    @Override
    public void onRemoved(SkillContainer container) {

        if (container.getExecutor().getOriginal() instanceof ServerPlayer player) {
            if (remaining(container) > 0) {
                writeCooldown(player);
            }
            CONTAINERS.remove(player.getUUID());
            WAVES.remove(player.getUUID());
            storeTimer(container, 0, player.connection != null);
        }
        super.onRemoved(container);
    }
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        SkillContainer container = CONTAINERS.remove(player.getUUID());
        if (container != null && remaining(container) > 0) {
            writeCooldown(player);
        }
        WAVES.remove(player.getUUID());
    }
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        SkillContainer container = CONTAINERS.get(player.getUUID());
        if (container != null && remaining(container) > 0) {
            endEffect(container, player, false);
        }
    }

    @Override
    public boolean checkExecuteCondition(SkillContainer container) {
        return remaining(container) <= 0
                && cooldown(container) <= 0
                && super.checkExecuteCondition(container);
    }

    @Override
    public void executeOnServer(SkillContainer container, CompoundTag args) {
        ServerPlayer player = container.getServerExecutor().getOriginal();

        if (remainingCooldown(player) > 0 || remaining(container) > 0) return;

        storeTimer(container, Params.durationTicks, true);
        startWave(player, true);

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.CONDUIT_ACTIVATE, SoundSource.PLAYERS, 1.5F, 1.2F);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.VEX_AMBIENT, SoundSource.PLAYERS, 2.5F, 0.4F);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 2.5F, 0.7F);

        super.executeOnServer(container, args);
    }

    private static void startWave(ServerPlayer player, boolean expanding) {
        WAVES.put(player.getUUID(), new Wave(player.getX(), player.getY() + 0.05D, player.getZ(), expanding));
    }

    private static void tickWave(ServerPlayer player, Wave wave) {
        if (!(player.level() instanceof ServerLevel level)) {
            WAVES.remove(player.getUUID());
            return;
        }

        double p0 = wave.tick / (double) Params.waveTicks;
        double p1 = (wave.tick + 1) / (double) Params.waveTicks;
        double inner = Params.radius * (wave.expanding ? p0 : 1.0D - p1);
        double outer = Params.radius * (wave.expanding ? p1 : 1.0D - p0);

        RandomSource random = player.getRandom();
        for (int i = 0; i < Params.waveParticlesPerTick; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double r = Math.sqrt(inner * inner + random.nextDouble() * (outer * outer - inner * inner));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    wave.x + Math.cos(angle) * r, wave.y, wave.z + Math.sin(angle) * r,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }

        wave.tick++;
        if (wave.tick >= Params.waveTicks) {
            WAVES.remove(player.getUUID());
        }
    }

    private static void markNearby(ServerPlayer player) {
        double radius = Params.radius;
        long until = player.level().getGameTime() + Params.glowTicks;

        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(radius),
                entity -> entity != player && entity.isAlive() && entity.distanceToSqr(player) <= radius * radius);

        for (LivingEntity entity : targets) {
            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, Params.glowTicks, 0, false, false, false), player);
            MARKED.put(entity.getUUID(), until);
        }
    }

    private static void endEffect(SkillContainer container, ServerPlayer player, boolean playSound) {
        storeTimer(container, 0, true);
        writeCooldown(player);
        storeCooldown(container, remainingCooldown(player), true);

        if (playSound) {
            startWave(player, false);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.CONDUIT_DEACTIVATE, SoundSource.PLAYERS, 1.7F, 0.7F);
        }
    }

    @Override
    public void updateContainer(SkillContainer container) {
        super.updateContainer(container);

        if (container.getExecutor().isLogicalClient()) {
            int left = remaining(container);
            if (left > 0) storeTimer(container, left - 1, false);
            int cd = cooldown(container);
            if (cd > 0) storeCooldown(container, cd - 1, false);
            return;
        }

        ServerPlayer player = container.getServerExecutor().getOriginal();

        if (container.getStack() < this.getMaxStack()) {
            Skill.setSkillStackSynchronize(container, this.getMaxStack());
        }

        Wave wave = WAVES.get(player.getUUID());
        if (wave != null) {
            tickWave(player, wave);
        }

        int left = remaining(container);
        if (left > 0) {
            if (!player.isAlive()) {
                endEffect(container, player, false);

            } else {
                if (player.tickCount % Params.auraInterval == 0) {
                    spawnAura(player);
                }
                if (player.tickCount % Params.refreshInterval == 0) {
                    markNearby(player);
                }
                left--;
                if (left <= 0) {
                    endEffect(container, player, true);
                } else {
                    storeTimer(container, left, player.tickCount % 20 == 0);
                }
            }
        }

        if (player.tickCount % 200 == 0) {
            long now = player.level().getGameTime();
            MARKED.values().removeIf(until -> until < now);
        }

        int cd = remainingCooldown(player);
        int shown = cooldown(container);
        boolean changed = (cd == 0) != (shown == 0);
        storeCooldown(container, cd, changed || player.tickCount % 20 == 0);
    }
    public static void onLivingHurt(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        Long until = MARKED.get(victim.getUUID());
        if (until == null || until < victim.level().getGameTime()) return;

        float bonus = Params.glowingBonus;
        net.minecraft.core.Holder<MobEffect> cripple = crippleEffect();
        if (cripple != null && victim.hasEffect(cripple)) {
            bonus += Params.crippledBonus;
        }

        event.setAmount(event.getAmount() * (1.0F + bonus));
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public boolean shouldDraw(SkillContainer container) {
        return remaining(container) > 0 || cooldown(container) > 0 || super.shouldDraw(container);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void drawOnGui(BattleModeGui gui, SkillContainer container, GuiGraphics graphics,
                          float x, float y, float partialTick) {
        int left = remaining(container);
        int cd = cooldown(container);

        if (left <= 0 && cd <= 0) {
            super.drawOnGui(gui, container, graphics, x, y, partialTick);
            return;
        }

        if (left > 0) {
            RenderSystem.setShaderColor(1.0F, 0.9F, 0.45F, 1.0F);
        } else {
            RenderSystem.setShaderColor(0.45F, 0.45F, 0.45F, 1.0F);
        }
        super.drawOnGui(gui, container, graphics, x, y, partialTick);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        int ticks = left > 0 ? left : cd;
        String text = String.valueOf((ticks + 19) / 20);
        graphics.drawString(gui.getFont(), text,
                (int) x + TEXT_OFFSET_X - gui.getFont().width(text) / 2, (int) y + TEXT_OFFSET_Y, 0xFFFFFF, true);
    }
    private static void spawnAura(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) return;

        RandomSource random = player.getRandom();
        for (int i = 0; i < Params.auraParticles; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double r = Params.auraRadius * (0.6D + random.nextDouble() * 0.4D);
            double y = player.getY() + random.nextDouble() * player.getBbHeight();

            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    player.getX() + Math.cos(angle) * r, y, player.getZ() + Math.sin(angle) * r,
                    0, 0.0D, 1.0D, 0.0D, 0.03D);
        }
    }
    @Override
    public void scaleCooldown(SkillContainer container, float factor) {
        if (!(container.getExecutor().getOriginal() instanceof ServerPlayer player)) return;
        int left = remainingCooldown(player);
        if (left <= 0) return;

        int reduced = Math.round(left * factor);
        player.getPersistentData().putLong(COOLDOWN_UNTIL, player.level().getGameTime() + reduced);
        storeCooldown(container, reduced, true);
    }

    @EventBusSubscriber(modid = EpicFightDawnDay.MODID)
    public static final class Events {
        private Events() {}

        @SubscribeEvent
        public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
            WisdomOfTheAncientsSkill.onLogout(event);
        }

        @SubscribeEvent
        public static void onDeath(LivingDeathEvent event) {
            WisdomOfTheAncientsSkill.onDeath(event);
        }

        @SubscribeEvent(priority = EventPriority.NORMAL)
        public static void onLivingHurt(LivingIncomingDamageEvent event) {
            WisdomOfTheAncientsSkill.onLivingHurt(event);
        }
    }
}
