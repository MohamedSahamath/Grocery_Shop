package lk.ijse.sfafoodshop.dao;

import lk.ijse.sfafoodshop.model.CartItem;
import lk.ijse.sfafoodshop.model.Customer;
import lk.ijse.sfafoodshop.util.DBConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDAO {
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final ProductDAO productDAO = new ProductDAO();


    public int placeOrder(Customer customer, List<CartItem> items) throws Exception {
        double totalAmount = 0.0;
        for (CartItem item : items) {
            totalAmount += item.getLineTotal();
        }
        return placeOrder(customer, items, totalAmount);
    }

    public int placeOrder(Customer customer, List<CartItem> items, double totalAmount) throws Exception {
        String orderSql = "INSERT INTO orders (customer_id, order_date, total_amount) VALUES (?, ?, ?)";
        String itemSql = "INSERT INTO order_item (order_id, product_id, quantity, unit_price, line_total) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int customerId = customerDAO.saveOrUpdate(connection, customer);
                int orderId;
                try (PreparedStatement orderStatement = connection.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                    orderStatement.setInt(1, customerId);
                    orderStatement.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                    orderStatement.setDouble(3, totalAmount);
                    orderStatement.executeUpdate();
                    ResultSet resultSet = orderStatement.getGeneratedKeys();
                    if (!resultSet.next()) throw new SQLException("Unable to create order.");
                    orderId = resultSet.getInt(1);
                }
                try (PreparedStatement itemStatement = connection.prepareStatement(itemSql)) {
                    for (CartItem item : items) {
                        productDAO.reduceStock(connection, item.getProductId(), item.getQuantity());
                        itemStatement.setInt(1, orderId);
                        itemStatement.setInt(2, item.getProductId());
                        itemStatement.setInt(3, item.getQuantity());
                        itemStatement.setDouble(4, item.getUnitPrice());
                        itemStatement.setDouble(5, item.getLineTotal());
                        itemStatement.addBatch();
                    }
                    itemStatement.executeBatch();
                }
                connection.commit();
                return orderId;
            } catch (Exception e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }
}
