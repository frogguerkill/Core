package core.api;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import org.bukkit.entity.Player;

import java.util.concurrent.TimeUnit;

public class Cooldowns {

    private static final Table<String, String, Long> cooldowns = HashBasedTable.create();

    public static void init(Player player, String key, long delay, TimeUnit unit) {
        init(player.getName(), key, delay, unit);
    }

    public static void init(String playerName, String key, long delay, TimeUnit unit) {
        cooldowns.put(playerName, key, System.currentTimeMillis() + unit.toMillis(delay));
    }

    public static boolean hasEnded(String playerName, String key) {
        if (!cooldowns.contains(playerName, key)) return true;

        if (cooldowns.get(playerName, key) <= System.currentTimeMillis()) {
            cooldowns.remove(playerName, key);
            return true;
        }

        return false;
    }

    public static boolean hasEnded(Player player, String key) {
        return hasEnded(player.getName(), key);
    }

    public static boolean remove(String playerName, String key) {
        if (cooldowns.contains(playerName, key)) {
            cooldowns.remove(playerName, key);
            return true;
        }
        return false;
    }

    public static long getMillisLeft(String playerName, String key) {
        if (!cooldowns.contains(playerName, key)) return 0L;

        long expire = cooldowns.get(playerName, key);
        if (expire <= System.currentTimeMillis()) {
            cooldowns.remove(playerName, key);
            return 0L;
        }

        return expire - System.currentTimeMillis();
    }

    public static int getSecondsLeft(String playerName, String key) {
        return (int) TimeUnit.MILLISECONDS.toSeconds(getMillisLeft(playerName, key)) + 1;
    }

    public static void reset() {
        cooldowns.clear();
    }

    public static String getTimeLeft(String playerName, String key) {
        int totalSeconds = getSecondsLeft(playerName, key);
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;

        StringBuilder sb = new StringBuilder();
        if (hours > 0) sb.append(hours).append("h ");
        if (minutes > 0) sb.append(minutes).append("m ");
        if (seconds > 0 || sb.length() == 0) sb.append(seconds).append("s");

        return sb.toString();
    }
}
