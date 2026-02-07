package core.comandos;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class CommandClear implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        // Apenas jogadores
        if (!(sender instanceof Player)) {
            sender.sendMessage("Este comando é apenas para jogadores.");
            return true;
        }

        Player player = (Player) sender;

        // Permissão (ajuste se quiser)
        if (!player.hasPermission("plugin.clear")) {
            player.sendMessage(ChatColor.RED + "Você não tem permissão para usar este comando.");
            return true;
        }

        // Uso incorreto
        if (args.length > 1) {
            player.sendMessage(ChatColor.RED + "Uso correto: /clear [nick]");
            return true;
        }

        // Alvo
        Player target = player;

        if (args.length == 1) {
            target = Bukkit.getPlayer(args[0]);
        }

        if (target == null) {
            player.sendMessage(ChatColor.RED + "Jogador não encontrado ou offline.");
            return true;
        }

        // Limpa inventário
        target.getInventory().clear();
        target.getEquipment().setArmorContents((ItemStack[]) null);

        // Mensagens
        target.sendMessage(ChatColor.YELLOW + "Seu inventário foi limpo com sucesso.");

        if (!target.getName().equalsIgnoreCase(player.getName())) {
            player.sendMessage(ChatColor.YELLOW +
                    "Inventário de " + target.getName() + " limpo com sucesso.");
        }

        return true;
    }
}