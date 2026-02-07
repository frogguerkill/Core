package core.api;

import org.bukkit.entity.Player;

public enum PermissionGroup {

    VIP("plugin.vip", "§cVocê não tem permissão para isso.");

    private final String permission;
    private final String noPermissionMessage;

    PermissionGroup(String permission, String noPermissionMessage) {
        this.permission = permission;
        this.noPermissionMessage = noPermissionMessage;
    }

    public boolean hasPermission(Player player) {
        return player.hasPermission(permission);
    }

    public String getNoPermissionMessage() {
        return noPermissionMessage;
    }
}