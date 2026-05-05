package lk.ijse.sfafoodshop.dao;

import lk.ijse.sfafoodshop.model.Supplier;
import lk.ijse.sfafoodshop.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class SupplierDAO {
    public void saveSupplier(Supplier supplier) throws Exception {
        String sql = "INSERT INTO supplier (supplier_name, address, phone_number) VALUES (?, ?, ?)";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, supplier.getSupplierName());
            statement.setString(2, supplier.getAddress());
            statement.setString(3, supplier.getPhoneNumber());
            statement.executeUpdate();
        }
    }
    public void updateSupplier(Supplier supplier) throws Exception {
        String sql = "UPDATE supplier SET supplier_name = ?, address = ?, phone_number = ? WHERE supplier_id = ?";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, supplier.getSupplierName());
            statement.setString(2, supplier.getAddress());
            statement.setString(3, supplier.getPhoneNumber());
            statement.setInt(4, supplier.getSupplierId());
            statement.executeUpdate();
        }
    }
    public void deleteSupplier(int supplierId) throws Exception {
        String sql = "DELETE FROM supplier WHERE supplier_id = ?";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, supplierId);
            statement.executeUpdate();
        }
    }
    public List<Supplier> getAllSuppliers() throws Exception {
        List<Supplier> suppliers = new ArrayList<>();
        String sql = "SELECT * FROM supplier ORDER BY supplier_id DESC";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                suppliers.add(new Supplier(resultSet.getInt("supplier_id"), resultSet.getString("supplier_name"), resultSet.getString("address"), resultSet.getString("phone_number")));
            }
        }
        return suppliers;
    }
}
