package ru.bagalast.aChat;

import net.luckperms.api.node.types.PrefixNode;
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

public class PrefixCommand implements TabExecutor {

    private final AChat plugin;
    private LuckPermsManager luckPermsManager;
    private ConfigManager configManager;
    private FileConfiguration config;
    private FileConfiguration messages;

    public PrefixCommand(AChat plugin) {
        this.plugin = plugin;
        this.luckPermsManager = plugin.getLuckPermsManager();
        this.configManager = plugin.getConfigManager();
        this.config = configManager.getConfig();
        this.messages = configManager.getMessages();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        if (args[0].equalsIgnoreCase("set")){
            if (args[1] != null){
                if (sender.hasPermission("achat.prefix.set")){
                    if (!isSwearSymbols(Utils.color(args[1]))){
                        if (!isMaxSymbols(Utils.color(args[1]))){
                            setPrefix((Player) sender, args[1]);
                            sender.sendMessage(Utils.color(messages.getString("prefix-set").replace("{prefix}", Utils.color(args[1]))));
                        }
                        else {
                            sender.sendMessage(Utils.color(messages.getString("prefix-max-symbols-error")));
                        }
                    }
                    else {
                        sender.sendMessage(Utils.color(messages.getString("swear-prefix-error")));
                    }
                }
                else {
                    sender.sendMessage(Utils.color(messages.getString("no-permission")));
                }
            }
            else {
                sendListMessage((Player) sender, messages.getStringList("help-prefix"));
            }
        }
        else if (args[0].equalsIgnoreCase("reset")){
            if (sender.hasPermission("achat.prefix.reset")){
                resetPrefix((Player) sender);
                sender.sendMessage(Utils.color(messages.getString("prefix-reset")));
            }
        }
        else {
            sendListMessage((Player) sender, messages.getStringList("help-prefix"));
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
            list.add("set");
            list.add("reset");
        }
        if (args.length == 2){
            list.add("{prefix}");
        }
        return list;
    }

    private boolean isMaxSymbols(String prefix){
        int maxSymbols = config.getInt("prefix.max-symbols");
        if (prefix.length() <= maxSymbols){
            return false;
        }
        return true;
    }

    private boolean isSwearSymbols(String prefix){
        String line = config.getString("prefix.swear-symbols");
        char[] chars = line.toLowerCase().toCharArray();
        char[] charsPrefix = prefix.toLowerCase().toCharArray();
        for (char ch : chars){
            for (char ch1 : charsPrefix){
                if (ch == ch1){
                    return true;
                }
            }
        }
        return false;
    }

    private void setPrefix(Player player, String prefix){
        luckPermsManager.getApi().getUserManager().loadUser(player.getUniqueId()).thenAcceptAsync((user) -> {
            user.data().clear((node) -> {
                return node instanceof PrefixNode;
            });
            PrefixNode prefixNode = (PrefixNode) PrefixNode.builder(prefix.replace("_", " "), 454545).build();
            user.data().add(prefixNode);
            luckPermsManager.getApi().getUserManager().saveUser(user);
        });
    }
    private void resetPrefix(Player player){
        luckPermsManager.getApi().getUserManager().loadUser(player.getUniqueId()).thenAcceptAsync((user) -> {
            user.data().clear((node) -> {
                return node instanceof PrefixNode;
            });
            luckPermsManager.getApi().getUserManager().saveUser(user);
        });
    }
}
