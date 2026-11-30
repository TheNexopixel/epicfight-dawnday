package net.epicfight_dd.skill.passive;

import java.util.List;
import java.util.UUID;

import net.epicfight_dd.EpicFightDawnDay;
import net.epicfight_dd.skill.DawnDaySkillDataKeys;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector4f;
import yesman.epicfight.api.utils.math.ValueModifier;
import yesman.epicfight.client.gui.BattleModeGui;
import yesman.epicfight.skill.SkillBuilder;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.passive.PassiveSkill;
import yesman.epicfight.world.capabilities.entitypatch.EntityDecorations;
import yesman.epicfight.world.entity.eventlistener.PlayerEventListener;

// CODE MADE BY AI (gez. Nexo)

public class CortisolSkill extends PassiveSkill {
    private static final UUID EVENT_UUID = UUID.fromString("2f8b6d41-9a37-4c15-b0e2-7d5a3c18f946");
    private static final ResourceLocation OVERLAY_ID =
            ResourceLocation.fromNamespaceAndPath(EpicFightDawnDay.MODID, "cortisol_overlay");
    private static final int SCALE = 100;

    private float stressBase = 10.0F;
    private float armorReduction = 2.0F;
    private float minStressPerHit = 0.0F;
    private float maxStress = 100.0F;
    private int decayDelayTicks = 300;
    private float decayPerSecond = 4.0F;
    private int syncInterval = 2;
    private float overlayAlpha = 0.25F;

    public CortisolSkill(SkillBuilder<? extends PassiveSkill> builder) {
        super(builder);
    }

    @Override
    public void setParams(CompoundTag tag) {
        super.setParams(tag);
        this.stressBase = tag.contains("stress_base") ? tag.getFloat("stress_base") : 10.0F;
        this.armorReduction = tag.contains("armor_reduction") ? tag.getFloat("armor_reduction") : 2.0F;
        this.minStressPerHit = tag.contains("min_stress_per_hit") ? tag.getFloat("min_stress_per_hit") : 0.0F;
        this.maxStress = tag.contains("max_stress") ? tag.getFloat("max_stress") : 100.0F;
        this.decayDelayTicks = tag.contains("decay_delay_ticks") ? tag.getInt("decay_delay_ticks") : 300;
        this.decayPerSecond = tag.contains("decay_per_second") ? tag.getFloat("decay_per_second") : 4.0F;
        this.syncInterval = Math.max(1, tag.contains("sync_interval") ? tag.getInt("sync_interval") : 2);
        this.overlayAlpha = tag.contains("overlay_alpha") ? tag.getFloat("overlay_alpha") : 0.25F;
    }

    private static int stress(SkillContainer container) {
        Integer value = container.getDataManager().getDataValue(DawnDaySkillDataKeys.CORTISOL_STRESS.get());
        return value == null ? 0 : value;
    }

    private static int idle(SkillContainer container) {
        Integer value = container.getDataManager().getDataValue(DawnDaySkillDataKeys.CORTISOL_IDLE.get());
        return value == null ? 0 : value;
    }

    private static float ratio(SkillContainer container) {
        return stress(container) / (float) (100 * SCALE);
    }

    private int maxScaled() {
        return Math.round(this.maxStress * SCALE);
    }

    @Override
    public void onInitiate(SkillContainer container) {
        super.onInitiate(container);



        PlayerEventListener listener = container.getExecutor().getEventListener();

        listener.addEventListener(
                PlayerEventListener.EventType.MODIFY_DAMAGE_EVENT,
                EVENT_UUID,
                event -> event.attachValueModifier(ValueModifier.multiplier(1.0F + ratio(container))));

        listener.addEventListener(
                PlayerEventListener.EventType.TAKE_DAMAGE_EVENT_HURT,
                EVENT_UUID,
                event -> {
                    if (event.getDamage() <= 0.0F) return;

                    int current = stress(container);
                    event.attachValueModifier(ValueModifier.multiplier(1.0F + current / (float) (100 * SCALE)));

                    int next = Math.min(this.maxScaled(),
                            current + Math.round(this.stressGain(container.getExecutor().getOriginal()) * SCALE));
                    container.getDataManager().setDataSync(DawnDaySkillDataKeys.CORTISOL_STRESS.get(), next);
                    container.getDataManager().setData(DawnDaySkillDataKeys.CORTISOL_IDLE.get(), 0);
                });

        if (!container.getExecutor().isLogicalClient()) {
            container.getDataManager().setData(DawnDaySkillDataKeys.CORTISOL_STRESS.get(), 0);
            container.getDataManager().setData(DawnDaySkillDataKeys.CORTISOL_IDLE.get(), 0);
        }
    }

