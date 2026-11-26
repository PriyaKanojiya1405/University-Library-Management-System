
import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection getConnection() {

        Connection con = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            String dbUrl = System.getenv("DB_URL");
            String dbUser = System.getenv("DB_USER");
            String dbPassword = System.getenv("DB_PASSWORD");

            if (dbUrl == null || dbUser == null || dbPassword == null) {
                throw new Exception("Database environment variables are missing!");
            }

            con = DriverManager.getConnection(
                dbUrl,
                dbUser,
                dbPassword
            );

            System.out.println("Database Connected Successfully!");

        } catch (Exception e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }

        return con;
    }
}
