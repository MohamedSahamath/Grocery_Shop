package lk.ijse.sfafoodshop.dao;

import lk.ijse.sfafoodshop.model.User;
import lk.ijse.sfafoodshop.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuthDAO {
    public User login(String username, String password) throws Exception {
        String adminSql = "SELECT full_name, username FROM admin WHERE username = ? AND password = ?";
        String employeeSql = "SELECT full_name, username, job_role FROM employee WHERE username = ? AND password = ?";
        try (Connection connection = DBConnection.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(adminSql)) {
                statement.setString(1, username);
                statement.setString(2, password);
                ResultSet resultSet = statement.executeQuery();
                if (resultSet.next()) {
                    return new User(resultSet.getString("full_name"), resultSet.getString("username"), "Admin");
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(employeeSql)) {
                statement.setString(1, username);
                statement.setString(2, password);
                ResultSet resultSet = statement.executeQuery();
                if (resultSet.next()) {
                    return new User(resultSet.getString("full_name"), resultSet.getString("username"), resultSet.getString("job_role"));
                }
            }
        }
        return null;
    }
}
