package net.dawn_day.compat;

import com.hm.efn.EFN;
import net.shelmarow.combat_evolution.CombatEvolution;
import reascer.wom.main.WeaponsOfMinecraft;
import yesman.epicfight.compat.ICompatModule;

public enum DawnDayCompatibilities {
    WOM(WoMCompat.class, WeaponsOfMinecraft.MODID),
    NIGHT_FALL(NightfallCompat.class, EFN.MODID),
    COMBAT_EVO(CombatEvoCompat.class, CombatEvolution.MOD_ID);

    private final Class<? extends ICompatModule> moduleCls;
    private final String modId;

    DawnDayCompatibilities(Class<? extends ICompatModule> moduleCls, String modId) {
        this.moduleCls = moduleCls;
        this.modId = modId;
    }

    public Class<? extends ICompatModule> getModuleClass() {
        return this.moduleCls;
    }

    public String getModId() {
        return this.modId;
    }
}