import java.sql.*;
import java.security.GeneralSecurityException;

final class UserDao {
    static void register(String name, String password) throws SQLException, GeneralSecurityException {
        String hash = Passwords.hash(password);
        try (var db = DB.open();
             var query = db.prepareStatement("INSERT INTO users(username,password_hash) VALUES(?,?)")) {
            query.setString(1,name);
            query.setString(2,hash);
            query.executeUpdate();
        }
    }

    static Long authenticate(String name, String password) throws SQLException, GeneralSecurityException {
        try (var db = DB.open();
             var query = db.prepareStatement("SELECT user_id,password_hash FROM users WHERE username=?")) {
            query.setString(1,name);
            try (var row = query.executeQuery()) {
                if (row.next() && Passwords.matches(password,row.getString("password_hash")))
                    return row.getLong("user_id");
                return null;
            }
        }
    }
}
