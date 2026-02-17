package core;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import core.api.ColorGUI;
import core.commands.CommandFly;
import core.commands.CommandHeal;
import core.comandos.*;
import core.database.MySQL;
import core.database.PlayerTable;
import core.listeners.ChatListener;
import core.listeners.ColorGUIListener;
import core.listeners.GlobalListeners;
import core.listeners.ServerEventManager;
import core.util.MessageManager;

/**
 * Main plugin class for Core
 * Handles plugin initialization, configuration, and component management
 */
public class Main extends JavaPlugin {

    // Singleton instance
    private static Main instance;

    // Core components
    private MySQL mysql;
    private PlayerTable playerTable;
    private MessageManager messageManager;

    @Override
    public void onEnable() {
        instance = this;
        
        long startTime = System.currentTimeMillis();
        getLogger().info("========================================");
        getLogger().info("  Core Plugin v2.0");
        getLogger().info("  Initializing...");
        getLogger().info("========================================");

        // Load configuration
        saveDefaultConfig();
        
        // Initialize message manager
        messageManager = new MessageManager(getConfig());
        getLogger().info("✓ Message system loaded");

        // Initialize database
        if (!initializeDatabase()) {
            getLogger().severe("Failed to initialize database! Shutting down...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // Initialize player table
        playerTable = new PlayerTable(mysql, getLogger());
        playerTable.createTable();
        getLogger().info("✓ Database tables initialized");

        // Start event manager
        ServerEventManager.start();
        getLogger().info("✓ Event manager started");

        // Register commands
        registerCommands();
        getLogger().info("✓ Commands registered");

        // Register event listeners
        registerListeners();
        getLogger().info("✓ Event listeners registered");

        long loadTime = System.currentTimeMillis() - startTime;
        getLogger().info("========================================");
        getLogger().info("  Core Plugin enabled successfully!");
        getLogger().info("  Load time: " + loadTime + "ms");
        getLogger().info("========================================");
    }

    @Override
    public void onDisable() {
        getLogger().info("========================================");
        getLogger().info("  Core Plugin v2.0");
        getLogger().info("  Shutting down...");
        getLogger().info("========================================");

        // Disconnect database
        if (mysql != null && mysql.isConnected()) {
            mysql.disconnect();
            getLogger().info("✓ Database connection closed");
        }

        getLogger().info("========================================");
        getLogger().info("  Core Plugin disabled successfully!");
        getLogger().info("========================================");
    }

    /**
     * Initializes database connection
     * @return true if successful
     */
    private boolean initializeDatabase() {
        try {
            getLogger().info("Connecting to MySQL database...");
            
            // Create MySQL instance from config
            mysql = MySQL.fromConfig(getConfig(), getLogger());
            mysql.connect();
            
            return true;
            
        } catch (Exception e) {
            getLogger().severe("========================================");
            getLogger().severe("  DATABASE CONNECTION FAILED!");
            getLogger().severe("========================================");
            getLogger().severe("Error: " + e.getMessage());
            e.printStackTrace();
            getLogger().severe("========================================");
            getLogger().severe("  Please check your database settings");
            getLogger().severe("  in config.yml and try again.");
            getLogger().severe("========================================");
            return false;
        }
    }

    /**
     * Registers all plugin commands
     */
    private void registerCommands() {
        // New refactored commands
        getCommand("fly").setExecutor(new CommandFly(this));
        getCommand("heal").setExecutor(new CommandHeal(this));
        
        // Legacy commands (to be refactored)
        getCommand("sign").setExecutor(new CommandSign());
        getCommand("speed").setExecutor(new CommandSpeed());
        getCommand("fakes").setExecutor(new CommandFakes());
        getCommand("point").setExecutor(new CommandPoint());
        getCommand("clear").setExecutor(new CommandClear());
        getCommand("gm").setExecutor(new CommandGamemode());
        getCommand("cc").setExecutor(new CommandClearChat());
        getCommand("enchant").setExecutor(new CommandEnchant());
        getCommand("killmobs").setExecutor(new CommandKillmobs());
        getCommand("desencantar").setExecutor(new CommandDesencantar());

        // Global teleport commands
        GlobalCommands global = new GlobalCommands();
        getCommand("spawn").setExecutor(global);
        getCommand("mina").setExecutor(global);
        getCommand("terrenos").setExecutor(global);
        getCommand("arena").setExecutor(global);
        getCommand("vip").setExecutor(global);

        // Color selection command
        getCommand("cores").setExecutor((sender, cmd, label, args) -> {
            if (sender instanceof Player) {
                ((Player) sender).openInventory(ColorGUI.create());
            } else {
                sender.sendMessage(MessageManager.colorize("&cThis command is for players only!"));
            }
            return true;
        });
    }

    /**
     * Registers all event listeners
     */
    private void registerListeners() {
        // Global listeners
        getServer().getPluginManager().registerEvents(
                new GlobalListeners(this, playerTable),
                this
        );

        // Color GUI listener
        getServer().getPluginManager().registerEvents(
                new ColorGUIListener(playerTable),
                this
        );

        // Chat listener (also handles /g command)
        ChatListener chatListener = new ChatListener(playerTable);
        getServer().getPluginManager().registerEvents(chatListener, this);
        getCommand("g").setExecutor(chatListener);
    }

    // ============================================
    // GETTERS
    // ============================================

    /**
     * Gets the plugin instance
     * @return Plugin instance
     */
    public static Main getInstance() {
        return instance;
    }

    /**
     * Gets the MySQL instance
     * @return MySQL instance
     */
    public MySQL getMySQL() {
        return mysql;
    }

    /**
     * Gets the player table
     * @return PlayerTable instance
     */
    public PlayerTable getPlayerTable() {
        return playerTable;
    }

    /**
     * Gets the message manager
     * @return MessageManager instance
     */
    public MessageManager getMessageManager() {
        return messageManager;
    }
}
