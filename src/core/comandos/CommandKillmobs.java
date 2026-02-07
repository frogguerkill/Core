package core.comandos;

import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.Effect;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class CommandKillmobs implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        // Apenas jogadores
        if (!(sender instanceof Player)) {
            sender.sendMessage("Este comando é restrito a jogadores!");
            return true;
        }

        Player player = (Player) sender;

        // Permissão
        if (!player.hasPermission("plugin.killmobs")) {
            player.sendMessage(ChatColor.RED + "Você não tem permissão para usar este comando.");
            return true;
        }

        int contador = 0;

        // Percorre chunks carregados
        for (Chunk chunk : player.getWorld().getLoadedChunks()) {
            for (Entity entity : chunk.getEntities()) {

                if (entity instanceof LivingEntity && !(entity instanceof Player)) {

                    // Efeito visual (1.8 compatível)
                    player.getWorld().playEffect(
                            entity.getLocation(),
                            Effect.SMOKE,
                            4
                    );

                    entity.remove();
                    contador++;
                }
            }
        }

        player.sendMessage(ChatColor.YELLOW +
                "Foram mortas " + contador +
                " entidades do mundo " +
                player.getWorld().getName().toUpperCase() + "!");

        return true;
    }
}
