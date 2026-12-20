package net.dawn_day.effect;

import net.dawn_day.EpicFightDawnDay;
import net.dawn_day.config.DawnDayConfigs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import org.jetbrains.annotations.NotNull;
import yesman.epicfight.registry.entries.EpicFightAttributes;

@EventBusSubscriber(modid = EpicFightDawnDay.MODID)
public class SepukkuEffect extends MobEffect {

    private static final ResourceLocation ATTACK_DAMAGE_ID = EpicFightDawnDay.identifier("sepukku_attack_damage");

    private static final ResourceLocation IMPACT_ID = EpicFightDawnDay.identifier("sepukku_impact");

    protected SepukkuEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return false;
    }

    @Override
    public void addAttributeModifiers(@NotNull AttributeMap map, int amplifier) {
        super.addAttributeModifiers(map, amplifier);

        AttributeInstance attack = map.getInstance(Attributes.ATTACK_DAMAGE);

        if (attack != null) {
            attack.removeModifier(ATTACK_DAMAGE_ID);
            attack.addPermanentModifier(new AttributeModifier(ATTACK_DAMAGE_ID, DawnDayConfigs.Common.SEPUKKU_ATTACK_DAMAGE.get(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }

        AttributeInstance impact = map.getInstance(EpicFightAttributes.IMPACT);

        if (impact != null) {
            impact.removeModifier(IMPACT_ID);
            impact.addPermanentModifier(new AttributeModifier(IMPACT_ID, DawnDayConfigs.Common.SEPUKKU_IMPACT.get(), AttributeModifier.Operation.ADD_VALUE));
        }
    }

    @Override
    public void removeAttributeModifiers(@NotNull AttributeMap map) {
        super.removeAttributeModifiers(map);

        AttributeInstance attack = map.getInstance(Attributes.ATTACK_DAMAGE);

        if (attack != null) {
            attack.removeModifier(ATTACK_DAMAGE_ID);
        }

        AttributeInstance impact = map.getInstance(EpicFightAttributes.IMPACT);

        if (impact != null) {
            impact.removeModifier(IMPACT_ID);
        }
    }

    @SubscribeEvent
    public static void onExpired(MobEffectEvent.Expired event) {
        if (event.getEffectInstance() != null) applyDrained(event.getEntity(), event.getEffectInstance());
    }

    @SubscribeEvent
    public static void onRemoved(MobEffectEvent.Remove event) {
        if (event.getEffectInstance() != null) applyDrained(event.getEntity(), event.getEffectInstance());
    }

    private static void applyDrained(LivingEntity entity, MobEffectInstance instance) {
        if (!instance.is(DawnDayEffects.SEPUKKU)) return;
        if (entity.getMainHandItem().getItem() == Items.MILK_BUCKET) return;

        if (!entity.level().isClientSide() && entity.getServer() != null) {
            entity.getServer().execute(() -> entity.addEffect(new MobEffectInstance(DawnDayEffects.DRAINDED, 350, 0)));
        }
    }
}
