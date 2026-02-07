package core.listeners;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

import core.database.PlayerTable;

public class ColorGUIListener implements Listener {

    private final PlayerTable table;

    public ColorGUIListener(PlayerTable table) {
        this.table = table;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {

        if (!(e.getWhoClicked() instanceof Player)) return;
        Player p = (Player) e.getWhoClicked();

        if (!e.getView().getTitle().equals("§8@RedeHyzen - Cores")) return;

        e.setCancelled(true);

        if (!p.hasPermission("core.chat.color")) {
            p.sendMessage("§cApenas VIP pode usar cores no chat.");
            return;
        }

        int slot = e.getRawSlot();
        String color = null;

        switch (slot) {
            case 11: color = "&f"; break;
            case 12: color = "&a"; break;
            case 13: color = "&b"; break;
            case 14: color = "&d"; break;
            case 15: color = "&c"; break;

            case 20: color = "&9"; break;
            case 21: color = "&e"; break;
            case 22: color = "&6"; break;
            case 23: color = "&7"; break;

            case 40:
                table.setColor(p.getUniqueId(), null);
                p.sendMessage("§aCor removida. Chat voltou ao padrão.");
                p.closeInventory();
                return;

            default:
                return;
        }

        table.setColor(p.getUniqueId(), color);
        p.sendMessage("§aCor do chat alterada para "
                + ChatColor.translateAlternateColorCodes('&', color + "esta cor"));
        p.closeInventory();
    }
}
