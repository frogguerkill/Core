package core.database;

import java.util.UUID;

public class PlayerData {

    private int id;
    private String nick;
    private UUID uuid;
    private long firstLogin;
    private int invites;
    private String color;

    public PlayerData(int id, String nick, UUID uuid, long firstLogin, int invites, String color) {
        this.id = id;
        this.nick = nick;
        this.uuid = uuid;
        this.firstLogin = firstLogin;
        this.invites = invites;
        this.color = color;
    }

    public int getId() {
        return id;
    }

    public String getNick() {
        return nick;
    }

    public UUID getUuid() {
        return uuid;
    }

    public long getFirstLogin() {
        return firstLogin;
    }

    public int getInvites() {
        return invites;
    }

    public String getColor() {
        return color;
    }
}
