package net.epicfight_dd.compat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.fml.ModList;
import net.shelmarow.combat_evolution.effect.CEMobEffects;
import net.shelmarow.combat_evolution.execution.ExecutionTask;
import net.shelmarow.combat_evolution.gameassets.animation.ExecutionHitAnimation;
import net.shelmarow.combat_evolution.tickTask.TickTaskManager;
import yesman.epicfight.api.animation.AnimationPlayer;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.damagesource.StunType;
import yesman.epicfight.world.effect.EpicFightMobEffects;

public final class ExecutionCheck {
    private ExecutionCheck() {}

    private static boolean isLoaded() {
        return ModList.get().isLoaded("combat_evolution");
    }

    public static boolean isExecuting(LivingEntity entity) {
        return isLoaded() && CombatEvolution.isExecuting(entity);
    }

    public static boolean canBreak(LivingEntityPatch<?> victim, float window) {
        return isLoaded() && CombatEvolution.canBreak(victim, window);
    }

    public static LivingEntity interrupt(LivingEntity victim) {
        return isLoaded() ? CombatEvolution.interrupt(victim) : null;
    }

    private static final class CombatEvolution {
        private static boolean isExecuting(LivingEntity entity) {
            return entity.hasEffect(CEMobEffects.ON_EXECUTION.get());
        }

        private static boolean canBreak(LivingEntityPatch<?> victim, float window) {
            if (!isExecuting(victim.getOriginal())) return false;

            AnimationPlayer player = victim.getAnimator().getPlayerFor(null);
            if (player == null || !(player.getRealAnimation().get() instanceof ExecutionHitAnimation animation)) {
                return false;
            }
            return player.getAnimation().get().isLinkAnimation()
                    || player.getElapsedTime() <= animation.getTotalTime() * window;
        }

        private static LivingEntity interrupt(LivingEntity victim) {
            if (!(TickTaskManager.getTask(victim.getUUID()) instanceof ExecutionTask task)) return null;

            while (!task.isFinished()) task.tick();
            release(victim);

            LivingEntity executor = task.getExecutor();
            if (executor == null || !executor.isAlive()) return null;
            release(executor);

            LivingEntityPatch<?> patch = EpicFightCapabilities.getEntityPatch(executor, LivingEntityPatch.class);
            if (patch != null) {
                AssetAccessor<? extends StaticAnimation> animation = patch.getHitAnimation(StunType.LONG);
                if (animation != null) patch.playAnimationSynchronized(animation, 0.0F);
            }
            return executor;
        }

        private static void release(LivingEntity entity) {
            entity.removeEffect(CEMobEffects.ON_EXECUTION.get());
            entity.removeEffect(CEMobEffects.FULL_STUN_IMMUNITY.get());
            entity.removeEffect(EpicFightMobEffects.STUN_IMMUNITY.get());
        }
    }
}