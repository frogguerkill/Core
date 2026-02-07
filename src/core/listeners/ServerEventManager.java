package core.listeners;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import core.Main;
import core.api.ActionBarUtil;

public class ServerEventManager {
    
    // -------------------------------
    // Fila de Mensagens Centralizada
    // -------------------------------
    private static final Queue<String> messageQueue = new LinkedList<>();
    private static final int MESSAGE_COOLDOWN_TICKS = 40; // 2 segundos entre mensagens

    // -------------------------------
    // ClearGroundEvent
    // -------------------------------
    private static final int CLEAN_INTERVAL = 300; // 5 minutos
    private static final int WARNING_BEFORE = 60;  // 1 minuto
    private static final int MAX_PER_TICK = 100;

    private static int clearTimer = 0;
    private static boolean warned1Min = false;

    // -------------------------------
    // AutoMessages
    // -------------------------------
    private static int autoMsgIndex = 0;
    private static List<String> messages;
    
    public static void start() {
        loadMessages();
        startMessageProcessor(); // Inicia o processador de fila
        startClearGroundTask();
        startYamlMessages(3); // Aumentado para 3 min para dar espaço
        startVipReminder(5);  // Aumentado para 5 min
    }

    /**
     * Processador central que envia apenas uma mensagem por vez da fila
     */
    private static void startMessageProcessor() {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!messageQueue.isEmpty()) {
                    String msg = messageQueue.poll();
                    Bukkit.broadcastMessage(msg);
                }
            }
        }.runTaskTimer(Main.getInstance(), 0L, MESSAGE_COOLDOWN_TICKS);
    }

    private static void queueBroadcast(String msg) {
        messageQueue.add(msg);
    }

    // -------------------------------
    // ClearGroundEvent
    // -------------------------------
    private static void startClearGroundTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                clearTimer++;
                int timeLeft = CLEAN_INTERVAL - clearTimer;

                // Aviso 1 minuto antes
                if (!warned1Min && timeLeft == WARNING_BEFORE) {
                    queueBroadcast("§e[Limpeza] O chão será limpo em 1 minuto!");
                    warned1Min = true;
                }

                // Contagem regressiva 3..2..1 (Apenas ActionBar para não poluir o chat)
                if (timeLeft <= 3 && timeLeft > 0) {
                    String countdown = "§eChão será limpo em §c" + timeLeft + " §esegundo(s)!";
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        ActionBarUtil.send(p, countdown);
                    }
                }

                // Limpeza
                if (clearTimer >= CLEAN_INTERVAL) {
                    queueBroadcast("§a[Limpeza] Iniciando limpeza do chão...");
                    startBatchClear();
                    clearTimer = 0;
                    warned1Min = false;
                }
            }
        }.runTaskTimer(Main.getInstance(), 0L, 20L);
    }

    private static void startBatchClear() {
        List<Entity> entitiesToRemove = new ArrayList<>();
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (entity instanceof Item || entity instanceof Arrow) {
                    entitiesToRemove.add(entity);
                }
            }
        }

        if (entitiesToRemove.isEmpty()) {
            queueBroadcast("§a[Limpeza] Nenhum item no chão para limpar.");
            return;
        }

        new BukkitRunnable() {
            int index = 0;

            @Override
            public void run() {
                int removedThisTick = 0;
                while (index < entitiesToRemove.size() && removedThisTick < MAX_PER_TICK) {
                    Entity e = entitiesToRemove.get(index);
                    if (!e.isDead()) e.remove();
                    index++;
                    removedThisTick++;
                }

                if (index >= entitiesToRemove.size()) {
                    queueBroadcast("§a[Limpeza] Foram limpos §c" + entitiesToRemove.size() + " §aitens!");
                    cancel();
                }
            }
        }.runTaskTimer(Main.getInstance(), 0L, 1L);
    }

    // -------------------------------
    // AutoMessages YAML
    // -------------------------------
    private static void loadMessages() {
        File file = new File(Main.getInstance().getDataFolder(), "autoMessages.yml");
        if (!file.exists()) return;
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        messages = config.getStringList("autoMessages");
    }

    private static void startYamlMessages(int intervalMinutes) {
        if (messages == null || messages.isEmpty()) return;

        new BukkitRunnable() {
            @Override
            public void run() {
                if (messages.isEmpty()) return;

                String msg = formatMessage(messages.get(autoMsgIndex), null);
                queueBroadcast(msg);

                autoMsgIndex++;
                if (autoMsgIndex >= messages.size()) autoMsgIndex = 0;
            }
        }.runTaskTimer(Main.getInstance(), 20L * 10, 20L * 60 * intervalMinutes);
    }

    // -------------------------------
    // VIP Reminder
    // -------------------------------
    private static void startVipReminder(int intervalMinutes) {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (!player.hasPermission("vip")) {
                        String vipMsg = "§c{player}§f, você ainda não comprou VIP! Acesse nossa loja.";
                        // Mensagens individuais não precisam de fila global, 
                        // mas vamos usar uma pequena verificação para não spammar
                        player.sendMessage(formatMessage(vipMsg, player));
                    }
                }
            }
        }.runTaskTimer(Main.getInstance(), 20L * 30, 20L * 60 * intervalMinutes);
    }

    private static String formatMessage(String msg, Player player) {
        msg = msg.replace("&", "§").replace(";", ":");
        if (player != null) msg = msg.replace("{player}", player.getName());
        return msg;
    }
}
