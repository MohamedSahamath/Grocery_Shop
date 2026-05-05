package lk.ijse.sfafoodshop.util;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/sfa_food_shop_db";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "S@hamath2001";

    private DBConnection() {
    }

    public static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
