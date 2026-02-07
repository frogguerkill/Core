package core.comandos;

import java.util.Arrays;
import java.util.stream.Collectors;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class CommandEnchant implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Este comando é apenas para jogadores.");
            return true;
        }

        if (!player.hasPermission("core.enchant")) {
            player.sendMessage(ChatColor.RED + "Você não tem permissão para usar este comando.");
            return true;
        }

        if (args.length != 2) {
            player.sendMessage(ChatColor.RED + "Uso correto: /enchant <encantamento> <nível>");
            return true;
        }

        ItemStack item = player.getInventory().getItemInMainHand();
        if (item == null || item.getType().isAir()) {
            player.sendMessage(ChatColor.RED + "Você precisa estar segurando um item.");
            return true;
        }

        String enchantName = args[0].toLowerCase();

        Enchantment enchantment = Enchantment.getByKey(NamespacedKey.minecraft(enchantName));
        if (enchantment == null) {
            player.sendMessage(ChatColor.RED + "Encantamento inválido.");
            player.sendMessage(ChatColor.GRAY + "Disponíveis:");
            player.sendMessage(ChatColor.GRAY + getAllEnchants());
            return true;
        }

        int level;
        try {
            level = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            player.sendMessage(ChatColor.RED + "O nível precisa ser um número.");
            return true;
        }

        if (level <= 0) {
            player.sendMessage(ChatColor.RED + "O nível deve ser maior que zero.");
            return true;
        }

        item.addUnsafeEnchantment(enchantment, level);

        player.sendMessage(ChatColor.YELLOW + "Item encantado com "
                + ChatColor.GOLD + enchantment.getKey().getKey().toUpperCase()
                + ChatColor.YELLOW + " nível " + level + ".");

        return true;
    }

    private String getAllEnchants() {
        return Arrays.stream(Enchantment.values())
                .map(e -> e.getKey().getKey())
                .sorted()
                .collect(Collectors.joining(", "));
    }
}

