package ru.bagalast.aChat;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;

public final class AChat extends JavaPlugin {

    private ConfigManager configManager;
    private LuckPermsManager luckPermsManager;
    private Map<Player, Player> reply = new HashMap<>();


    @Override
    public void onEnable() {
        // Plugin startup logic
        this.configManager = new ConfigManager(this);
        this.luckPermsManager = new LuckPermsManager(this);
        getServer().getPluginManager().registerEvents(new ChatListener(this), this);
        getCommand("prefix").setExecutor(new PrefixCommand(this));
        getCommand("msg").setExecutor(new PrivateMessageCommand(this));
        getCommand("spy").setExecutor(new SpyCommand(this));
        getCommand("reply").setExecutor(new ReplyCommand(this));

        startClean();
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public LuckPermsManager getLuckPermsManager() {
        return luckPermsManager;
    }
    public void putReply(Player sender, Player received){
        reply.put(sender, received);
        reply.put(received,sender);
    }
    private void startClean(){
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            reply.clear();
        },6000L, 6000L);
    }
    public Player getReplyPlayer(Player player){
        return reply.get(player);
    }

}
