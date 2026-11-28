import java.sql.*;

public class LoginDemo {
    public static boolean unsafeLogin(String username, String password) throws SQLException {
        String sql = "SELECT user_id FROM users WHERE username='" + username +
                     "' AND password='" + password + "'";
        try (Connection c = DriverManager.getConnection(DatabaseConfig.URL, DatabaseConfig.USER, DatabaseConfig.PASSWORD);
             Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            return rs.next();
        }
    }
    public static boolean safeLogin(String username, String password) throws SQLException {
        String sql = "SELECT user_id FROM users WHERE username=? AND password=?";
        try (Connection c = DriverManager.getConnection(DatabaseConfig.URL, DatabaseConfig.USER, DatabaseConfig.PASSWORD);
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username); ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }
}
