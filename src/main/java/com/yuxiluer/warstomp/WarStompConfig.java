package com.yuxiluer.warstomp;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;

@Config(name = "warstomp")
public class WarStompConfig implements ConfigData {
    public double minFall = 1.0;

    public double maxRadius = 10.0;
    public double baseRadius = 2.5;
    public double radiusPerBlock = 0.5;

    public double baseDamage = 8.0;
    public double damagePerBlock = 2.5;
    public double maxDamage = 200.0;

    public double baseKnockback = 1.0;
    public double knockbackPerBlock = 0.15;
    public double maxKnockback = 5.0;

    public int chargeBarTicks = 40;
    public int maxChargeTicks = 200;
    public int minChargeTicks = 10;

    public double jumpBase = 0.42;
    public double jumpPerCharge = 1.4;

    public double takeoffRadius = 2.0;
    public double takeoffDamage = 8.0;
    public double takeoffKnockback = 1.0;

    public static WarStompConfig get() {
        return AutoConfig.getConfigHolder(WarStompConfig.class).getConfig();
    }
}
