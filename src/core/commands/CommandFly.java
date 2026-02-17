package core.commands;

import core.Main;
import core.util.MessageManager;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * Command to toggle fly mode for players
 */
public class CommandFly extends BaseCommand {

    public CommandFly(Main plugin) {
        super(plugin);
    }

    @Override
    protected void execute(Player player, String[] args) {
        // /fly - toggle own fly
        if (args.length == 0) {
            toggleFly(player, player);
            return;
        }

        // /fly <player> - toggle other player's fly
        if (args.length == 1) {
            // Check permission for other players
            if (!hasOtherPermission(player, "core.fly")) {
                messages.send(player, "no-permission");
                return;
            }

            Player target = getPlayerArgument(player, args, 0);
            if (target == null) {
                return;
            }

            toggleFly(player, target);
            return;
        }

        // Invalid usage
        sendUsage(player, "/fly [player]");
    }

    @Override
    protected void executeConsole(org.bukkit.command.CommandSender sender, String[] args) {
        // Console can toggle fly for specific players
        if (args.length != 1) {
            sendUsage(sender, "/fly <player>");
            return;
        }

        Player target = getPlayerArgument(sender, args, 0);
        if (target == null) {
            return;
        }

        toggleFly(sender, target);
    }

    @Override
    protected boolean requiresPlayer() {
        return false; // Console can use this command
    }

    @Override
    protected String getPermission() {
        return "core.fly";
    }

    /**
     * Toggles fly mode for a target player
     * @param sender Who executed the command
     * @param target Target player
     */
    private void toggleFly(org.bukkit.command.CommandSender sender, Player target) {
        boolean enabled = !target.getAllowFlight();
        target.setAllowFlight(enabled);

        if (sender.equals(target)) {
            // Player toggling their own fly
            String messageKey = enabled ? "fly.enabled" : "fly.disabled";
            messages.send(sender, messageKey);
        } else {
            // Someone toggling another player's fly
            String messageKey = enabled ? "fly.enabled-other" : "fly.disabled-other";
            
            Map<String, String> placeholders = MessageManager.placeholder("player", target.getName());
            messages.send(sender, messageKey, placeholders);

            // Notify target player
            String targetMessageKey = enabled ? "fly.enabled" : "fly.disabled";
            messages.send(target, targetMessageKey);
        }
    }
}
