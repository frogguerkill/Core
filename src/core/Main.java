package core;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import core.api.ColorGUI;
import core.comandos.CommandClear;
import core.comandos.CommandClearChat;
import core.comandos.CommandDesencantar;
import core.comandos.CommandEnchant;
import core.comandos.CommandFakes;
import core.comandos.CommandFly;
import core.comandos.CommandGamemode;
import core.comandos.CommandHeal;
import core.comandos.CommandKillmobs;
import core.comandos.CommandPoint;
import core.comandos.CommandSign;
import core.comandos.CommandSpeed;
import core.comandos.GlobalCommands;
import core.database.MySQL;
import core.database.PlayerTable;
import core.listeners.ChatListener;
import core.listeners.ColorGUIListener;
import core.listeners.GlobalListeners;
import core.listeners.ServerEventManager;

public class Main extends JavaPlugin {

    public static Main INSTANCE;

    private MySQL mysql;
    private PlayerTable playerTable;

    @Override
    public void onEnable() {

        INSTANCE = this;
        saveDefaultConfig();

        // =========================
        // MYSQL
        // =========================
        mysql = new MySQL(
                getConfig().getString("mysql.host"),
                getConfig().getInt("mysql.port"),
                getConfig().getString("mysql.database"),
                getConfig().getString("mysql.user"),
                getConfig().getString("mysql.password")
        );

        try {
            mysql.connect();
        } catch (Exception e) {
            e.printStackTrace();
            getServer().shutdown();
            return;
        }
        
        //TreasureTable.createTable();
        //TreasurePlayerTable.createTable();

        // =========================
        // TABLE
        // =========================
        playerTable = new PlayerTable(mysql);
        playerTable.createTable();
        ServerEventManager.start();

        // =========================
        // COMMANDS
        // =========================
        getCommand("fly").setExecutor(new CommandFly());
        getCommand("sign").setExecutor(new CommandSign());
        getCommand("heal").setExecutor(new CommandHeal());
        getCommand("speed").setExecutor(new CommandSpeed());
        getCommand("fakes").setExecutor(new CommandFakes());
        getCommand("point").setExecutor(new CommandPoint());
        getCommand("clear").setExecutor(new CommandClear());
        getCommand("gm").setExecutor(new CommandGamemode());
        getCommand("cc").setExecutor(new CommandClearChat());
        getCommand("enchant").setExecutor(new CommandEnchant());
        getCommand("killmobs").setExecutor(new CommandKillmobs());
        getCommand("desencantar").setExecutor(new CommandDesencantar());

        GlobalCommands global = new GlobalCommands();
        getCommand("spawn").setExecutor(global);
        getCommand("mina").setExecutor(global);
        getCommand("terrenos").setExecutor(global);
        getCommand("arena").setExecutor(global);
        getCommand("vip").setExecutor(global);

        // =========================
        // LISTENERS (POR ÚLTIMO)
        // =========================
        getServer().getPluginManager().registerEvents(
                new GlobalListeners(this, playerTable),
                this
        );
        
        getServer().getPluginManager().registerEvents(new ColorGUIListener(playerTable), this);
        
        ChatListener chat = new ChatListener(playerTable);
        getServer().getPluginManager().registerEvents(chat, this);
        
        getCommand("g").setExecutor(chat);
        
        getCommand("cores").setExecutor((sender, cmd, label, args) -> {
            if (sender instanceof Player) {
                ((Player) sender).openInventory(ColorGUI.create());
            }
            return true;
        });
        

        getLogger().info("Plugin ativado com sucesso!");
    }

    @Override
    public void onDisable() {
        if (mysql != null) {
            mysql.disconnect();
        }
    }
    
    public PlayerTable getPlayerTable() {
        return playerTable;
    }

    public static Main getInstance() {
        return INSTANCE;
    }
}

