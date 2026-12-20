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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import yesman.epicfight.client.gui.BattleModeGui;
import yesman.epicfight.network.EntityPairingPacketTypes;
import yesman.epicfight.network.EpicFightNetworkManager;
import yesman.epicfight.network.server.SPEntityPairingPacket;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.weaponinnate.WeaponInnateSkill;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// CODE WRITTEN BY AI (gez. Nexo)

public class AnnullationSkill extends WeaponInnateSkill implements CustomCooldownSkill {
    private static final String COOLDOWN_UNTIL = "epicfight_dd.annullation.cooldown_until";

    private static final Map<UUID, SkillContainer> CONTAINERS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_REACTION = new ConcurrentHashMap<>();

    private static final UUID CONSUME_EVENT_UUID = UUID.fromString("b8e41f27-3c6a-4d95-a0e2-7f19c5d84a36");
    private static final UUID ATTACK_EVENT_UUID = UUID.fromString("6a2d9c41-8e17-4b53-a0f6-3c5e7d1b9a82");

    private static final int PARTICLE_COUNT = 120;
    private static final double MIN_RADIUS = 1.5D;
    private static final double MAX_RADIUS = 3.5D;

    private static final double SHIELD_RADIUS = 1.2D;
    private static final int SHIELD_INTERVAL_TICKS = 3;
    private static final int SHIELD_PARTICLES = 5;
    private static final int HIT_PARTICLES = 24;
    private static final double HIT_SPEED = 0.25D;
    private static final int REACTION_COOLDOWN_TICKS = 5;

    private static final int TEXT_OFFSET_X = 12;
    private static final int TEXT_OFFSET_Y = 15;

    private static volatile int durationTicks = 300;
    private static volatile int cooldownTicks = 2400;

    public AnnullationSkill(WeaponInnateSkill.Builder<?> builder) {
        super(builder);
    }

    private static int remaining(SkillContainer container) {
        Integer value = container.getDataManager().getDataValue(DawnDaySkillDataKeys.ANNULLATION_TICKS);
        return value == null ? 0 : value;
    }

    private static int cooldown(SkillContainer container) {
        Integer value = container.getDataManager().getDataValue(DawnDaySkillDataKeys.ANNULLATION_COOLDOWN);
        return value == null ? 0 : value;
    }

    private static void storeTimer(SkillContainer container, int value, boolean sync) {
        if (sync) {
            container.getDataManager().setDataSync(DawnDaySkillDataKeys.ANNULLATION_TICKS, value);
        } else {
            container.getDataManager().setData(DawnDaySkillDataKeys.ANNULLATION_TICKS, value);
        }
    }

    private static void storeCooldown(SkillContainer container, int value, boolean sync) {
        if (sync) {
            container.getDataManager().setDataSync(DawnDaySkillDataKeys.ANNULLATION_COOLDOWN, value);
        } else {
            container.getDataManager().setData(DawnDaySkillDataKeys.ANNULLATION_COOLDOWN, value);
        }
    }

    public static boolean isAnnulled(ServerPlayer player) {
        SkillContainer container = CONTAINERS.get(player.getUUID());
        return container != null && remaining(container) > 0;
    }

    private static int remainingCooldown(ServerPlayer player) {
        long left = player.getPersistentData().getLong(COOLDOWN_UNTIL) - player.level().getGameTime();
        return (int) Math.max(0L, left);
    }

    private static void writeCooldown(ServerPlayer player) {
        player.getPersistentData().putLong(COOLDOWN_UNTIL, player.level().getGameTime() + cooldownTicks);
    }

    @Override
    public void loadDatapackParameters(CompoundTag p) {
        super.loadDatapackParameters(p);
        durationTicks = p.contains("duration_ticks") ? p.getInt("duration_ticks") : 300;
        cooldownTicks = p.contains("cooldown_ticks") ? p.getInt("cooldown_ticks") : 2400;
    }

    @Override
    public void onInitiate(SkillContainer container, EntityEventListener eventListener) {
        super.onInitiate(container, eventListener);


        eventListener.registerEvent(EpicFightEventHooks.Player.CONSUME_SKILL, event -> {
                    if (event.getSkill() == this) {
                        event.setResourceType(Skill.Resource.NONE);
                    }
                }, this);

        eventListener.registerEvent(EpicFightEventHooks.Entity.TAKE_DAMAGE_INCOME, event -> {
                    if (remaining(container) <= 0) return;
                    if (event.getDamageSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;

                    event.cancel();
                    if (container.getExecutor().getOriginal() instanceof ServerPlayer player) {
                        react(player);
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
            LAST_REACTION.remove(player.getUUID());
            storeTimer(container, 0, player.connection != null);
        }
        super.onRemoved(container);
    }
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && isAnnulled(player)) {
            writeCooldown(player);
        }
        CONTAINERS.remove(event.getEntity().getUUID());
        LAST_REACTION.remove(event.getEntity().getUUID());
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

        storeTimer(container, durationTicks, true);

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.PLAYERS, 1.9F, 1.3F);
        spawnSuckIn(player);

        SPEntityPairingPacket packet =
                new SPEntityPairingPacket(player.getId(), EntityPairingPacketTypes.FLASH_WHITE);
        packet.buffer().writeInt(9);
        packet.buffer().writeInt(15);
        packet.buffer().writeInt(1);
        packet.buffer().writeBoolean(true);

        EpicFightNetworkManager.sendToAllPlayerTrackingThisEntityWithSelf(packet, player);

        super.executeOnServer(container, args);
    }

