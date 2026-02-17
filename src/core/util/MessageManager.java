package core.util;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.Map;

/**
 * Centralized message management system.
 * Handles all plugin messages with color support and placeholders.
 */
public class MessageManager {

    private final FileConfiguration config;
    private final String prefix;
    private final Map<String, String> messages;

    public MessageManager(FileConfiguration config) {
        this.config = config;
        this.prefix = colorize(config.getString("messages.prefix", "&8[&6Core&8]&r "));
        this.messages = new HashMap<>();
        loadMessages();
    }

    /**
     * Loads all messages from configuration
     */
    private void loadMessages() {
        // Common messages
        messages.put("no-permission", config.getString("messages.no-permission", "&cYou do not have permission."));
        messages.put("player-not-found", config.getString("messages.player-not-found", "&cPlayer not found."));
        messages.put("player-only", config.getString("messages.player-only", "&cThis command is for players only."));
        messages.put("invalid-usage", config.getString("messages.invalid-usage", "&cInvalid usage!"));
        messages.put("cooldown", config.getString("messages.cooldown", "&cWait {time}!"));

        // Fly messages
        messages.put("fly.enabled", config.getString("messages.fly.enabled", "&aFly enabled!"));
        messages.put("fly.disabled", config.getString("messages.fly.disabled", "&cFly disabled!"));
        messages.put("fly.enabled-other", config.getString("messages.fly.enabled-other", "&aFly enabled for {player}!"));
        messages.put("fly.disabled-other", config.getString("messages.fly.disabled-other", "&cFly disabled for {player}!"));

        // Heal messages
        messages.put("heal.healed", config.getString("messages.heal.healed", "&aYou have been healed!"));
        messages.put("heal.healed-other", config.getString("messages.heal.healed-other", "&a{player} healed!"));

        // Speed messages
        messages.put("speed.changed", config.getString("messages.speed.changed", "&aSpeed set to {speed}!"));
        messages.put("speed.changed-other", config.getString("messages.speed.changed-other", "&aSpeed set to {speed} for {player}!"));
        messages.put("speed.invalid-value", config.getString("messages.speed.invalid-value", "&cSpeed must be 1-10!"));

        // Teleport messages
        messages.put("teleport.success", config.getString("messages.teleport.success", "&aTeleported to {location}!"));
        messages.put("teleport.cooldown", config.getString("messages.teleport.cooldown", "&cWait {time}!"));

        // Clear messages
        messages.put("clear.cleared", config.getString("messages.clear.cleared", "&aInventory cleared!"));
        messages.put("clear.cleared-other", config.getString("messages.clear.cleared-other", "&aInventory cleared for {player}!"));

        // Chat messages
        messages.put("clearchat.cleared", config.getString("messages.clearchat.cleared", "&aChat cleared by {player}!"));
    }

    /**
     * Gets a message by key
     * @param key Message key
     * @return Colorized message
     */
    public String getMessage(String key) {
        return colorize(messages.getOrDefault(key, "&cMessage not found: " + key));
    }

    /**
     * Gets a message with placeholders replaced
     * @param key Message key
     * @param placeholders Placeholder map
     * @return Colorized message with placeholders
     */
    public String getMessage(String key, Map<String, String> placeholders) {
        String message = getMessage(key);
        
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            message = message.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        
        return message;
    }

    /**
     * Gets a message with a single placeholder
     * @param key Message key
     * @param placeholder Placeholder key
     * @param value Placeholder value
     * @return Colorized message with placeholder
     */
    public String getMessage(String key, String placeholder, String value) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put(placeholder, value);
        return getMessage(key, placeholders);
    }

    /**
     * Sends a message with prefix to a sender
     * @param sender Command sender
     * @param key Message key
     */
    public void send(CommandSender sender, String key) {
        sender.sendMessage(prefix + getMessage(key));
    }

    /**
     * Sends a message with prefix and placeholders to a sender
     * @param sender Command sender
     * @param key Message key
     * @param placeholders Placeholder map
     */
    public void send(CommandSender sender, String key, Map<String, String> placeholders) {
        sender.sendMessage(prefix + getMessage(key, placeholders));
    }

    /**
     * Sends a message with prefix and single placeholder to a sender
     * @param sender Command sender
     * @param key Message key
     * @param placeholder Placeholder key
     * @param value Placeholder value
     */
    public void send(CommandSender sender, String key, String placeholder, String value) {
        sender.sendMessage(prefix + getMessage(key, placeholder, value));
    }

    /**
     * Sends a raw message without prefix
     * @param sender Command sender
     * @param message Raw message
     */
    public void sendRaw(CommandSender sender, String message) {
        sender.sendMessage(colorize(message));
    }

    /**
     * Gets the plugin prefix
     * @return Colorized prefix
     */
    public String getPrefix() {
        return prefix;
    }

    /**
     * Colorizes a message using & color codes
     * @param message Message to colorize
     * @return Colorized message
     */
    public static String colorize(String message) {
        if (message == null) return "";
        return ChatColor.translateAlternateColorCodes('&', message);
    }

    /**
     * Strips color codes from a message
     * @param message Message to strip
     * @return Message without color codes
     */
    public static String stripColor(String message) {
        if (message == null) return "";
        return ChatColor.stripColor(colorize(message));
    }

    /**
     * Creates a simple placeholder map
     * @param key Placeholder key
     * @param value Placeholder value
     * @return Placeholder map
     */
    public static Map<String, String> placeholder(String key, String value) {
        Map<String, String> map = new HashMap<>();
        map.put(key, value);
        return map;
    }

    /**
     * Builder for creating placeholder maps
     */
    public static class PlaceholderBuilder {
        private final Map<String, String> placeholders = new HashMap<>();

        public PlaceholderBuilder add(String key, String value) {
            placeholders.put(key, value);
            return this;
        }

        public PlaceholderBuilder add(String key, int value) {
            placeholders.put(key, String.valueOf(value));
            return this;
        }

        public PlaceholderBuilder add(String key, double value) {
            placeholders.put(key, String.valueOf(value));
            return this;
        }

        public Map<String, String> build() {
            return placeholders;
        }
    }

    /**
     * Creates a new placeholder builder
     * @return PlaceholderBuilder instance
     */
    public static PlaceholderBuilder placeholders() {
        return new PlaceholderBuilder();
    }
}
