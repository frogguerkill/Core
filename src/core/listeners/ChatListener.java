package core.listeners;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import core.api.ActionBarUtil;
import core.database.PlayerTable;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.cacheddata.CachedMetaData;
import net.luckperms.api.model.user.User;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;

public class ChatListener implements Listener, CommandExecutor {

    private final PlayerTable playerTable;

    private final Map<UUID, Long> localCooldown = new HashMap<>();
    private final Map<UUID, Long> globalCooldown = new HashMap<>();

    private static final long LOCAL_DELAY = 10_000;
    private static final long GLOBAL_DELAY = 15_000;

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

    public ChatListener(PlayerTable table) {
        this.playerTable = table;
    }
    
    /* ================= CHAT LOCAL ================= */

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        event.setCancelled(true);

        Player player = event.getPlayer();

        if (isCooldown(player, localCooldown, LOCAL_DELAY)) {
            ActionBarUtil.send(
                    player,
                    "§cAguarde " + getCooldown(player, localCooldown, LOCAL_DELAY) + "s para falar novamente."
            );
            return;
        }

        localCooldown.put(player.getUniqueId(), System.currentTimeMillis());

        TextComponent msg = formatMessage(player, event.getMessage(), false);

        player.spigot().sendMessage(msg);

        for (Player p : player.getWorld().getPlayers()) {
            if (p != player && p.getLocation().distance(player.getLocation()) <= 20) {
                p.spigot().sendMessage(msg);
            }
        }
    }

    /* ================= CHAT GLOBAL (/g) ================= */

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {

        if (!(sender instanceof Player)) return true;
        Player player = (Player) sender;

        if (args.length == 0) {
            player.sendMessage("§cUse /g <mensagem>");
            return true;
        }

        if (isCooldown(player, globalCooldown, GLOBAL_DELAY)) {
            ActionBarUtil.send(
                    player,
                    "§cAguarde " + getCooldown(player, globalCooldown, GLOBAL_DELAY) + "s para usar o chat global."
            );
            return true;
        }

        globalCooldown.put(player.getUniqueId(), System.currentTimeMillis());

        TextComponent msg = formatMessage(player, String.join(" ", args), true);
        Bukkit.spigot().broadcast(msg);

        return true;
    }

    /* ================= FORMATADOR ================= */

    private TextComponent formatMessage(Player sender, String message, boolean global) {

        // Prefixo do tipo de chat
        String chatPrefix = global ? "§7[G] " : "§e[L] ";

        // LuckPerms
        LuckPerms luckPerms = LuckPermsProvider.get();
        User user = luckPerms.getUserManager().getUser(sender.getUniqueId());

        String groupPrefix = "";

        if (user != null) {
            CachedMetaData meta = user.getCachedData().getMetaData();
            String lpPrefix = meta.getPrefix();

            if (lpPrefix != null && !lpPrefix.isEmpty()) {
                groupPrefix = lpPrefix.replace("&", "§");
            }
        }

        String color = getChatColor(sender);

        TextComponent base = new TextComponent(
                chatPrefix + groupPrefix + sender.getName() + "§7: "
        );

        // Hover
        base.setHoverEvent(new HoverEvent(
                HoverEvent.Action.SHOW_TEXT,
                new ComponentBuilder(
                        "§eID: §f" + sender.getUniqueId()
                                + "\n§eNick: §f" + sender.getName()
                                + "\n§aClique para mencionar"
                ).create()
        ));

        // Click
        base.setClickEvent(new ClickEvent(
                ClickEvent.Action.SUGGEST_COMMAND,
                "@" + sender.getName() + " "
        ));

        // Mensagem
        base.addExtra(buildMessage(sender, message, color));
        return base;
    }

    /* ================= MENÇÕES ================= */

    private BaseComponent buildMessage(Player sender, String message, String color) {

        TextComponent component = new TextComponent("");

        for (String word : message.split(" ")) {

            if (word.startsWith("@")) {

                Player target = Bukkit.getPlayerExact(word.substring(1));

                if (target != null) {

                    TextComponent mention = new TextComponent(word + " ");
                    mention.setColor(ChatColor.GREEN);

                    // Som de menção (1.20)
                    target.playSound(
                            target.getLocation(),
                            Sound.BLOCK_NOTE_BLOCK_PLING,
                            1.0f,
                            2.0f
                    );

                    // ActionBar
                    ActionBarUtil.send(
                            target,
                            "§aVocê foi mencionado por §f" + sender.getName()
                    );

                    component.addExtra(mention);
                    continue;
                }
            }

            component.addExtra(
                    new TextComponent(
                            ChatColor.translateAlternateColorCodes('&', color + word + " ")
                    )
            );
        }

        component.setHoverEvent(new HoverEvent(
                HoverEvent.Action.SHOW_TEXT,
                new ComponentBuilder(
                        "§7Enviado em: " + dateFormat.format(new Date())
                ).create()
        ));

        return component;
    }

    /* ================= COOLDOWN ================= */

    private boolean isCooldown(Player p, Map<UUID, Long> map, long delay) {
        return map.containsKey(p.getUniqueId()) &&
                System.currentTimeMillis() - map.get(p.getUniqueId()) < delay;
    }

    private long getCooldown(Player p, Map<UUID, Long> map, long delay) {
        long end = map.get(p.getUniqueId()) + delay;
        return Math.max(0, (end - System.currentTimeMillis()) / 1000);
    }

    /* ================= COR MYSQL ================= */

    private String getChatColor(Player player) {

        if (player.hasPermission("core.chat.color")) {
            String color = playerTable.getColor(player.getUniqueId());
            if (color != null) return color;
        }

        return "&e"; // amarelo padrão local
    }
}
