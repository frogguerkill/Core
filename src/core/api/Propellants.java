package core.api;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import core.Main;

import java.util.concurrent.TimeUnit;

public class Propellants {

    public enum BoostType {

        RED(Material.REDSTONE_BLOCK, Color.RED),
        BLUE(Material.LAPIS_BLOCK, Color.BLUE),
        GREEN(Material.EMERALD_BLOCK, Color.GREEN),
        BROWN(Material.BEDROCK, Color.fromRGB(92, 64, 51));

        private final Material material;
        private final Color color;

        BoostType(Material material, Color color) {
            this.material = material;
            this.color = color;
        }

        public Material getMaterial() {
            return material;
        }

        public Color getColor() {
            return color;
        }

        public static BoostType getBoost(Material material) {
            for (BoostType type : values()) {
                if (type.material == material) {
                    return type;
                }
            }
            return null;
        }

        public void display(Player player) {

            if (!Cooldowns.hasEnded(player.getName(), "propellants-particles")) {
                return;
            }

            Cooldowns.init(player.getName(), "propellants-particles", 1L, TimeUnit.SECONDS);

            new BukkitRunnable() {

                int ticks = 0;

                @Override
                public void run() {
                    if (ticks >= 10 || !player.isOnline()) {
                        cancel();
                        return;
                    }

                    Location loc = player.getLocation().add(0, 0.1, 0);

                    // Fumaça
                    player.getWorld().spawnParticle(
                            Particle.SMOKE,
                            loc,
                            10,
                            0.2, 0.2, 0.2
                    );

                    // REDSTONE colorido (vermelho)
                    Particle.DustOptions dust =
                            new Particle.DustOptions(color, 1.0f);

                    player.getWorld().spawnParticle(
                            Particle.DAMAGE_INDICATOR,
                            loc,
                            10,
                            0.2, 0.2, 0.2,
                            dust
                    );

                    ticks++;
                }
            }.runTaskTimer(Main.getInstance(), 0L, 2L);
        }
    }
}
