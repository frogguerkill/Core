package core.comandos;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import core.api.Teleports;

public class GlobalCommands implements CommandExecutor {

    /* ===================== */
    /* ===== /spawn ========= */
    /* ===================== */

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {

        if (!(sender instanceof Player)) {
            sender.sendMessage("Este comando é apenas para jogadores.");
            return true;
        }

        Player p = (Player) sender;
        Location loc = p.getLocation();
        
        switch (cmd.getName().toLowerCase()) {

            case "spawn":
                Teleports.teleportPlayer(p, "spawn", false);
                p.sendMessage("Teleportado para o spawn");
                p.getWorld().spawnParticle(Particle.PORTAL, loc.clone().add(0, 0.1, 0),20, 0.3, 0.0, 0.3,0.0);
                p.playSound(loc, Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 2.0f);
                break;

            case "mina":
                Teleports.teleportPlayer(p, "mina", false);
                break;

            case "terrenos":
                Teleports.teleportPlayer(p, "terrenos", false);
                p.sendMessage("§aVocê foi teleportado para o mundo de construção.");
                p.sendMessage("§eVocê ficará invencível por 10 segundos.");
                break;

            case "arena":
                Teleports.teleportPlayer(p, "arena", false);
                break;

            case "vip":
                if (!p.hasPermission("vip")) {
                    Teleports.teleportPlayer(p, "novip", false);
                    p.sendMessage("§cEsta área é exclusiva para jogadores VIP.");
                    return true;
                }
                Teleports.teleportPlayer(p, "vip", false);
                p.sendMessage("§aBem-vindo à área VIP!");
                break;
        }

        return true;
    }
}
