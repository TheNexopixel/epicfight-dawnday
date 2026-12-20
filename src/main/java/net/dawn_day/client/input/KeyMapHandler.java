package net.dawn_day.client.input;

import net.neoforged.neoforge.network.PacketDistributor;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.gameasset.animation.WingStanceAnims;
import net.dawn_day.network.ChangeLivingModifierPacket;
import net.dawn_day.network.DDNetworkHandler;
import net.dawn_day.skill.DawnDaySkillDataKeys;
import net.dawn_day.world.item.DawnDayItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import yesman.epicfight.api.animation.AnimationPlayer;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.SkillDataManager;
import yesman.epicfight.skill.SkillSlots;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class KeyMapHandler {
    private static final int PARTICLE_COUNT = 20;
    private static final double PARTICLE_RADIUS = 0.3D;

    private KeyMapHandler() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !DawnKeymappings.SWITCH_STANCE.consumeClick()) return;

        LocalPlayerPatch patch = EpicFightCapabilities.getLocalPlayerPatch(player);
        if (patch == null || !patch.isEpicFightMode()) return;

        SkillContainer container = patch.getSkill(SkillSlots.WEAPON_PASSIVE);
        if (container == null) return;

        SkillDataManager data = container.getDataManager();
        if (!data.hasData(DawnDaySkillDataKeys.SPECIAL_STANCE_ACTIVATE)) return;

        if (patch.getValidItemInHand(InteractionHand.OFF_HAND).is(DawnDayItems.MILADY.get())) return;

        AnimationPlayer animationPlayer = patch.getAnimator().getPlayerFor(null);
        if (animationPlayer == null || animationPlayer.getAnimation().checkType(AttackAnimation.class)) return;

        boolean active = Boolean.TRUE.equals(data.getDataValue(DawnDaySkillDataKeys.SPECIAL_STANCE_ACTIVATE));
        if (active) {
            deactivate(player, patch, data);
        } else {
            activate(player, patch, data);
        }
    }

    private static void activate(LocalPlayer player, LocalPlayerPatch patch, SkillDataManager data) {
        data.setDataSync(DawnDaySkillDataKeys.SPECIAL_STANCE_ACTIVATE, true);

        player.playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 150.0F, 0.85F);
        player.playSound(SoundEvents.BEACON_ACTIVATE, 150.0F, 0.25F);
        spawnRing(player);

        PacketDistributor.sendToServer(new ChangeLivingModifierPacket(false));
        patch.playAnimationSynchronized(WingStanceAnims.WINGSTANCE_TRANSITION, 0.0F);
    }

    private static void deactivate(LocalPlayer player, LocalPlayerPatch patch, SkillDataManager data) {
        data.setDataSync(DawnDaySkillDataKeys.SPECIAL_STANCE_ACTIVATE, false);
        player.playSound(SoundEvents.BEACON_DEACTIVATE, 70.0F, 1.0F);

        PacketDistributor.sendToServer(new ChangeLivingModifierPacket(true));
        patch.playAnimationSynchronized(WingStanceAnims.WINGSTANCE_TRANSITION2, 0.0F);
    }
    public static void stopSprinting(LocalPlayer player) {
        Options options = Minecraft.getInstance().options;
        if (options.keySprint.isDown()) {
            options.keySprint.setDown(options.toggleSprint().get());
        }
        player.setSprinting(false);
    }

    private static void spawnRing(LocalPlayer player) {
        RandomSource random = player.getRandom();
        double step = (2.0D * Math.PI) / PARTICLE_COUNT;

        for (int i = 0; i < PARTICLE_COUNT; i++) {
            double angle = step * i;
            double offsetX = Math.cos(angle) * PARTICLE_RADIUS;
            double offsetZ = Math.sin(angle) * PARTICLE_RADIUS;

            player.level().addParticle(ParticleTypes.ELECTRIC_SPARK,
                    player.getX() + offsetX, player.getY() + 0.1D, player.getZ() + offsetZ,
                    offsetX * 0.05D, 0.09D + random.nextFloat() * 0.2D, offsetZ * 0.05D);
        }
    }
}