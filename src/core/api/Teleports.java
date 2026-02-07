package core.api;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;

import core.Main;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Teleports {

    /* ========================= */
    /* ===== TELEPORT ========= */
    /* ========================= */

    public static void teleportPlayer(Player player, String teleport, boolean message) {
        teleport = teleport.toLowerCase();

        if (!existsPoint(teleport)) {
            player.sendMessage("§cO teleporte '" + teleport + "' não foi definido.");
            return;
        }

        Location loc = getPoint(teleport);
        if (loc == null || loc.getWorld() == null) {
            player.sendMessage("§cO mundo deste teleporte não está disponível.");
            return;
        }

        player.teleport(loc, PlayerTeleportEvent.TeleportCause.PLUGIN);

        if (message) {
            player.sendMessage("§aTeleportado para §f\"" + teleport + "\"§a.");
        }
    }

    public static void teleportPlayer(Player player, boolean message, String... teleports) {
        if (teleports.length == 0) return;

        String randomTp = teleports[new Random().nextInt(teleports.length)];
        teleportPlayer(player, randomTp, message);
    }

    /* ========================= */
    /* ===== CRUD ============= */
    /* ========================= */

    public static void insertPoint(String name, Location loc) {
        FileConfiguration file = Main.getInstance().getConfig();
        name = name.toLowerCase();

        file.set("Teleports." + name + ".x", loc.getX());
        file.set("Teleports." + name + ".y", loc.getY());
        file.set("Teleports." + name + ".z", loc.getZ());
        file.set("Teleports." + name + ".world", loc.getWorld().getName());
        file.set("Teleports." + name + ".yaw", loc.getYaw());
        file.set("Teleports." + name + ".pitch", loc.getPitch());

        Main.getInstance().saveConfig();
    }

    public static void removePoint(String name) {
        FileConfiguration file = Main.getInstance().getConfig();
        name = name.toLowerCase();

        file.set("Teleports." + name, null);
        Main.getInstance().saveConfig();
    }

    /* ========================= */
    /* ===== GETTERS ========== */
    /* ========================= */

    public static List<String> getPoints() {
        FileConfiguration file = Main.getInstance().getConfig();
        ConfigurationSection section = file.getConfigurationSection("Teleports");

        List<String> points = new ArrayList<>();
        if (section == null) return points;

        points.addAll(section.getKeys(false));
        return points;
    }

    public static boolean existsPoint(String name) {
        FileConfiguration file = Main.getInstance().getConfig();
        return file.contains("Teleports." + name.toLowerCase());
    }

    public static Location getPoint(String name) {
        FileConfiguration file = Main.getInstance().getConfig();
        name = name.toLowerCase();

        if (!file.contains("Teleports." + name)) return null;

        World world = Bukkit.getWorld(file.getString("Teleports." + name + ".world"));
        if (world == null) return null;

        double x = file.getDouble("Teleports." + name + ".x");
        double y = file.getDouble("Teleports." + name + ".y");
        double z = file.getDouble("Teleports." + name + ".z");
        float yaw = (float) file.getDouble("Teleports." + name + ".yaw");
        float pitch = (float) file.getDouble("Teleports." + name + ".pitch");

        return new Location(world, x, y, z, yaw, pitch);
    }
}
