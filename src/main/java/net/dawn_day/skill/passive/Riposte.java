package net.dawn_day.skill.passive;

import yesman.epicfight.api.event.EntityEventListener;
import yesman.epicfight.api.event.EpicFightEventHooks;

import java.util.List;
import java.util.UUID;

import net.dawn_day.client.sound.DawnDaySounds;
import net.dawn_day.skill.DawnDaySkillDataKeys;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import yesman.epicfight.api.utils.math.ValueModifier;
import yesman.epicfight.client.gui.BattleModeGui;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.passive.PassiveSkill;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

public class Riposte extends PassiveSkill {
    private static final UUID EVENT_UUID = UUID.fromString("a5d42df5-5dd5-46ec-92fb-4b4d0cfd1c42");

    private static final float STORED_DAMAGE_RATIO = 1.0F / 3.0F;

    private float damage_bonus;

    // Code generated with AI (gez. Nexo)

    public Riposte(SkillBuilder<?> builder) {
        super(builder);
    }


    private static boolean isCharged(SkillContainer container) {
        return container.getDataManager().getDataValue(DawnDaySkillDataKeys.IRON_WILL_STACKS) > 0;
    }

    private static void setCharge(SkillContainer container, int stacks, float storedDamage) {
        container.getDataManager().setDataSync(DawnDaySkillDataKeys.IRON_WILL_STACKS, stacks);
        container.getDataManager().setDataSync(DawnDaySkillDataKeys.IRON_WILL_DAMAGE, storedDamage);
    }


    @Override
    public float getCooldownRegenPerSecond(PlayerPatch<?> playerpatch) {
        return 1.0F;
    }

    @Override
    public void onInitiate(SkillContainer container, EntityEventListener eventListener) {
        super.onInitiate(container, eventListener);


        eventListener.registerContextAwareEvent(EpicFightEventHooks.Entity.TAKE_DAMAGE_INCOME, (event, context) -> {
            if (!event.isParried() || !container.isFull() || isCharged(container)) return;

            setCharge(container, 1, event.getDamage() * STORED_DAMAGE_RATIO);

            container.getExecutor().playSound(DawnDaySounds.GUARD_COUNTER.get(), 0.9F, 1.1F);
        }, this);

        eventListener.registerEvent(EpicFightEventHooks.Entity.MODIFY_ATTACK_DAMAGE, event -> {
            if (isCharged(container)) {
                event.attachValueModifier(ValueModifier.multiplier(this.damage_bonus));
            }
        }, this);

        eventListener.registerEvent(EpicFightEventHooks.Entity.DELIVER_DAMAGE_POST, event -> {
            if (!isCharged(container)) return;

            Player player = container.getExecutor().getOriginal();
            LivingEntity target = event.getTarget();
            float stored = container.getDataManager().getDataValue(DawnDaySkillDataKeys.IRON_WILL_DAMAGE);

            setCharge(container, 0, 0.0F);
            Skill.setSkillStackSynchronize(container, 0);

            if (!(player.level() instanceof ServerLevel level)) return;

            level.sendParticles(ParticleTypes.CRIT,
                    target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                    80, 0.4D, 0.4D, 0.4D, 0.9D);

            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.WITHER_BREAK_BLOCK, target.getSoundSource(), 2.0F, 1.1F);

            if (stored > 0.0F && target.isAlive()) {
                target.invulnerableTime = 0;
                target.hurt(player.damageSources().playerAttack(player), stored * this.damage_bonus);
            }
        }, this);
    }

    @Override
    public void onRemoved(SkillContainer container) {
        super.onRemoved(container);


        if (!container.getExecutor().isLogicalClient()) {
            container.getDataManager().setData(DawnDaySkillDataKeys.IRON_WILL_STACKS, 0);
            container.getDataManager().setData(DawnDaySkillDataKeys.IRON_WILL_DAMAGE, 0.0F);
        }
    }


    @Override
    public void loadDatapackParameters(CompoundTag parameters) {
        super.loadDatapackParameters(parameters);
        this.consumption = parameters.getFloat("consumption");
        this.damage_bonus = parameters.getFloat("damage_bonus");
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public List<Object> getTooltipArgsOfScreen(List<Object> list) {
        list.add(net.minecraft.world.item.component.ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(this.damage_bonus * 100.0F - 100.0F));
        list.add(net.minecraft.world.item.component.ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(STORED_DAMAGE_RATIO * 100.0F));
        return list;
    }


    @OnlyIn(Dist.CLIENT)
    @Override
    public boolean shouldDraw(SkillContainer container) {
        return !container.isFull() || isCharged(container);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void drawOnGui(BattleModeGui gui, SkillContainer container, GuiGraphics graphics,
                          float x, float y, float partialTick) {
        graphics.blit(this.getSkillTexture(), (int) x, (int) y, 24, 24, 0, 0, 1, 1, 1, 1);

        int seconds = (int) Math.ceil((1.0F - container.getResource(partialTick)) * this.consumption);
        graphics.drawString(gui.getFont(), String.valueOf(seconds), x + 18, y + 14, 0xFFFFFF, true);
    }
}