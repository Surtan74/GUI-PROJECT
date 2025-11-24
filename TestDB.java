import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TestDB {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/attendance_db";
        String user = "root";
        String password = ""; // change this if your root user has a password

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println(" Connected successfully!");
        } catch (SQLException e) {
            System.out.println(" Connection failed!");
            e.printStackTrace();
        }
    }
}

