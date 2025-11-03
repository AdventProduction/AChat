package ru.bagalast.aChat;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.node.types.MetaNode;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;

public class LuckPermsManager {
    private final AChat plugin;
    private RegisteredServiceProvider<LuckPerms> provider = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
    private LuckPerms api;


    public LuckPermsManager(AChat plugin) {
        this.plugin = plugin;
        register();
    }
    private void register(){
        if (provider != null){
            this.api = provider.getProvider();
        }
        else {
            plugin.getLogger().warning("LuckPerms не установлен, плагин будет работать некорректно");
        }
    }

    public LuckPerms getApi() {
        return api;
    }
}
