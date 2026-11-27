package com.yuxiluer.warstomp;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.fabricmc.api.ModInitializer;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WarStomp implements ModInitializer {
    public static final String MOD_ID = "warstomp";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final RegistryKey<Enchantment> WAR_STOMP =
            RegistryKey.of(RegistryKeys.ENCHANTMENT, Identifier.of(MOD_ID, "war_stomp"));

    @Override
    public void onInitialize() {
        AutoConfig.register(WarStompConfig.class, GsonConfigSerializer::new);
        WarStompHandler.init();
    }
}
