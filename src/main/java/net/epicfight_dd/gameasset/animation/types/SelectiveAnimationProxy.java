package net.epicfight_dd.gameasset.animation.types;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.animation.Layer;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

import java.util.List;
import java.util.function.Function;

public class SelectiveAnimationProxy extends StaticAnimation {
    private final Function<LivingEntityPatch<?>, Integer> selector;
    private final List<AssetAccessor<? extends StaticAnimation>> animationsInEachState;

    @SafeVarargs
    public SelectiveAnimationProxy(Function<LivingEntityPatch<?>, Integer> selector,
                                   AnimationManager.AnimationAccessor<? extends SelectiveAnimationProxy> accessor,
                                   AssetAccessor<? extends StaticAnimation>... selectOptions) {
        super(0.15F, false, accessor, null);
        this.selector = selector;
        this.animationsInEachState = List.of(selectOptions);
    }

    @Override
    public void begin(LivingEntityPatch<?> entitypatch) {
        if (entitypatch.isLogicalClient() && isAlreadyPlaying(entitypatch)) return;

        super.begin(entitypatch);

        int selectedIndex = this.selector.apply(entitypatch);
        selectedIndex = Math.max(0, Math.min(selectedIndex, this.animationsInEachState.size() - 1));
        AssetAccessor<? extends StaticAnimation> selected = this.animationsInEachState.get(selectedIndex);

        if (entitypatch.isLogicalClient()) {
            entitypatch.getAnimator().playAnimation(selected, 0.0F);
        } else {
            entitypatch.playAnimationSynchronized(selected, 0.0F);
        }
    }

    private boolean isAlreadyPlaying(LivingEntityPatch<?> entitypatch) {
        AssetAccessor<? extends StaticAnimation> current =
                entitypatch.getAnimator().getPlayerFor(null).getRealAnimation();
        return this.animationsInEachState.stream().anyMatch(animation -> animation.equals(current));
    }

    @Override
    public void tick(LivingEntityPatch<?> entitypatch) {
        //Nothing ever happens
    }

    @Override
    public boolean isMetaAnimation() {
        return true;
    }

    @Override
    public List<AssetAccessor<? extends StaticAnimation>> getSubAnimations() {
        return this.animationsInEachState;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public Layer.Priority getPriority() {
        return this.animationsInEachState.get(0).get().getPriority();
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public Layer.LayerType getLayerType() {
        return this.animationsInEachState.get(0).get().getLayerType();
    }

}
