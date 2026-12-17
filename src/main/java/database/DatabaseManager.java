package database; // Passe deinen Paketnamen an!

import model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;

public class DatabaseManager {

    // Erstellt die Datei "users.db"
    private static final String DB_URL = "jdbc:sqlite:users.db";

    // 1. Verbindung aufbauen
    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    // 2. Tabelle erstellen & Standard-Admin anlegen
    public static void initDatabase() {
        String createTableSQL = """
            CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT NOT NULL UNIQUE, password_hash TEXT NOT NULL, role TEXT NOT NULL, passkey_pin TEXT);
            """;

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createTableSQL);

            // Standard-Admin anlegen
            if (!userExists("admin")) {
                registerUser("admin", "admin123", "ADMIN", "1234");
                System.out.println("Standard-Admin erstellt (admin / admin123 / PIN: 1234)");
            }
            if (!userExists("user")) {
            registerUser("user", "user123", "USER", "1234");}
            System.out.println("Standard-User erstellt (user / user123 / PIN: 1234)");

        } catch (SQLException e) {
            System.err.println("Fehler beim Initialisieren der DB: " + e.getMessage());
        }
    }

    // 3. Prüfen, gibt es den User bereits?
    public static boolean userExists(String username) {
        String sql = "SELECT id FROM users WHERE username = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            return rs.next(); // true, wenn ein Treffer gefunden wurde
        } catch (SQLException e) {
            return false;
        }
    }

    // 4. Neuen Benutzer registrieren
    public static boolean registerUser(String username, String plainPassword, String role, String passkeyPin) {
        if (userExists(username)) {
            return false; // Benutzername bereits vergeben
        }

        // Passwort mit BCrypt verschlüsseln
        String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());

        String sql = "INSERT INTO users(username, password_hash, role, passkey_pin) VALUES(?, ?, ?, ?)";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, hashedPassword);
            pstmt.setString(3, role);
            pstmt.setString(4, passkeyPin);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Registrierungsfehler: " + e.getMessage());
            return false;
        }
    }

    // 5. Klassischer Login
    public static User loginUser(String username, String plainPassword) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                // Passwort mit dem gespeicherten Hash vergleichen
                if (BCrypt.checkpw(plainPassword, storedHash)) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("role"),
                            rs.getString("passkey_pin")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Login-Fehler: " + e.getMessage());
        }
        return null; // Login fehlgeschlagen
    }

    // 6. Passkey-Login (Simulation über Username + PIN)
    public static User loginWithPasskey(String username, String pin) {
        String sql = "SELECT * FROM users WHERE username = ? AND passkey_pin = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, pin);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getString("passkey_pin")
                );
            }
        } catch (SQLException e) {
            System.err.println("Passkey-Fehler: " + e.getMessage());
        }
        return null;
    }

    public static boolean updatePasskeyPin(int userId, String newPin) {
        String sql = "UPDATE users SET passkey_pin = ? WHERE id = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newPin);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Fehler beim Speichern der Passkey-PIN: " + e.getMessage());
            return false;
        }
    }
}
