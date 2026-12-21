package net.dawn_day.api.animation;

import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.config.DawnDayConfigs;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.AnimationPlayer;
import yesman.epicfight.api.animation.property.AnimationEvent;
import yesman.epicfight.api.animation.property.AnimationProperty.AttackPhaseProperty;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.event.EpicFightEventHooks;
import yesman.epicfight.api.event.types.entity.StunnedEvent;
import yesman.epicfight.main.EpicFightSharedConstants;
import yesman.epicfight.model.armature.HumanoidArmature;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.damagesource.EpicFightDamageSource;
import yesman.epicfight.world.damagesource.StunType;
import yesman.epicfight.registry.entries.EpicFightMobEffects;

import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID)
public final class AnimUtils {

    public static void register() {
        EpicFightEventHooks.Entity.ON_STUNNED.registerEvent(AnimUtils::onStun);
    }

    public static final AttackPhaseProperty<Launch> LAUNCH = new AttackPhaseProperty<>();
    public static final AttackPhaseProperty<Push> PUSH = new AttackPhaseProperty<>();

    private static final int MAX_CHAIN_TICKS = 80;
    private static final int CHAIN_GAP_TICKS = 20;
    private static final int IMMUNITY_TICKS = 40;
    private static final Map<LivingEntity, StunChain> STUN_CHAINS = new WeakHashMap<>();

    private record StunChain(long start, long stunEnd) {}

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


    public record Launch(double power, int hangTicks, float stunTime) {}
    /**
     * @param strength
     * @param lift
     * @param stunTime
     */
    public record Push(double strength, double lift, float stunTime) {}

    public static final AttackPhaseProperty<AnimationManager.AnimationAccessor<? extends StaticAnimation>> HIT_ANIMATION =
            new AttackPhaseProperty<>();

    private AnimUtils() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamage(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide || event.getNewDamage() <= 0.0F
                || event.getNewDamage() >= target.getHealth()) return;
        if (!(event.getSource() instanceof EpicFightDamageSource source)) return;

        AttackAnimation.Phase phase = findPhase(source);
        if (phase == null) return;

        Launch launch = phase.getProperty(LAUNCH).orElse(null);
        Push push = phase.getProperty(PUSH).orElse(null);
        if (launch == null && push == null) return;

        if (phase.getProperty(HIT_ANIMATION).isPresent() && canPlayHitAnimation(target,
                EpicFightCapabilities.getEntityPatch(target, LivingEntityPatch.class))) return;

        float scale = (float) (1.0D - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        if (scale <= 0.0F || target.hasEffect(EpicFightMobEffects.STUN_IMMUNITY)) return;

        LivingEntityPatch<?> patch = EpicFightCapabilities.getEntityPatch(target, LivingEntityPatch.class);
        if (patch != null) {
            if (patch.getStunShield() > 0.0F) return;
            float stunTime = launch != null ? launch.stunTime() : push.stunTime();
            if (exceedsStunLimit(target, stunTime * scale)) return;
            patch.applyStun(StunType.HOLD, stunTime * scale);
        }

        if (launch != null) launch(target, launch, scale);
        if (push != null) push(target, source.getEntity(), push, scale);

        target.hasImpulse = true;
        target.hurtMarked = true;
    }

    private static AttackAnimation.Phase findPhase(EpicFightDamageSource source) {
        if (source.getAnimation() == null || source.getEntity() == null
                || !(source.getAnimation().get() instanceof AttackAnimation attack)) return null;

        LivingEntityPatch<?> attacker =
                EpicFightCapabilities.getEntityPatch(source.getEntity(), LivingEntityPatch.class);
        if (attacker == null) return null;

        AnimationPlayer player = attacker.getAnimator().getPlayerFor(source.getAnimation());
        return player == null ? null : attack.getPhaseByTime(player.getElapsedTime());
    }

