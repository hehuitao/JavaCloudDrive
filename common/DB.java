import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.util.Properties;

final class DB {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/java_cloud_drive?connectTimeout=3000&socketTimeout=8000&sslMode=REQUIRED";
    static Connection open() throws SQLException {
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(Path.of("runtime/db.properties"))) {
            props.load(in);
        } catch (IOException e) {
            throw new SQLException("Run setup.ps1 before signing in", e);
        }
        return DriverManager.getConnection(URL, props);
    }
}
