package core.comandos;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import core.api.PermissionGroup;

public class CommandDesencantar implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player)) {
            sender.sendMessage("Este comando é apenas para jogadores.");
            return true;
        }

        Player player = (Player) sender;
        ItemStack item = player.getInventory().getItemInHand();

        if (!PermissionGroup.VIP.hasPermission(player)) {
            player.sendMessage(PermissionGroup.VIP.getNoPermissionMessage());
            return true;
        }

        if (item == null || item.getType() == Material.AIR) {
            player.sendMessage(ChatColor.RED + "Você não possui nenhum item em sua mão.");
            return true;
        }

        if (item.getEnchantments().isEmpty()) {
            player.sendMessage("Este item não possui encantamentos.");
            return true;
        }

        for (Enchantment enchantment : item.getEnchantments().keySet()) {
            item.removeEnchantment(enchantment);
        }

        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0F, 2.0F);
        player.sendMessage(ChatColor.GREEN + "Os encantamentos do item foram removidos com sucesso.");
        return true;
    }
}
