package com.kuveru.extraflags;

import org.bukkit.plugin.java.JavaPlugin;

public final class ExtraFlagsKuveru extends JavaPlugin {

    private static ExtraFlagsKuveru instance;

    @Override
    public void onLoad() {
        instance = this;
        // Registro de custom flags de WorldGuard antes de habilitar el servidor
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("messages.yml", false);
        saveResource("menus.yml", false);
        saveResource("rewards.yml", false);

        getLogger().info("ExtraFlagsKuveru habilitado correctamente.");
    }

    @Override
    public void onDisable() {
        getLogger().info("ExtraFlagsKuveru deshabilitado.");
    }

    public static ExtraFlagsKuveru getInstance() {
        return instance;
    }
}
