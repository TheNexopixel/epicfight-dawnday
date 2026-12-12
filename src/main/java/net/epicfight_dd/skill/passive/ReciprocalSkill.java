package net.epicfight_dd.skill.passive;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.joml.Vector3f;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.passive.PassiveSkill;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.entity.eventlistener.PlayerEventListener;

public final class ReciprocalSkill extends PassiveSkill {
    private static final UUID DEAL_UUID = UUID.fromString("7d2e9b46-1a85-4c30-b6f7-4e0c3a915d28");

    private static final class Combo {
        UUID target;
        long lastHit;
        int hits;
    }

    private static final Map<UUID, Combo> COMBOS = new ConcurrentHashMap<>();

    private int hitsToStart = 2;
    private int comboWindowTicks = 40;
    private float staminaPerHit = 0.2F;
    private int particleCount = 8;
    private float dustScale = 1.0F;

    public ReciprocalSkill(SkillBuilder<? extends PassiveSkill> builder) {
        super(builder);
    }

    @Override
    public void setParams(CompoundTag p) {
        super.setParams(p);
        this.hitsToStart = p.contains("hits_to_start") ? p.getInt("hits_to_start") : 2;
        this.comboWindowTicks = p.contains("combo_window_ticks") ? p.getInt("combo_window_ticks") : 40;
        this.staminaPerHit = p.contains("stamina_per_hit") ? p.getFloat("stamina_per_hit") : 0.2F;
        this.particleCount = p.contains("particle_count") ? p.getInt("particle_count") : 8;
        this.dustScale = p.contains("dust_scale") ? p.getFloat("dust_scale") : 1.0F;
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
                    if (target == player || !target.isAlive()) return;

                    long now = player.level().getGameTime();
                    Combo combo = COMBOS.computeIfAbsent(player.getUUID(), id -> new Combo());

                    boolean continued = target.getUUID().equals(combo.target)
                            && now - combo.lastHit <= this.comboWindowTicks;
                    combo.hits = continued ? combo.hits + 1 : 1;
                    combo.target = target.getUUID();
                    combo.lastHit = now;

                    if (combo.hits < this.hitsToStart) return;

                    this.regenerate(container.getExecutor(), player, target);
                });
    }

    private void regenerate(PlayerPatch<?> patch, ServerPlayer player, LivingEntity target) {
        patch.setStamina(Math.min(patch.getMaxStamina(), patch.getStamina() + this.staminaPerHit));

        if (target instanceof Player) {
            PlayerPatch<?> targetPatch = EpicFightCapabilities.getEntityPatch(target, PlayerPatch.class);
            if (targetPatch != null) {
                targetPatch.setStamina(Math.max(0.0F, targetPatch.getStamina() - this.staminaPerHit));
            }
        }

        if (player.level() instanceof ServerLevel level) {
            level.sendParticles(new DustParticleOptions(new Vector3f(0.25F, 0.9F, 0.3F), this.dustScale),
                    player.getX(), player.getY() + player.getBbHeight() * 0.5D, player.getZ(),
                    this.particleCount, 0.35D, 0.5D, 0.35D, 0.0D);
        }
    }

    @Override
    public void onRemoved(SkillContainer container) {
        container.getExecutor().getEventListener().removeListener(
                PlayerEventListener.EventType.DEAL_DAMAGE_EVENT_DAMAGE, DEAL_UUID);
        COMBOS.remove(container.getExecutor().getOriginal().getUUID());
        super.onRemoved(container);
    }
}