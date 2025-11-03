package ru.bagalast.aChat;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class ConfigManager {
    private final AChat plugin;
    private File configFile;
    private File messagesFile;
    private File swearWordsFile;
    private FileConfiguration config;
    private FileConfiguration messages;
    private FileConfiguration swears;

    public ConfigManager(AChat plugin) {
        this.plugin = plugin;
        load();
    }

    private void load(){
        File dataFolder = plugin.getDataFolder();
        if (!dataFolder.exists()){
            dataFolder.mkdirs();
        }
        configFile = new File(dataFolder, "config.yml");
        messagesFile = new File(dataFolder, "messages.yml");
        swearWordsFile = new File(dataFolder, "swear_words.yml");

        if (!configFile.exists()){
            plugin.saveResource("config.yml", false);
        }
        if (!messagesFile.exists()){
            plugin.saveResource("messages.yml", false);
        }
        if (!swearWordsFile.exists()){
            plugin.saveResource("swear_words.yml", false);
        }
        config = YamlConfiguration.loadConfiguration(configFile);
        messages = YamlConfiguration.loadConfiguration(messagesFile);
        swears = YamlConfiguration.loadConfiguration(swearWordsFile);
        plugin.getLogger().info("Конфиги загружены");
    }
    public FileConfiguration getConfig(){
        return config;
    }
    public FileConfiguration getMessages(){
        return messages;
    }
    public FileConfiguration getSwears(){
        return swears;
    }
}