    private static void spawnSuckIn(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) return;

        RandomSource random = player.getRandom();
        double cx = player.getX();
        double cy = player.getY() + player.getBbHeight() * 0.5D;
        double cz = player.getZ();

        for (int i = 0; i < PARTICLE_COUNT; i++) {
            double theta = random.nextDouble() * Math.PI * 2.0D;
            double cosPhi = 2.0D * random.nextDouble() - 1.0D;
            double sinPhi = Math.sqrt(1.0D - cosPhi * cosPhi);

            double ux = sinPhi * Math.cos(theta);
            double uy = cosPhi;
            double uz = sinPhi * Math.sin(theta);

            double radius = MIN_RADIUS + random.nextDouble() * (MAX_RADIUS - MIN_RADIUS);
            double speed = radius * 0.035D;

            level.sendParticles(ParticleTypes.CLOUD,
                    cx + ux * radius, cy + uy * radius, cz + uz * radius,
                    0, -ux, -uy, -uz, speed);
        }
    }

    public static void spawnShield(LivingEntity entity, int count, double outwardSpeed) {
        if (!(entity.level() instanceof ServerLevel level)) return;

        RandomSource random = entity.getRandom();
        double cx = entity.getX();
        double cy = entity.getY() + entity.getBbHeight() * 0.5D;
        double cz = entity.getZ();
        double radius = SHIELD_RADIUS * Math.max(1.0D, entity.getBbWidth());

        for (int i = 0; i < count; i++) {
            double theta = random.nextDouble() * Math.PI * 2.0D;
            double cosPhi = 2.0D * random.nextDouble() - 1.0D;
            double sinPhi = Math.sqrt(1.0D - cosPhi * cosPhi);

            double ux = sinPhi * Math.cos(theta);
            double uy = cosPhi;
            double uz = sinPhi * Math.sin(theta);

            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    cx + ux * radius, cy + uy * radius * 0.9D, cz + uz * radius,
                    0, ux, uy, uz, outwardSpeed);
        }
    }

    public static void react(LivingEntity entity) {
        long now = entity.level().getGameTime();
        Long last = LAST_REACTION.get(entity.getUUID());
        if (last != null && now - last < REACTION_COOLDOWN_TICKS) return;
        LAST_REACTION.put(entity.getUUID(), now);

        spawnShield(entity, HIT_PARTICLES, HIT_SPEED);

        entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0F, 1.6F);
        entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                SoundEvents.VEX_HURT, SoundSource.PLAYERS, 2F, 0.4F);
        entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.25F, 2.0F);
    }

    

    private static void endEffect(SkillContainer container, ServerPlayer player, boolean playSound) {
        storeTimer(container, 0, true);
        writeCooldown(player);
        storeCooldown(container, remainingCooldown(player), true);

        if (playSound) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.PLAYERS, 1.2F, 0.7F);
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

        int left = remaining(container);
        if (left > 0) {
            if (!player.isAlive()) {
                endEffect(container, player, false);
            } else {
                if (player.tickCount % SHIELD_INTERVAL_TICKS == 0) {
                    spawnShield(player, SHIELD_PARTICLES, 0.0D);
                }

                left--;
                if (left <= 0) {
                    endEffect(container, player, true);
                } else {
                    storeTimer(container, left, player.tickCount % 20 == 0);
                }
            }
        }

        int cd = remainingCooldown(player);
        int shown = cooldown(container);
        boolean changed = (cd == 0) != (shown == 0);
        storeCooldown(container, cd, changed || player.tickCount % 20 == 0);
    }
    public static void onAttack(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !isAnnulled(player)) return;
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;

        event.setCanceled(true);
        react(player);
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
            RenderSystem.setShaderColor(0.6F, 0.9F, 1.0F, 1.0F);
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
            AnnullationSkill.onLogout(event);
        }

        @SubscribeEvent
        public static void onDeath(LivingDeathEvent event) {
            AnnullationSkill.onDeath(event);
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void onAttack(LivingIncomingDamageEvent event) {
            AnnullationSkill.onAttack(event);
        }
    }
}
