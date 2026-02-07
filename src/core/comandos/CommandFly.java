package core.comandos;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandFly implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        // Apenas jogadores
        if (!(sender instanceof Player)) {
            sender.sendMessage("Este comando é restrito a jogadores!");
            return true;
        }

        Player player = (Player) sender;

        // Permissão
        if (!player.hasPermission("plugin.fly")) {
            player.sendMessage(ChatColor.RED + "Você não tem permissão para usar este comando.");
            return true;
        }

        // Uso incorreto
        if (args.length > 1) {
            player.sendMessage(ChatColor.GOLD + "Erro! Use /fly [nick]");
            return true;
        }

        // Sem argumentos: alterna voo do próprio jogador
        if (args.length == 0) {
            toggleFly(player, player);
            return true;
        }

        // Com argumento: alterna voo de outro jogador
        Player target = Bukkit.getPlayer(args[0]);

        if (target == null) {
            player.sendMessage(ChatColor.RED + "Jogador não encontrado ou offline.");
            return true;
        }

        // Permissão extra para outros (opcional, mas recomendado)
        if (!player.hasPermission("plugin.fly.other")) {
            player.sendMessage(ChatColor.RED + "Você não pode alterar o voo de outros jogadores.");
            return true;
        }

        toggleFly(player, target);
        return true;
    }

    private void toggleFly(Player sender, Player target) {
        boolean enabled = !target.getAllowFlight();
        target.setAllowFlight(enabled);

        if (target.equals(sender)) {
            sender.sendMessage(ChatColor.GOLD +
                    "Sua habilidade de voo está agora " + (enabled ? "ligada" : "desligada") + "!");
        } else {
            sender.sendMessage(ChatColor.GOLD +
                    "Habilidade de voo de " + target.getName() +
                    " alterada para " + (enabled ? "ligada" : "desligada") + "!");
            target.sendMessage(ChatColor.GOLD +
                    "Sua habilidade de voo foi " + (enabled ? "ligada" : "desligada") + " por " + sender.getName() + "!");
        }
    }
}
