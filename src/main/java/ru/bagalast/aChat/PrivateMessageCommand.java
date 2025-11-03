package ru.bagalast.aChat;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class PrivateMessageCommand implements TabExecutor {

    private final AChat plugin;
    private LuckPermsManager luckPermsManager;
    private ConfigManager configManager;
    private FileConfiguration config;
    private FileConfiguration messages;

    public PrivateMessageCommand(AChat plugin) {
        this.plugin = plugin;
        this.luckPermsManager = plugin.getLuckPermsManager();
        this.configManager = plugin.getConfigManager();
        this.config = configManager.getConfig();
        this.messages = configManager.getMessages();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        Player player = (Player) sender;
        String senderFormat = config.getString("chat.private.formats.sender");
        String receiverFormat = config.getString("chat.private.formats.receiver");
        String spyFormat = config.getString("chat.spy.formats.private");
        if (!player.hasPermission("achat.private-messages")){
            player.sendMessage(Utils.color(messages.getString("no-permission")));
            return true;
        }
        Player received = Bukkit.getPlayer(args[0]);
        if (received == player){
            player.sendMessage(Utils.color(messages.getString("message-error")));
            return true;
        }
        if (received != null){
            StringBuilder sb = new StringBuilder();
            for (int i = 1; i < args.length; i++){
                sb.append(args[i]);
                if (i != args.length - 1){
                    sb.append(" ");
                }
            }
            String message = sb.toString();
            if (!message.isEmpty()){
                player.sendMessage(setOutPlaceholders(received, message, senderFormat));
                received.sendMessage(setOutPlaceholders(player, message, receiverFormat));
                plugin.putReply(player,received);
                for (Player spy : Bukkit.getOnlinePlayers()){
                    if (spy != player && spy != received){
                        if (spy.hasPermission("achat.spy.on")){
                            spy.sendMessage(setOutPlaceholders(spy, player, received,message, spyFormat));
                        }
                    }
                }
            }
            else {
                sendListMessage((Player) sender, messages.getStringList("help-private"));
            }
        }
        else {
            sender.sendMessage(Utils.color(messages.getString("player-not-find")));
        }
        return true;
    }

    private void sendListMessage(Player player, List<String> list){
        if (!list.isEmpty()){
            for (String line : list){
                player.sendMessage(Utils.color(line));
            }
        }
    }
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        List<String> list = new ArrayList<>();
        if (args.length == 1){
            for (Player player : Bukkit.getOnlinePlayers()){
                list.add(player.getName());
            }
        }
        if (args.length == 2){
            list.add("{message}");
        }
        return list;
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
}
