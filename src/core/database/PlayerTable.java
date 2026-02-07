package core.database;

import java.sql.*;
import java.util.UUID;

public class PlayerTable {

    private final MySQL mysql;

    public PlayerTable(MySQL mysql) {
        this.mysql = mysql;
        createTable();
    }

    @SuppressWarnings("static-access")
	public void createTable() {
        try (Statement st = mysql.getConnection().createStatement()) {
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS players (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "uuid VARCHAR(36) NOT NULL UNIQUE," +
                "nick VARCHAR(16) NOT NULL," +
                "first_login TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "invites INT DEFAULT 0," +
                "chat_color VARCHAR(5) DEFAULT '&7'" +
                ");"
            );
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /* ===================== */
    /* ===== EXISTE ======== */
    /* ===================== */

    public boolean exists(UUID uuid) {
        try (@SuppressWarnings("static-access")
		PreparedStatement ps =
             mysql.getConnection().prepareStatement(
                 "SELECT 1 FROM players WHERE uuid=?")) {

            ps.setString(1, uuid.toString());
            return ps.executeQuery().next();

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /* ===================== */
    /* ===== INSERT ======== */
    /* ===================== */

    public void insertPlayer(String nick, UUID uuid) {
        try (@SuppressWarnings("static-access")
		PreparedStatement ps =
             mysql.getConnection().prepareStatement(
                 "INSERT INTO players (uuid, nick) VALUES (?, ?)")) {

            ps.setString(1, uuid.toString());
            ps.setString(2, nick);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /* ===================== */
    /* ===== CHAT COLOR ==== */
    /* ===================== */

    public String getColor(UUID uuid) {
        try (@SuppressWarnings("static-access")
		PreparedStatement ps =
             mysql.getConnection().prepareStatement(
                 "SELECT chat_color FROM players WHERE uuid=?")) {

            ps.setString(1, uuid.toString());
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("chat_color");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "&7";
    }

    public void setColor(UUID uuid, String color) {
        try (@SuppressWarnings("static-access")
		PreparedStatement ps =
             mysql.getConnection().prepareStatement(
                 "UPDATE players SET chat_color=? WHERE uuid=?")) {

            ps.setString(1, color);
            ps.setString(2, uuid.toString());
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
