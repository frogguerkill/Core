package core.comandos;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandHeal implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        // Permissão
        if (!sender.hasPermission("core.heal")) {
            sender.sendMessage("§cVocê precisa do grupo Moderador ou superior para usar este comando.");
            return true;
        }

        // /heal
        if (args.length == 0) {

            if (!(sender instanceof Player)) {
                sender.sendMessage("§cEste comando só pode ser usado por jogadores.");
                return true;
            }

            Player p = (Player) sender;
            heal(p);
            p.sendMessage("§aVocê foi curado!");
            return true;
        }

        // /heal <nick>
        if (args.length == 1) {

            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage("§cJogador offline ou inexistente.");
                return true;
            }

            heal(target);
            sender.sendMessage("§aJogador §e" + target.getName() + " §afoi curado!");
            target.sendMessage("§aVocê foi curado por um moderador!");
            return true;
        }

        sender.sendMessage("§cUse: /heal ou /heal <nick>");
        return true;
    }

    /* ========================= */
    /* ===== MÉTODO HEAL ======= */
    /* ========================= */

    private void heal(Player p) {
        p.setHealth(p.getMaxHealth()); // 1.8 correto
        p.setFoodLevel(20);
        p.setFireTicks(0);
    }
}
