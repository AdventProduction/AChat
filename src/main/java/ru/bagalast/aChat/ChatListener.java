package ru.bagalast.aChat;

import io.papermc.paper.event.player.AsyncChatEvent;
import jdk.jshell.execution.Util;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.*;
import java.util.regex.Pattern;

public class ChatListener implements Listener {

    private final AChat plugin;
    private FileConfiguration config, messages, swears;
    private Map<UUID, Long> localCooldowns = new HashMap<>();
    private Map<UUID, Long> globalCooldowns = new HashMap<>();


    public ChatListener(AChat plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfigManager().getConfig();
        this.messages = plugin.getConfigManager().getMessages();
        this.swears = plugin.getConfigManager().getSwears();
//        startClean();
    }

    private void startClean(){
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            localCooldowns.clear();
            globalCooldowns.clear();
        },6000L, 6000L);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void send(AsyncPlayerChatEvent event){
        if (event.isCancelled()){
            return;
        }
        event.setCancelled(true);
        Player sender = event.getPlayer();
        String message = event.getMessage();
        String globalFormat = config.getString("chat.global.format");
        String localFormat = config.getString("chat.local.format");
        String spyFormat = config.getString("chat.spy.formats.local");
        String spyPrivateFormat = config.getString("chat.spy.formats.private");
        String activation = config.getString("chat.global.activation", "!");
        if (message.startsWith(activation)){
            if (!hasGlobalCooldown(sender)){
                if (config.getBoolean("chat.global.block-swear-words")){
                    for (Player player : Bukkit.getOnlinePlayers()){
                        player.sendMessage(swearReplace(setOutPlaceholders(sender, message, globalFormat).replaceFirst(activation, "")));
                        plugin.getLogger().info(Utils.colorConsole("[CHAT] " + swearReplace(setOutPlaceholders(sender, message, globalFormat).replaceFirst(activation, ""))));
                    }
                    globalCooldowns.put(sender.getUniqueId(), System.currentTimeMillis());
                }
                else {
                    for (Player player : Bukkit.getOnlinePlayers()){
                        player.sendMessage(setOutPlaceholders(sender, message, globalFormat).replaceFirst(activation, ""));
                        plugin.getLogger().info(Utils.colorConsole("[CHAT] " + setOutPlaceholders(sender, message, globalFormat).replaceFirst(activation, "")));
                    }
                    globalCooldowns.put(sender.getUniqueId(), System.currentTimeMillis());
                }
            }
            else {
                sender.sendMessage(Utils.color(messages.getString("cooldown")));
            }
        }
        else {
            if (!hasLocalCooldown(sender)){
                if (config.getBoolean("chat.local.block-swear-words")){
                    for (Player player : Bukkit.getOnlinePlayers()){
                        if (sender.getLocation().distance(player.getLocation()) <= config.getInt("chat.local.range")){
                            player.sendMessage(swearReplace(setOutPlaceholders(sender, message, localFormat)));
                            plugin.getLogger().info(Utils.colorConsole("[CHAT] " + swearReplace(setOutPlaceholders(sender, message, localFormat))));
                        }
                        if (player != sender){
                            if (player.hasPermission("achat.spy")){
                                if (player.hasPermission("achat.spy.on")){
                                    player.sendMessage(swearReplace(setOutPlaceholders(sender, message, spyFormat)));
                                    plugin.getLogger().info(Utils.colorConsole(swearReplace(setOutPlaceholders(sender, message, spyFormat))));
                                }
                            }
                        }
                    }
                    localCooldowns.put(event.getPlayer().getUniqueId(), System.currentTimeMillis());
                    return;
                }
                else {
                    for (Player player : Bukkit.getOnlinePlayers()){
                        if (sender.getLocation().distance(player.getLocation()) <= config.getInt("chat.local.range")){
                            player.sendMessage(setOutPlaceholders(sender, message, localFormat));
                            plugin.getLogger().info(Utils.color("[CHAT] " + setOutPlaceholders(sender, message, localFormat)));
                        }
                        if (player != sender){
                            if (player.hasPermission("achat.spy")){
                                if (player.hasPermission("achat.spy.on")){
                                    player.sendMessage(setOutPlaceholders(sender, message, spyFormat));
                                }
                            }
                        }
                    }
                    localCooldowns.put(event.getPlayer().getUniqueId(), System.currentTimeMillis());
                }

            }
            else {
                sender.sendMessage(Utils.color(messages.getString("cooldown")));
            }
        }

    }
    private String setOutPlaceholders(Player player, String message, String format){
        String replace = Utils.color(format, player).replace("{player}", Utils.color(player.getName()))
                .replace("{message}", Utils.color(message));

        return replace;
    }
    private String setOutPlaceholders(Player spyPlayer,Player sender, Player received, String message, String format){
        String replace = Utils.color(format, spyPlayer).replace("{player}", received.getName())
                .replace("{sender}", sender.getName()).replace("{message}", message);
        return replace;
    }

    private boolean hasGlobalCooldown(Player player){
        UUID uuid = player.getUniqueId();
        long currentTime = System.currentTimeMillis();
        if (globalCooldowns.containsKey(uuid)){
            long lastUse = globalCooldowns.get(uuid);
            if (currentTime - lastUse < config.getInt("chat.global.cooldown") * 1000L){
                return true;
            }
            else {
                globalCooldowns.remove(uuid);
            }
        }
        return false;
    }
    private boolean hasLocalCooldown(Player player){
        UUID uuid = player.getUniqueId();
        long currentTime = System.currentTimeMillis();
        if (localCooldowns.containsKey(uuid)){
            long lastUse = localCooldowns.get(uuid);
            if (currentTime - lastUse < config.getInt("chat.local.cooldown") * 1000L){
                return true;
            }
            else {
                globalCooldowns.remove(uuid);
            }
        }
        return false;
    }
    private String swearReplace(String message){
        String result = message;
        for (String line : swears.getStringList("words")){
            if (result.toLowerCase().contains(line.toLowerCase())){
                result = result.replaceAll("(?i)" + Pattern.quote(line), config.getString("chat.swear", "***"));
            }
        }
        return result;
    }

}