    private static void launch(LivingEntity target, Launch launch, float scale) {
        int hangTicks = Math.max(1, Math.round(launch.hangTicks() * scale));
        target.removeEffect(MobEffects.LEVITATION);
        target.removeEffect(MobEffects.SLOW_FALLING);
        target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 5, 0, true, false, false));
        target.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, hangTicks, 0, true, false, false));
        target.setDeltaMovement(0.0D, launch.power() * scale, 0.0D);
        target.setOnGround(false);
        target.resetFallDistance();
    }

    private static void push(LivingEntity target, Entity attacker, Push push, float scale) {
        Vec3 direction = target.position().subtract(attacker.position()).multiply(1.0D, 0.0D, 1.0D);
        if (direction.lengthSqr() < 1.0E-4D) {
            direction = Vec3.directionFromRotation(0.0F, attacker.getYRot());
        }

        Vec3 motion = direction.normalize().scale(push.strength() * scale);
        double lift = Math.max(target.getDeltaMovement().y, push.lift() * scale);
        target.setDeltaMovement(motion.x, lift, motion.z);
    }
        public static void onStun(StunnedEvent event) {
        if (!(event.getEntityPatch() instanceof LivingEntityPatch<?> patch)) return;
        if (!DawnDayConfigs.Common.ENABLE_CUSTOM_STUN_ANIMATIONS.get())
            return;
        LivingEntity target = patch.getOriginal();
        if (!canPlayHitAnimation(target, patch) || patch.getStunShield() > 0.0F
                || target.hasEffect(EpicFightMobEffects.STUN_IMMUNITY)) return;

        AttackAnimation.Phase phase = findPhase(event.getDamageSource());
        if (phase == null) return;

        AnimationManager.AnimationAccessor<? extends StaticAnimation> animation = phase.getProperty(HIT_ANIMATION).orElse(null);
        if (animation == null) return;

        event.cancel();
        if (exceedsStunLimit(target, animation.get().getTotalTime())) return;
        patch.setStunReductionOnHit(StunType.LONG);
        patch.applyStun(StunType.HOLD, 0.0F);
        patch.playAnimationSynchronized(animation, 0.0F);

        if (!(target instanceof Player)) {
            target.lookAt(EntityAnchorArgument.Anchor.FEET, event.getDamageSource().getEntity().position());
        }
    }

    private static boolean canPlayHitAnimation(LivingEntity target, LivingEntityPatch<?> patch) {
        return patch != null && patch.getArmature() instanceof HumanoidArmature && !target.isPassenger();
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void applyFallbackStun(LivingIncomingDamageEvent event) {
        if (!(event.getSource() instanceof EpicFightDamageSource source)
                || source.getStunType() != StunType.NONE) return;

        AttackAnimation.Phase phase = findPhase(source);
        if (phase == null || phase.getProperty(HIT_ANIMATION).isEmpty()) return;

        LivingEntity target = event.getEntity();
        LivingEntityPatch<?> patch = EpicFightCapabilities.getEntityPatch(target, LivingEntityPatch.class);
        if (DawnDayConfigs.Common.ENABLE_CUSTOM_STUN_ANIMATIONS.get() && canPlayHitAnimation(target, patch)) return;

        source.setStunType(StunType.SHORT);
    }

    private static boolean exceedsStunLimit(LivingEntity target, float stunSeconds) {
        long now = target.level().getGameTime();
        StunChain chain = STUN_CHAINS.get(target);
        boolean continues = chain != null && now <= chain.stunEnd() + CHAIN_GAP_TICKS;

        if (continues && now - chain.start() >= MAX_CHAIN_TICKS) {
            int remaining = (int) Math.max(0L, chain.stunEnd() - now);
            target.addEffect(new MobEffectInstance(EpicFightMobEffects.STUN_IMMUNITY,
                    remaining + IMMUNITY_TICKS, 0, true, false, false));
            STUN_CHAINS.remove(target);
            return true;
        }

        STUN_CHAINS.put(target, new StunChain(continues ? chain.start() : now,
                now + Math.round(stunSeconds * 20.0F)));
        return false;
    }
}