package core.comandos;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandGamemode implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        // Apenas jogadores
        if (!(sender instanceof Player)) {
            sender.sendMessage("Este comando é restrito a jogadores.");
            return true;
        }

        Player player = (Player) sender;

        // Permissão base
        if (!player.hasPermission("plugin.gamemode")) {
            player.sendMessage(ChatColor.RED + "Você precisa de permissão para executar este comando.");
            return true;
        }

        if (args.length > 2) {
            player.sendMessage(ChatColor.RED + "Uso correto: /gm <modo> [nick]");
            return true;
        }

        // Sem argumentos: alterna Survival <-> Creative
        if (args.length == 0) {
            toggleDefault(player);
            return true;
        }

        GameMode mode = parseGameMode(args[0]);

        if (mode == null) {
            player.sendMessage(ChatColor.RED + "Modo inválido. Use: s/0, c/1, a/2, sp/3");
            return true;
        }

        // /gm <modo>
        if (args.length == 1) {
            player.setGameMode(mode);
            player.sendMessage(ChatColor.YELLOW + "Modo de jogo alterado para " + format(mode) + ".");
            return true;
        }

        // /gm <modo> <nick>
        if (!player.hasPermission("plugin.gamemode.other")) {
            player.sendMessage(ChatColor.RED + "Você não pode alterar o modo de jogo de outros jogadores.");
            return true;
        }

        Player target = Bukkit.getPlayer(args[1]);

        if (target == null) {
            player.sendMessage(ChatColor.RED + "Jogador não encontrado ou offline.");
            return true;
        }

        target.setGameMode(mode);

        player.sendMessage(ChatColor.YELLOW + "Modo de jogo de " + target.getName() + " alterado para " + format(mode) + ".");

        target.sendMessage(ChatColor.YELLOW + "Seu modo de jogo foi alterado para " + format(mode) + " por " + player.getName() + ".");

        return true;
    }

    private void toggleDefault(Player player) {
        if (player.getGameMode() == GameMode.SURVIVAL) {
            player.setGameMode(GameMode.CREATIVE);
            player.sendMessage(ChatColor.YELLOW +
                    "Modo de jogo alterado para CRIATIVO.");
        } else {
            player.setGameMode(GameMode.SURVIVAL);
            player.sendMessage(ChatColor.YELLOW + "Modo de jogo alterado para SURVIVAL.");
        }
    }

    private GameMode parseGameMode(String arg) {
        arg = arg.toLowerCase();

        switch (arg) {
            case "0":
            case "s":
            case "survival":
                return GameMode.SURVIVAL;

            case "1":
            case "c":
            case "creative":
                return GameMode.CREATIVE;

            case "2":
            case "a":
            case "adventure":
                return GameMode.ADVENTURE;

            case "3":
            case "sp":
            case "spectator":
                return GameMode.SPECTATOR;

            default:
                return null;
        }
    }

    private String format(GameMode mode) {
        return mode.name();
    }
}