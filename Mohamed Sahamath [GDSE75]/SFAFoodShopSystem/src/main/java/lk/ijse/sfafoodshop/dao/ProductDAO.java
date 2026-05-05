package lk.ijse.sfafoodshop.dao;

import lk.ijse.sfafoodshop.model.Product;
import lk.ijse.sfafoodshop.util.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    public void saveOrMergeProduct(Product product) throws Exception {
        String findSql = "SELECT product_id FROM product WHERE product_name = ? AND supplier_id = ?";
        String insertSql = "INSERT INTO product (product_name, supplier_id, buying_price, selling_price, quantity, buying_date) VALUES (?, ?, ?, ?, ?, ?)";
        String updateSql = "UPDATE product SET buying_price = ?, selling_price = ?, quantity = quantity + ?, buying_date = ? WHERE product_id = ?";
        try (Connection connection = DBConnection.getConnection()) {
            try (PreparedStatement findStatement = connection.prepareStatement(findSql)) {
                findStatement.setString(1, product.getProductName());
                findStatement.setInt(2, product.getSupplierId());
                ResultSet resultSet = findStatement.executeQuery();
                if (resultSet.next()) {
                    try (PreparedStatement updateStatement = connection.prepareStatement(updateSql)) {
                        updateStatement.setDouble(1, product.getBuyingPrice());
                        updateStatement.setDouble(2, product.getSellingPrice());
                        updateStatement.setInt(3, product.getQuantity());
                        updateStatement.setDate(4, Date.valueOf(product.getBuyingDate()));
                        updateStatement.setInt(5, resultSet.getInt("product_id"));
                        updateStatement.executeUpdate();
                    }
                } else {
                    try (PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {
                        insertStatement.setString(1, product.getProductName());
                        insertStatement.setInt(2, product.getSupplierId());
                        insertStatement.setDouble(3, product.getBuyingPrice());
                        insertStatement.setDouble(4, product.getSellingPrice());
                        insertStatement.setInt(5, product.getQuantity());
                        insertStatement.setDate(6, Date.valueOf(product.getBuyingDate()));
                        insertStatement.executeUpdate();
                    }
                }
            }
        }
    }
    public void updateProduct(Product product) throws Exception {
        String sql = "UPDATE product SET product_name = ?, supplier_id = ?, buying_price = ?, selling_price = ?, quantity = ?, buying_date = ? WHERE product_id = ?";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, product.getProductName());
            statement.setInt(2, product.getSupplierId());
            statement.setDouble(3, product.getBuyingPrice());
            statement.setDouble(4, product.getSellingPrice());
            statement.setInt(5, product.getQuantity());
            statement.setDate(6, Date.valueOf(product.getBuyingDate()));
            statement.setInt(7, product.getProductId());
            statement.executeUpdate();
        }
    }
    public void deleteProduct(int productId) throws Exception {
        String sql = "DELETE FROM product WHERE product_id = ?";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            statement.executeUpdate();
        }
    }
    public Product findById(int productId) throws Exception {
        String sql = """
                SELECT p.product_id, p.product_name, p.supplier_id, s.supplier_name, p.buying_price, p.selling_price, p.quantity, p.buying_date
                FROM product p JOIN supplier s ON p.supplier_id = s.supplier_id WHERE p.product_id = ?
                """;
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return new Product(resultSet.getInt("product_id"), resultSet.getString("product_name"), resultSet.getInt("supplier_id"),
                        resultSet.getString("supplier_name"), resultSet.getDouble("buying_price"), resultSet.getDouble("selling_price"),
                        resultSet.getInt("quantity"), resultSet.getDate("buying_date").toLocalDate());
            }
        }
        return null;
    }
    public List<Product> getAllProducts() throws Exception {
        List<Product> products = new ArrayList<>();
        String sql = """
                SELECT p.product_id, p.product_name, p.supplier_id, s.supplier_name, p.buying_price, p.selling_price, p.quantity, p.buying_date
                FROM product p JOIN supplier s ON p.supplier_id = s.supplier_id ORDER BY p.product_id DESC
                """;
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                products.add(new Product(resultSet.getInt("product_id"), resultSet.getString("product_name"), resultSet.getInt("supplier_id"),
                        resultSet.getString("supplier_name"), resultSet.getDouble("buying_price"), resultSet.getDouble("selling_price"),
                        resultSet.getInt("quantity"), resultSet.getDate("buying_date").toLocalDate()));
            }
        }
        return products;
    }
    public void reduceStock(Connection connection, int productId, int quantity) throws Exception {
        String sql = "UPDATE product SET quantity = quantity - ? WHERE product_id = ? AND quantity >= ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setInt(2, productId);
            statement.setInt(3, quantity);
            int affected = statement.executeUpdate();
            if (affected == 0) {
                throw new IllegalStateException("Not enough stock for product ID " + productId);
            }
        }
    }
}