    @Override
    public void onRemoved(SkillContainer container) {
        container.getExecutor().getEventListener().removeListener(
                PlayerEventListener.EventType.MODIFY_DAMAGE_EVENT, EVENT_UUID);

        if (!container.getExecutor().isLogicalClient()) {
            container.getDataManager().setData(DawnDaySkillDataKeys.CORTISOL_STRESS.get(), 0);
            container.getDataManager().setData(DawnDaySkillDataKeys.CORTISOL_IDLE.get(), 0);
        }
        container.getExecutor().getEventListener().removeListener(
                PlayerEventListener.EventType.TAKE_DAMAGE_EVENT_HURT, EVENT_UUID);
        super.onRemoved(container);
    }

    @Override
    public void updateContainer(SkillContainer container) {
        super.updateContainer(container);
        if (container.getExecutor().isLogicalClient()) return;

        int current = stress(container);
        if (current <= 0) return;

        int idle = idle(container) + 1;
        container.getDataManager().setData(DawnDaySkillDataKeys.CORTISOL_IDLE.get(), idle);
        if (idle < this.decayDelayTicks) return;

        int step = Math.max(1, Math.round(this.decayPerSecond * SCALE / 20.0F));
        int next = Math.max(0, current - step);

        ServerPlayer player = container.getServerExecutor().getOriginal();
        if (next == 0 || player.tickCount % this.syncInterval == 0) {
            container.getDataManager().setDataSync(DawnDaySkillDataKeys.CORTISOL_STRESS.get(), next);
        } else {
            container.getDataManager().setData(DawnDaySkillDataKeys.CORTISOL_STRESS.get(), next);
        }
    }
    private static int armorPieces(Player player) {
        int count = 0;
        for (ItemStack stack : player.getArmorSlots()) {
            if (!stack.isEmpty()) count++;
        }
        return count;
    }

    private float stressGain(Player player) {
        float gain = this.stressBase - this.armorReduction * armorPieces(player);
        return Math.max(this.minStressPerHit, gain);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void onInitiateClient(SkillContainer container) {
        super.onInitiateClient(container);

        Vector4f color = new Vector4f(0.66F, 0.06F, 0.07F, 0.0F);

        container.getExecutor().getEntityDecorations()
                .addDecorationOverlay(OVERLAY_ID, new EntityDecorations.DecorationOverlay() {
                    @Override
                    public Vector4f color(float partialTick) {
                        return color.set(0.66F, 0.06F, 0.07F, ratio(container) * CortisolSkill.this.overlayAlpha);
                    }

                    @Override
                    public boolean shouldRemove() {
                        return container.getExecutor().getSkill(CortisolSkill.this) == null;
                    }
                });
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public boolean shouldDraw(SkillContainer container) {
        return stress(container) > 0;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void drawOnGui(BattleModeGui gui, SkillContainer container, GuiGraphics graphics,
                          float x, float y, float partialTick) {
        graphics.blit(this.getSkillTexture(), (int) x, (int) y, 24, 24, 0, 0, 1, 1, 1, 1);

        float r = Math.min(1.0F, ratio(container) / Math.max(0.01F, this.maxStress / 100.0F));
        int green = (int) (255 * (1.0F - 0.7F * r));
        int color = 0xFF000000 | (255 << 16) | (green << 8) | green;

        String text = Math.round(stress(container) / (float) SCALE) + "%";
        graphics.drawString(gui.getFont(), text,
                (int) x + (24 - gui.getFont().width(text)) / 2, (int) y + 15, color, true);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public List<Object> getTooltipArgsOfScreen(List<Object> list) {
        list.add(ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(this.stressBase));
        list.add(ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(this.armorReduction));
        list.add(ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(this.maxStress));
        list.add(ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(this.decayDelayTicks / 20.0F));
        list.add(ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(this.maxStress));
        list.add(ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(this.decayDelayTicks / 20.0F));
        return list;
    }
}