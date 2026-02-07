package core.comandos;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import core.api.Teleports;

public class CommandPoint implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {


        // Permissão
        if (!(sender instanceof Player) || !sender.hasPermission("group.admin")) {
            sender.sendMessage("§cVocê precisa ser Admin ou superior para usar este comando.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length < 1) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {

            /* ===================== */
            /* ===== ADD =========== */
            /* ===================== */
            case "add": {
                if (args.length < 2) {
                    sender.sendMessage("§cUse: /point add <nome>");
                    return true;
                }

                String name = args[1].toLowerCase();
                boolean exists = Teleports.existsPoint(name);

                Teleports.insertPoint(name, player.getLocation());

                sender.sendMessage(
                        exists
                                ? "§ePoint §f" + name + " §ere-definido com sucesso."
                                : "§aPoint §f" + name + " §adefinido com sucesso."
                );
                break;
            }

            /* ===================== */
            /* ===== REMOVE ======== */
            /* ===================== */
            case "remove": {
                if (args.length < 2) {
                    sender.sendMessage("§cUse: /point remove <nome>");
                    return true;
                }

                String name = args[1].toLowerCase();

                if (!Teleports.existsPoint(name)) {
                    sender.sendMessage("§cEsse point não existe.");
                    return true;
                }

                Teleports.removePoint(name);
                sender.sendMessage("§aPoint §f" + name + " §aremovido com sucesso.");
                break;
            }

            /* ===================== */
            /* ===== LIST ========== */
            /* ===================== */
            case "list": {
                List<String> points = Teleports.getPoints();

                if (points.isEmpty()) {
                    sender.sendMessage("§eNenhum point definido no momento.");
                    return true;
                }

                sender.sendMessage("§6Lista de points:");
                for (String s : points) {
                    Location loc = Teleports.getPoint(s);
                    if (loc == null) continue;

                    sender.sendMessage(
                            "§e- §f" + s +
                                    " §7(" +
                                    loc.getBlockX() + ", " +
                                    loc.getBlockY() + ", " +
                                    loc.getBlockZ() +
                                    " | " + loc.getWorld().getName() +
                                    ")"
                    );
                }
                break;
            }

            /* ===================== */
            /* ===== TELEPORT ====== */
            /* ===================== */
            default: {
                String name = args[0].toLowerCase();

                if (!Teleports.existsPoint(name)) {
                    sender.sendMessage("§cEsse point não existe.");
                    return true;
                }

                player.teleport(Teleports.getPoint(name));
                sender.sendMessage("§aTeleportado para §f" + name + "§a.");
                break;
            }
        }
		return false;
    }

    /* ===================== */
    /* ===== COMANDO HELP ========== */
    /* ===================== */

    private void sendHelp(CommandSender sender) {
    	sender.sendMessage("");
        sender.sendMessage("§6/point add <nome>");
        sender.sendMessage("§6/point remove <nome>");
        sender.sendMessage("§6/point list");
        sender.sendMessage("§6/point <nome>");
        sender.sendMessage("");
    }
}
