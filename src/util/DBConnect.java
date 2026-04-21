/**
 * Manages the database connection for the Cinema Booking System.
 * Provides a single shared connection to the MySQL cinema_project database.
 * @author Lini Brennan
 * @version 1.0
 */
// import util.DBConnect; import this to get connection in other files, then call:
// Connection con = DBConnect.getConnection();
// to get the connection

package util; 

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnect 
{

    private static final String URL      = "jdbc:mysql://localhost:3306/cinema_project";
    private static final String USERNAME = "cproject";
    private static final String PASSWORD = "cproject";

    private static Connection connection = null;

    /**
     * Returns the database connection, creating it if it does not exist.
     * Uses a single shared connection across the entire application.
     * @return the active MySQL database Connection object, or null if connection failed
     */
    public static Connection getConnection() 
    {
        if (connection == null) 
        {
            try 
            {
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                System.out.println("Connected to database successfully!");
            } 
            catch (SQLException e) 
            {
                System.out.println("Failed to connect to database.");
                e.printStackTrace();
            }
        }
        return connection; 
    }
}