package core.comandos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandFakes implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        // Permissão
        if (!sender.hasPermission("core.fakes")) {
            sender.sendMessage("§cVocê precisa do grupo Admin ou superior para usar este comando.");
            return true;
        }

        Map<String, List<String>> cache = new HashMap<>();

        // Agrupa jogadores por IP
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getAddress() == null) continue;

            String ip = p.getAddress().getHostString();
            List<String> players = cache.getOrDefault(ip, new ArrayList<String>());
            players.add(p.getName());
            cache.put(ip, players);
        }

        int duplicados = 0;
        for (List<String> list : cache.values()) {
            if (list.size() > 1) duplicados++;
        }

        if (duplicados == 0) {
            sender.sendMessage("§aNenhum jogador com IP duplicado no momento.");
            return true;
        }

        sender.sendMessage("§eJogadores com IP duplicado (" + duplicados + "):");
        sender.sendMessage("§7----------------------------------");

        for (Map.Entry<String, List<String>> entry : cache.entrySet()) {
            List<String> list = entry.getValue();
            if (list.size() < 2) continue;

            String principal = list.get(0);
            List<String> fakes = list.subList(1, list.size());

            sender.sendMessage("§f" + principal + " §7-> §c" + String.join(", ", fakes));
        }

        sender.sendMessage("§7----------------------------------");
        return true;
    }
}
