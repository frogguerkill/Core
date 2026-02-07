package core.comandos;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandSpeed implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        // Apenas jogadores
        if (!(sender instanceof Player)) {
            sender.sendMessage("Este comando é restrito a jogadores.");
            return true;
        }

        Player player = (Player) sender;

        // Permissão base
        if (!player.hasPermission("plugin.speed")) {
            player.sendMessage(ChatColor.RED +
                    "Você não tem permissão para usar este comando.");
            return true;
        }

        // /speed
        if (args.length == 0) {
            resetSpeed(player);
            player.sendMessage(ChatColor.YELLOW +
                    "Velocidade de voo e corrida normalizadas!");
            return true;
        }

        // /speed <0-10>
        float speed;
        try {
            speed = Float.parseFloat(args[0]) / 10.0F;
        } catch (NumberFormatException e) {
            player.sendMessage(ChatColor.RED +
                    "A velocidade deve ser um número entre 0 e 10.");
            return true;
        }

        if (speed < 0.0F || speed > 1.0F) {
            player.sendMessage(ChatColor.RED +
                    "A velocidade deve estar entre 0 e 10.");
            return true;
        }

        // /speed <0-10>
        if (args.length == 1) {
            applySpeed(player, player, speed, args[0]);
            return true;
        }

        // /speed <0-10> <nick>
        if (args.length == 2) {

            if (!player.hasPermission("plugin.speed.other")) {
                player.sendMessage(ChatColor.RED +
                        "Você não pode alterar a velocidade de outros jogadores.");
                return true;
            }

            Player target = Bukkit.getPlayer(args[1]);

            if (target == null) {
                player.sendMessage(ChatColor.RED +
                        "Jogador não encontrado ou offline.");
                return true;
            }

            applySpeed(player, target, speed, args[0]);
            return true;
        }

        // Uso incorreto
        player.sendMessage(ChatColor.RED +
                "Uso correto: /speed [0-10] [nick]");
        return true;
    }

    private void resetSpeed(Player player) {
        player.setWalkSpeed(0.2F);
        player.setFlySpeed(0.1F);
    }

    private void applySpeed(Player sender, Player target, float speed, String raw) {

        if (target.isFlying()) {
            target.setFlySpeed(speed);
            target.sendMessage(ChatColor.YELLOW +
                    "Velocidade de voo alterada para " + raw + ".");
        } else {
            target.setWalkSpeed(speed);
            target.sendMessage(ChatColor.YELLOW +
                    "Velocidade de corrida alterada para " + raw + ".");
        }

        if (!sender.equals(target)) {
            sender.sendMessage(ChatColor.YELLOW +
                    "Velocidade de " + target.getName() +
                    " alterada para " + raw + ".");
        }
    }
}
