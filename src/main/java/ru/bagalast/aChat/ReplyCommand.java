package ru.bagalast.aChat;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ReplyCommand implements TabExecutor {
    private final AChat plugin;
    private LuckPermsManager luckPermsManager;
    private ConfigManager configManager;
    private FileConfiguration config;
    private FileConfiguration messages;

    public ReplyCommand(AChat plugin) {
        this.plugin = plugin;
        this.luckPermsManager = plugin.getLuckPermsManager();
        this.configManager = plugin.getConfigManager();
        this.config = configManager.getConfig();
        this.messages = configManager.getMessages();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < args.length; i++){
            sb.append(args[i]);
            if (i != args.length - 1){
                sb.append(" ");
            }
        }
        if (!sender.hasPermission("achat.reply")){
            sender.sendMessage(Utils.color(messages.getString("no-permission")));
            return true;
        }
        Player senderP = (Player) sender;
        String message = sb.toString();
        String senderFormat = config.getString("chat.private.formats.sender");
        String receiverFormat = config.getString("chat.private.formats.receiver");
        Player replyPlayer = plugin.getReplyPlayer((Player) sender);
        String spyFormat = config.getString("chat.spy.formats.private");
        if (replyPlayer != null){
            if (!message.isEmpty()){
                senderP.sendMessage(setOutPlaceholders(replyPlayer,message,senderFormat));
                replyPlayer.sendMessage(setOutPlaceholders(senderP,message, receiverFormat));
                for (Player spy : Bukkit.getOnlinePlayers()){
                    if (spy != senderP && spy != replyPlayer){
                        if (spy.hasPermission("achat.spy.on")){
                            spy.sendMessage(setOutPlaceholders(spy, senderP, replyPlayer,message, spyFormat));
                        }
                    }
                }
            }
            else {
                sendListMessage((Player) sender, messages.getStringList("help-reply"));
                return true;
            }
        }
        else {
            sender.sendMessage(Utils.color(messages.getString("no-player-reply")));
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
    public @Nullable List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] strings) {
        return List.of();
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
