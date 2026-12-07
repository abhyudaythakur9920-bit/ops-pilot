package opspilot;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Properties;

/** Gives a JDBC connection to MySQL. Login details are read from config/db.properties. */
public class DBConnection {

    private static Properties props = new Properties();

    // This block runs once, when the class is first used.
    static {
        try (FileInputStream in = new FileInputStream("config/db.properties")) {
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read config/db.properties. Run the program from the OpsPilot folder.");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(props.getProperty("db.url"),
                props.getProperty("db.user"), props.getProperty("db.password"));
    }

    /** Stores 0 as NULL (used for optional foreign keys such as assigned_to). */
    public static void setIntOrNull(PreparedStatement ps, int index, int value) throws SQLException {
        if (value == 0) ps.setNull(index, Types.INTEGER);
        else ps.setInt(index, value);
    }
}
