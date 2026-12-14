
package com.kuveru.extraflags;

import com.kuveru.extraflags.commands.KuveruMenuCommand;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class ExtraFlagsKuveru extends JavaPlugin {

    private static ExtraFlagsKuveru instance;

    @Override
    public void onLoad() {
        instance = this;
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();

        saveResource("messages.yml", false);
        saveResource("menus.yml", false);
        saveResource("rewards.yml", false);

        PluginCommand menuCommand = getCommand("kuverumenu");

        if (menuCommand == null) {
            getLogger().severe("No se encontró kuverumenu en plugin.yml");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        KuveruMenuCommand menu = new KuveruMenuCommand(this);

        menuCommand.setExecutor(menu);

        getLogger().info("Comando /kuverumenu y alias /efkmenu registrados.");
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
