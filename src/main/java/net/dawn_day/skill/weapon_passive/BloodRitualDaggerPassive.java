package net.dawn_day.skill.weapon_passive;

import yesman.epicfight.api.event.EntityEventListener;
import yesman.epicfight.api.event.EpicFightEventHooks;

import net.dawn_day.effect.DawnDayEffects;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.joml.Vector3f;
import yesman.epicfight.api.utils.math.ValueModifier;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.passive.PassiveSkill;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.item.CapabilityItem;

import java.util.UUID;

public class BloodRitualDaggerPassive extends PassiveSkill {
    private static final UUID DAMAGE_EVENT_UUID =
            UUID.fromString("a7a3d80b-6a48-4f21-8c12-43b9e7d51a20");

    private static final UUID KILL_EVENT_UUID =
            UUID.fromString("c5f7d4a1-8e32-4b69-a125-97d3f0c64b81");

    public BloodRitualDaggerPassive(
            SkillBuilder<?> builder) {
        super(builder);
    }

    private boolean hasThisPassive(PlayerPatch<?> playerPatch) {
        CapabilityItem capability = playerPatch.getHoldingItemCapability(
                InteractionHand.MAIN_HAND);

        return capability != null && capability.getPassiveSkill(playerPatch) == this;
    }

    @Override
    public void onInitiate(SkillContainer container, EntityEventListener eventListener) {
        super.onInitiate(container, eventListener);

        eventListener.registerEvent(EpicFightEventHooks.Entity.MODIFY_ATTACK_DAMAGE, event -> {
                    PlayerPatch<?> playerPatch = container.getExecutor();

                    if (playerPatch == null || !hasThisPassive(playerPatch)) {
                        return;
                    }

                    Player player = playerPatch.getOriginal();

                    if (player.hasEffect(DawnDayEffects.SEPUKKU)) {
                        event.attachValueModifier(ValueModifier.adder(2.0F));
                    }
                }
        , this);

        eventListener.registerEvent(EpicFightEventHooks.Entity.KILL_ENTITY, event -> {
                    PlayerPatch<?> playerPatch = container.getExecutor();

                    if (playerPatch == null || !hasThisPassive(playerPatch)) {
                        return;
                    }

                    Player player = playerPatch.getOriginal();

                    if (!(player.level() instanceof ServerLevel level)) {
                        return;
                    }

                    LivingEntity victim = event.getKilledEntity();
                    if (victim == null) {
                        return;
                    }

                    double maxHealthBonus = victim.getMaxHealth() * 0.05D;
                    boolean sepukku = player.hasEffect(DawnDayEffects.SEPUKKU);
                    boolean drained = player.hasEffect(DawnDayEffects.DRAINDED);

                    float healing = 0.0F;

                    if (victim instanceof Player) {
                        healing += (float) (maxHealthBonus + (sepukku ? 20.0D : 10.0D));
                    }

                    if (sepukku) {
                        healing += (float) (maxHealthBonus * 2.0D);
                    }

                    healing += (float) (drained
                            ? maxHealthBonus / 2.0D
                            : maxHealthBonus);

                    player.heal(healing);

                    if (drained) {
                        level.sendParticles(
                                new DustParticleOptions(
                                        new Vector3f(1.0F, 1.0F, 1.0F),
                                        1.2F
                                ),
                                player.getX(),
                                player.getY() + 1.0D,
                                player.getZ(),
                                15,
                                0.3D, 0.5D, 0.3D,
                                0.01D
                        );

                        player.removeEffect(DawnDayEffects.DRAINDED);
                    }

                    level.sendParticles(
                            new DustParticleOptions(
                                    new Vector3f(1.0F, 0.0F, 0.0F),
                                    1.2F
                            ),
                            player.getX(),
                            player.getY() + 1.0D,
                            player.getZ(),
                            15,
                            0.3D, 0.5D, 0.3D,
                            0.01D
                    );
                }
        , this);
    }

    @Override
    public void onRemoved(SkillContainer container) {
        super.onRemoved(container);


    }
}