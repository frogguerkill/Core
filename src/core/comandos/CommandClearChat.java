package core.comandos;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandClearChat implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player)) {
            sender.sendMessage("Este comando é restrito a jogadores.");
            return true;
        }

        Player p = (Player) sender;

        if (!p.hasPermission("admin.clearchat")) {
            p.sendMessage(ChatColor.RED + "Você não tem permissão para usar este comando.");
            return true;
        }

        // Limpa o chat para todos
        for (Player online : Bukkit.getOnlinePlayers()) {
            for (int i = 0; i < 120; i++) {
                online.sendMessage(" ");
            }
            online.sendMessage(ChatColor.YELLOW + "O chat foi limpo por " + p.getName() + ".");
        }

        return true;
    }
}
