package core.commands;

import core.Main;
import core.util.MessageManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Base command class with common functionality.
 * All commands should extend this class for consistency.
 */
public abstract class BaseCommand implements CommandExecutor {

    protected final Main plugin;
    protected final MessageManager messages;

    public BaseCommand(Main plugin) {
        this.plugin = plugin;
        this.messages = plugin.getMessageManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Check if command requires player
        if (requiresPlayer() && !(sender instanceof Player)) {
            messages.send(sender, "player-only");
            return true;
        }

        // Check permission
        String permission = getPermission();
        if (permission != null && !sender.hasPermission(permission)) {
            messages.send(sender, "no-permission");
            return true;
        }

        // Execute command
        try {
            if (sender instanceof Player) {
                execute((Player) sender, args);
            } else {
                executeConsole(sender, args);
            }
        } catch (Exception e) {
            sender.sendMessage(MessageManager.colorize("&cAn error occurred executing this command."));
            plugin.getLogger().severe("Error executing command: " + e.getMessage());
            e.printStackTrace();
        }

        return true;
    }

    /**
     * Executes command for players
     * @param player Player executing the command
     * @param args Command arguments
     */
    protected abstract void execute(Player player, String[] args);

    /**
     * Executes command for console (default: same as player)
     * @param sender Command sender
     * @param args Command arguments
     */
    protected void executeConsole(CommandSender sender, String[] args) {
        sender.sendMessage(MessageManager.colorize("&cThis command cannot be executed from console."));
    }

    /**
     * Returns if this command requires a player
     * @return true if player is required
     */
    protected boolean requiresPlayer() {
        return true;
    }

    /**
     * Returns the permission required for this command
     * @return Permission string or null if no permission required
     */
    protected abstract String getPermission();

    /**
     * Sends usage message to sender
     * @param sender Command sender
     */
    protected void sendUsage(CommandSender sender, String usage) {
        messages.send(sender, "invalid-usage");
        sender.sendMessage(MessageManager.colorize("&eUsage: " + usage));
    }

    /**
     * Gets a player argument from args
     * @param sender Command sender
     * @param args Arguments
     * @param index Argument index
     * @return Player or null if not found
     */
    protected Player getPlayerArgument(CommandSender sender, String[] args, int index) {
        if (args.length <= index) {
            return null;
        }

        Player target = plugin.getServer().getPlayer(args[index]);
        
        if (target == null) {
            messages.send(sender, "player-not-found");
        }
        
        return target;
    }

    /**
     * Gets an integer argument from args
     * @param sender Command sender
     * @param args Arguments
     * @param index Argument index
     * @param min Minimum value
     * @param max Maximum value
     * @return Integer value or null if invalid
     */
    protected Integer getIntArgument(CommandSender sender, String[] args, int index, int min, int max) {
        if (args.length <= index) {
            return null;
        }

        try {
            int value = Integer.parseInt(args[index]);
            
            if (value < min || value > max) {
                sender.sendMessage(MessageManager.colorize(
                    "&cValue must be between " + min + " and " + max + "!"));
                return null;
            }
            
            return value;
            
        } catch (NumberFormatException e) {
            sender.sendMessage(MessageManager.colorize("&c'" + args[index] + "' is not a valid number!"));
            return null;
        }
    }

    /**
     * Checks if sender has permission for other players
     * @param sender Command sender
     * @param basePermission Base permission
     * @return true if has permission
     */
    protected boolean hasOtherPermission(CommandSender sender, String basePermission) {
        return sender.hasPermission(basePermission + ".other");
    }
}
