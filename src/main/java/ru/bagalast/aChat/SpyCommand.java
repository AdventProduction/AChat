package ru.bagalast.aChat;

import net.luckperms.api.node.Node;
import net.luckperms.api.node.types.PermissionNode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class SpyCommand implements TabExecutor {

    private final AChat plugin;
    private LuckPermsManager luckPermsManager;
    private ConfigManager configManager;
    private FileConfiguration config;
    private FileConfiguration messages;

    public SpyCommand(AChat plugin) {
        this.plugin = plugin;
        this.luckPermsManager = plugin.getLuckPermsManager();
        this.configManager = plugin.getConfigManager();
        this.config = configManager.getConfig();
        this.messages = configManager.getMessages();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        Player player = (Player) sender;
        if (args[0].equalsIgnoreCase("on")){
            if (sender.hasPermission("achat.spy")){
                luckPermsManager.getApi().getUserManager().loadUser(player.getUniqueId()).thenAcceptAsync(user -> {
                    Node node = PermissionNode.builder("achat.spy.on").value(true).build();
                    user.data().add(node);
                    luckPermsManager.getApi().getUserManager().saveUser(user);
                });
                sender.sendMessage(Utils.color(messages.getString("spy-on")));
            }
            else {
                sender.sendMessage(Utils.color(messages.getString("no-permission")));
            }
        }
        else if (args[0].equalsIgnoreCase("off")){
            if (sender.hasPermission("achat.spy")){
                luckPermsManager.getApi().getUserManager().loadUser(player.getUniqueId()).thenAcceptAsync(user -> {
                    Node node = PermissionNode.builder("achat.spy.on").value(true).build();
                    user.data().remove(node);
                    luckPermsManager.getApi().getUserManager().saveUser(user);
                });
                sender.sendMessage(Utils.color(messages.getString("spy-off")));
            }
        }
        else {
            sendListMessage((Player) sender, messages.getStringList("help-spy"));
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
            list.add("on");
            list.add("off");
        }
        return list;
    }
}
