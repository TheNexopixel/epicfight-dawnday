package net.epicfight_dd.api.animation;

import net.epicfight_dd.EpicFightDawnDay;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;
import yesman.epicfight.api.animation.AnimationPlayer;
import yesman.epicfight.api.animation.property.AnimationEvent;
import yesman.epicfight.api.animation.property.AnimationProperty.AttackPhaseProperty;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.main.EpicFightSharedConstants;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.damagesource.EpicFightDamageSource;
import yesman.epicfight.world.damagesource.StunType;
import yesman.epicfight.world.effect.EpicFightMobEffects;

@Mod.EventBusSubscriber(modid = EpicFightDawnDay.MODID)
public final class AnimUtils {
    public static final AttackPhaseProperty<Launch> LAUNCH = new AttackPhaseProperty<>();

    public static float getAnimTimeFromTickTime(int ticks) {
        return (float) ticks / 20;
    }
    public static AnimationEvent.@NotNull InTimeEvent<AnimationEvent.Event<?, ?, ?, ?, ?, ?, ?, ?, ?, ?>> playSoundOnFrame(int blenderFrame, SoundEvent soundEvent) {
        return AnimationEvent.InTimeEvent.create(
                AnimUtils.getAnimTimeFromFrame(blenderFrame), (e, s, p) ->
                        e.playSound(soundEvent, 0.4f, 1.1f, 1.25f), AnimationEvent.Side.CLIENT
        );
    }

    public static float getAnimTimeFromFrame(int frame) {
        return (float) frame / 60;
    }

    public static void sendDevDebugmsg(String msg){
        if(EpicFightSharedConstants.IS_DEV_ENV){
            assert Minecraft.getInstance().player != null;
            Minecraft.getInstance().player.sendSystemMessage(Component.literal(msg));
        }
    }

    /**
     * @param level
     * @param ticks
     * @param stunTime hold stun in seconds
     */
    public record Launch(int level, int ticks, float stunTime) {}

    private AnimUtils() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamage(LivingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide || event.getAmount() <= 0.0F
                || event.getAmount() >= target.getHealth()) return;
        if (!(event.getSource() instanceof EpicFightDamageSource source)) return;

        Launch launch = findLaunch(source);
        if (launch != null) launch(target, launch);
    }

    private static Launch findLaunch(EpicFightDamageSource source) {
        if (source.getAnimation() == null || source.getEntity() == null
                || !(source.getAnimation().get() instanceof AttackAnimation attack)) return null;

        LivingEntityPatch<?> attacker =
                EpicFightCapabilities.getEntityPatch(source.getEntity(), LivingEntityPatch.class);
        if (attacker == null) return null;

        AnimationPlayer player = attacker.getAnimator().getPlayerFor(source.getAnimation());
        if (player == null) return null;

        AttackAnimation.Phase phase = attack.getPhaseByTime(player.getElapsedTime());
        return phase == null ? null : phase.getProperty(LAUNCH).orElse(null);
    }

    private static void launch(LivingEntity target, Launch launch) {
        float scale = (float) (1.0D - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        if (scale <= 0.0F || target.hasEffect(EpicFightMobEffects.STUN_IMMUNITY.get())) return;

        LivingEntityPatch<?> patch = EpicFightCapabilities.getEntityPatch(target, LivingEntityPatch.class);
        if (patch != null) {
            if (patch.getStunShield() > 0.0F) return;
            patch.applyStun(StunType.HOLD, launch.stunTime() * scale);
        }

        int ticks = Math.max(1, Math.round(launch.ticks() * scale));
        target.removeEffect(MobEffects.LEVITATION);
        target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, ticks, launch.level(), true, false, false));

        target.setDeltaMovement(0.0D, 0.05D * (launch.level() + 1), 0.0D);
        target.hasImpulse = true;
        target.hurtMarked = true;
    }
}