package core.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySQL {

    private static Connection connection;

    private final String host;
    private final String database;
    private final String user;
    private final String password;
    private final int port;

    public MySQL(String host, int port, String database, String user, String password) {
        this.host = host;
        this.port = port;
        this.database = database;
        this.user = user;
        this.password = password;
    }

    public void connect() throws SQLException {
        if (isConnected()) return;

        connection = DriverManager.getConnection(
                "jdbc:mysql://" + host + ":" + port + "/" + database +
                        "?useSSL=false&autoReconnect=true",
                user,
                password
        );
    }

    public void disconnect() {
        if (!isConnected()) return;
        try {
            connection.close();
        } catch (SQLException ignored) {}
    }

    public boolean isConnected() {
        return connection != null;
    }

    public static Connection getConnection() {
        return connection;
    }
}
