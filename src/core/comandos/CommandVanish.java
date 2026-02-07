package core.comandos;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import core.Main;

public class CommandVanish implements CommandExecutor {

    private final Main plugin;

    public CommandVanish(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player)) {
            sender.sendMessage("Este comando é restrito a jogadores.");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("core.vanish")) {
            player.sendMessage(ChatColor.RED + "Você não tem permissão para usar este comando.");
            return true;
        }

        List<String> vanished = plugin.getConfig().getStringList("vanishedPlayers");

        if (vanished.contains(player.getName())) {
            // DESATIVAR VANISH
            vanished.remove(player.getName());
            plugin.getConfig().set("vanishedPlayers", vanished);
            plugin.saveConfig();

            for (Player online : Bukkit.getOnlinePlayers()) {
                online.showPlayer(player);
            }

            player.sendMessage(ChatColor.RED + "Vanish desativado! Agora todos podem vê-lo.");

        } else {
            // ATIVAR VANISH
            vanished.add(player.getName());
            plugin.getConfig().set("vanishedPlayers", vanished);
            plugin.saveConfig();

            for (Player online : Bukkit.getOnlinePlayers()) {
                if (!online.hasPermission("core.vanish.see")) {
                    online.hidePlayer(player);
                }
            }

            player.sendMessage(ChatColor.YELLOW + "Vanish ativado! Agora ninguém pode vê-lo.");
        }

        return true;
    }
}
