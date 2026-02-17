package core.commands;

import core.Main;
import core.util.MessageManager;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

import java.util.Map;

/**
 * Command to heal players (health and food)
 */
public class CommandHeal extends BaseCommand {

    public CommandHeal(Main plugin) {
        super(plugin);
    }

    @Override
    protected void execute(Player player, String[] args) {
        // /heal - heal self
        if (args.length == 0) {
            healPlayer(player, player);
            return;
        }

        // /heal <player> - heal other player
        if (args.length == 1) {
            if (!hasOtherPermission(player, "core.heal")) {
                messages.send(player, "no-permission");
                return;
            }

            Player target = getPlayerArgument(player, args, 0);
            if (target == null) {
                return;
            }

            healPlayer(player, target);
            return;
        }

        sendUsage(player, "/heal [player]");
    }

    @Override
    protected void executeConsole(org.bukkit.command.CommandSender sender, String[] args) {
        if (args.length != 1) {
            sendUsage(sender, "/heal <player>");
            return;
        }

        Player target = getPlayerArgument(sender, args, 0);
        if (target == null) {
            return;
        }

        healPlayer(sender, target);
    }

    @Override
    protected boolean requiresPlayer() {
        return false;
    }

    @Override
    protected String getPermission() {
        return "core.heal";
    }

    /**
     * Heals a target player
     * @param sender Who executed the command
     * @param target Target player
     */
    private void healPlayer(org.bukkit.command.CommandSender sender, Player target) {
        // Restore health
        double maxHealth = target.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
        target.setHealth(maxHealth);
        
        // Restore food
        target.setFoodLevel(20);
        target.setSaturation(20.0f);
        
        // Clear fire
        target.setFireTicks(0);

        if (sender.equals(target)) {
            messages.send(sender, "heal.healed");
        } else {
            Map<String, String> placeholders = MessageManager.placeholder("player", target.getName());
            messages.send(sender, "heal.healed-other", placeholders);
            messages.send(target, "heal.healed");
        }
    }
}
