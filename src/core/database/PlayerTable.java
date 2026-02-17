package core.database;

import java.sql.*;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * Manages player data in the MySQL database.
 * Uses proper resource management and prepared statements.
 */
public class PlayerTable {

    private final MySQL mysql;
    private final Logger logger;

    public PlayerTable(MySQL mysql, Logger logger) {
        this.mysql = mysql;
        this.logger = logger;
    }

    /**
     * Creates the players table if it doesn't exist
     */
    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS players (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "uuid VARCHAR(36) NOT NULL UNIQUE," +
                "nick VARCHAR(16) NOT NULL," +
                "first_login TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "invites INT DEFAULT 0," +
                "chat_color VARCHAR(5) DEFAULT '&7'," +
                "INDEX idx_uuid (uuid)" +
                ")";

        try (Connection conn = mysql.getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.executeUpdate(sql);
            logger.info("Players table initialized successfully!");
            
        } catch (SQLException e) {
            logger.severe("Failed to create players table: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Checks if a player exists in the database
     * @param uuid Player's UUID
     * @return true if player exists
     */
    public boolean exists(UUID uuid) {
        String sql = "SELECT 1 FROM players WHERE uuid = ? LIMIT 1";
        
        try (Connection conn = mysql.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, uuid.toString());
            
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
            
        } catch (SQLException e) {
            logger.warning("Error checking if player exists: " + e.getMessage());
            return false;
        }
    }

    /**
     * Inserts a new player into the database
     * @param nick Player's nickname
     * @param uuid Player's UUID
     * @return true if insertion was successful
     */
    public boolean insertPlayer(String nick, UUID uuid) {
        String sql = "INSERT INTO players (uuid, nick) VALUES (?, ?)";
        
        try (Connection conn = mysql.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, uuid.toString());
            ps.setString(2, nick);
            
            int affectedRows = ps.executeUpdate();
            
            if (affectedRows > 0) {
                logger.info("New player registered: " + nick + " (" + uuid + ")");
                return true;
            }
            
        } catch (SQLException e) {
            logger.warning("Error inserting player: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }

    /**
     * Gets the chat color for a player
     * @param uuid Player's UUID
     * @return Chat color code (default: &7)
     */
    public String getColor(UUID uuid) {
        String sql = "SELECT chat_color FROM players WHERE uuid = ?";
        
        try (Connection conn = mysql.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, uuid.toString());
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("chat_color");
                }
            }
            
        } catch (SQLException e) {
            logger.warning("Error getting chat color: " + e.getMessage());
        }
        
        return "&7"; // Default color
    }

    /**
     * Sets the chat color for a player
     * @param uuid Player's UUID
     * @param color Color code to set
     * @return true if update was successful
     */
    public boolean setColor(UUID uuid, String color) {
        String sql = "UPDATE players SET chat_color = ? WHERE uuid = ?";
        
        try (Connection conn = mysql.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, color);
            ps.setString(2, uuid.toString());
            
            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            logger.warning("Error setting chat color: " + e.getMessage());
            return false;
        }
    }

    /**
     * Gets the number of invites for a player
     * @param uuid Player's UUID
     * @return Number of invites (default: 0)
     */
    public int getInvites(UUID uuid) {
        String sql = "SELECT invites FROM players WHERE uuid = ?";
        
        try (Connection conn = mysql.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, uuid.toString());
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("invites");
                }
            }
            
        } catch (SQLException e) {
            logger.warning("Error getting invites: " + e.getMessage());
        }
        
        return 0;
    }

    /**
     * Sets the number of invites for a player
     * @param uuid Player's UUID
     * @param invites Number of invites to set
     * @return true if update was successful
     */
    public boolean setInvites(UUID uuid, int invites) {
        String sql = "UPDATE players SET invites = ? WHERE uuid = ?";
        
        try (Connection conn = mysql.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, invites);
            ps.setString(2, uuid.toString());
            
            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            logger.warning("Error setting invites: " + e.getMessage());
            return false;
        }
    }

    /**
     * Adds invites to a player
     * @param uuid Player's UUID
     * @param amount Amount to add (can be negative to subtract)
     * @return true if update was successful
     */
    public boolean addInvites(UUID uuid, int amount) {
        String sql = "UPDATE players SET invites = invites + ? WHERE uuid = ?";
        
        try (Connection conn = mysql.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, amount);
            ps.setString(2, uuid.toString());
            
            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            logger.warning("Error adding invites: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates player nickname (in case of name change)
     * @param uuid Player's UUID
     * @param newNick New nickname
     * @return true if update was successful
     */
    public boolean updateNickname(UUID uuid, String newNick) {
        String sql = "UPDATE players SET nick = ? WHERE uuid = ?";
        
        try (Connection conn = mysql.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, newNick);
            ps.setString(2, uuid.toString());
            
            int affectedRows = ps.executeUpdate();
            
            if (affectedRows > 0) {
                logger.info("Updated nickname for " + uuid + " to " + newNick);
                return true;
            }
            
        } catch (SQLException e) {
            logger.warning("Error updating nickname: " + e.getMessage());
        }
        
        return false;
    }

    /**
     * Gets first login timestamp for a player
     * @param uuid Player's UUID
     * @return Timestamp or null if not found
     */
    public Timestamp getFirstLogin(UUID uuid) {
        String sql = "SELECT first_login FROM players WHERE uuid = ?";
        
        try (Connection conn = mysql.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, uuid.toString());
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getTimestamp("first_login");
                }
            }
            
        } catch (SQLException e) {
            logger.warning("Error getting first login: " + e.getMessage());
        }
        
        return null;
    }
}
