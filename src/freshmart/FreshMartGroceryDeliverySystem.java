package freshmart;

import freshmart.database.DBConnection;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Application entry point.
 * Same idea as SmartStayHotelBookingSystem in CW1:
 * the main class sits in the root package, not inside a "main" folder.
 */
public class FreshMartGroceryDeliverySystem {

    public static void main(String[] args) {
        System.out.println("FreshMart Grocery Delivery System");
        System.out.println("Testing MySQL connection...");

        if (!DBConnection.testConnection()) {
            System.out.println("FAILED: Could not connect to freshmart_db on localhost:3307");
            System.out.println("Check that MariaDB/MySQL is running and database/schema is created.");
            return;
        }

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement()) {

            DatabaseMetaData metaData = connection.getMetaData();
            System.out.println("CONNECTED");
            System.out.println("Product : " + metaData.getDatabaseProductName());
            System.out.println("Version : " + metaData.getDatabaseProductVersion());
            System.out.println("URL     : " + metaData.getURL());

            try (ResultSet rs = statement.executeQuery(
                    "SELECT COUNT(*) AS category_count FROM categories")) {
                if (rs.next()) {
                    System.out.println("Categories loaded: " + rs.getInt("category_count"));
                }
            }
        } catch (Exception ex) {
            System.err.println("Connected, but query failed: " + ex.getMessage());
            System.err.println("Run database/freshmart_schema.sql if tables are missing.");
        }
    }
}
