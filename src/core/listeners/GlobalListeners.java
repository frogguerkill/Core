package core.listeners;


import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.server.ServerListPingEvent;
import org.bukkit.util.Vector;

import core.Main;
import core.api.Propellants;
import core.api.Teleports;
import core.database.PlayerTable;

public class GlobalListeners implements Listener {

    private final Main plugin;
    private final PlayerTable table;

    public GlobalListeners(Main plugin, PlayerTable table) {
        this.plugin = plugin;
        this.table = table;
    }
    
    // 🔧 CONTROLE DIRETO NO CÓDIGO
    private static final boolean MAINTENANCE = false;
    
    @EventHandler
    public void onServerPing(ServerListPingEvent event) {

        int online = Bukkit.getOnlinePlayers().size();
        int max = Bukkit.getMaxPlayers();

        // 🔴 MANUTENÇÃO
        if (MAINTENANCE) {
            event.setMotd(
                "§c§lSERVIDOR EM MANUTENÇÃO\n" +
                "§7Voltamos em breve"
            );
            event.setMaxPlayers(0); // bloqueia entrada
            return;
        }

        // 🟡 LOTADO
        if (online >= max) {
            event.setMotd(
                "§6§lSERVIDOR LOTADO\n" +
                "§eAguarde uma vaga"
            );
            return;
        }

        // 🟢 ONLINE
        event.setMotd(
            "§a§lSERVIDOR ONLINE\n" +
            "§7Online: §f" + online + "§7/§f" + max
        );
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        event.setJoinMessage(null);

        Player player = event.getPlayer();

        // === VANISH ===
        List<String> vanishedPlayers = plugin.getConfig().getStringList("vanishedPlayers");

        for (String name : vanishedPlayers) {
            Player vanished = Bukkit.getPlayerExact(name);
            if (vanished == null) continue;

            if (!player.hasPermission("core.vanish.see")) {
                player.hidePlayer(vanished);
            }
        }
        
        Teleports.teleportPlayer(player, "spawn", false);

        // === MYSQL PLAYER REGISTER ===
        if (!table.exists(player.getUniqueId())) {
            table.insertPlayer(player.getName(), player.getUniqueId());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        event.setQuitMessage(null);
    }

    @EventHandler
    public void onExplode(EntityExplodeEvent event) {
        event.setCancelled(true);
    }
    
    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        Block block = event.getClickedBlock();
        Action action = event.getAction();
        //ItemStack item = player.getInventory().getItemInMainHand(); // 1.21 safe

        // Interação com Mesa de Encantamento
        //if (action == Action.RIGHT_CLICK_BLOCK && block != null && block.getType() == Material.ENCHANTING_TABLE) {
        //    event.setCancelled(true);
        //    CustomEnchantmentTable.execute(player);
        //}
        // Interação com pressão no chão
        if (block != null && action == Action.PHYSICAL) {
            if (block.getType() == Material.FARMLAND) {
                event.setCancelled(true); // impede quebrar farmland
            } else if (block.getType() == Material.OAK_PRESSURE_PLATE) {
                Block below = block.getRelative(0, -2, 0);
                Propellants.BoostType boostType = Propellants.BoostType.getBoost(below.getType());
                if (boostType != null) {
                    event.setCancelled(true);

                    // Aplica boost vertical
                    Vector velocity = new Vector(0, 1.3, 0); // você pode multiplicar para maior força
                    player.setVelocity(velocity);

                    player.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_BLAST, 8.0F, 8.0F);
                    boostType.display(player);
                }
            }
        }
    }
}
