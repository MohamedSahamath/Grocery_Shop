package lk.ijse.sfafoodshop.dao;

import lk.ijse.sfafoodshop.model.Customer;
import lk.ijse.sfafoodshop.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CustomerDAO {
    public Customer findByPhone(String phoneNumber) throws Exception {
        String sql = "SELECT * FROM customer WHERE phone_number = ?";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, phoneNumber);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return new Customer(resultSet.getInt("customer_id"), resultSet.getString("customer_name"), resultSet.getString("address"), resultSet.getString("phone_number"));
            }
        }
        return null;
    }

    public int saveOrUpdate(Connection connection, Customer customer) throws Exception {
        Customer existing = null;
        String findSql = "SELECT * FROM customer WHERE phone_number = ?";
        try (PreparedStatement statement = connection.prepareStatement(findSql)) {
            statement.setString(1, customer.getPhoneNumber());
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                existing = new Customer(resultSet.getInt("customer_id"), resultSet.getString("customer_name"), resultSet.getString("address"), resultSet.getString("phone_number"));
            }
        }
        if (existing != null) {
            String updateSql = "UPDATE customer SET customer_name = ?, address = ? WHERE customer_id = ?";
            try (PreparedStatement statement = connection.prepareStatement(updateSql)) {
                statement.setString(1, customer.getCustomerName());
                statement.setString(2, customer.getAddress());
                statement.setInt(3, existing.getCustomerId());
                statement.executeUpdate();
            }
            return existing.getCustomerId();
        } else {
            String insertSql = "INSERT INTO customer (customer_name, address, phone_number) VALUES (?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(insertSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, customer.getCustomerName());
                statement.setString(2, customer.getAddress());
                statement.setString(3, customer.getPhoneNumber());
                statement.executeUpdate();
                ResultSet keys = statement.getGeneratedKeys();
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new IllegalStateException("Unable to save customer.");
    }
}
