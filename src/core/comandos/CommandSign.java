package core.comandos;

import org.bukkit.ChatColor;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandSign implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        // Apenas jogadores
        if (!(sender instanceof Player)) {
            sender.sendMessage("Este comando é restrito a jogadores!");
            return true;
        }

        Player player = (Player) sender;

        // Permissão
        if (!player.hasPermission("plugin.sign")) {
            player.sendMessage(ChatColor.RED + "Você não tem permissão para usar este comando.");
            return true;
        }

        // Uso correto
        if (args.length < 2) {
            player.sendMessage(ChatColor.RED + "Use: /sign <linha 1-4> <texto>");
            return true;
        }

        // Linha
        int line;
        try {
            line = Integer.parseInt(args[0]) - 1;
        } catch (NumberFormatException e) {
            player.sendMessage(ChatColor.RED + "A linha deve ser um número entre 1 e 4.");
            return true;
        }

        if (line < 0 || line > 3) {
            player.sendMessage(ChatColor.RED + "A linha deve ser 1, 2, 3 ou 4.");
            return true;
        }

        // Bloco alvo (1.20 correto)
        Block block = player.getTargetBlockExact(5);

        if (block == null || !Tag.SIGNS.isTagged(block.getType())) {
            player.sendMessage(ChatColor.RED + "Você não está olhando para uma placa!");
            return true;
        }

        Sign sign = (Sign) block.getState();

        // Texto
        String text = String.join(" ", args)
                .substring(args[0].length() + 1);

        text = ChatColor.translateAlternateColorCodes('&', text);

        sign.setLine(line, text);
        sign.update(true);

        player.sendMessage(ChatColor.YELLOW +
                "Linha " + (line + 1) + " alterada para: " +
                ChatColor.GRAY + text);

        return true;
    }
}

