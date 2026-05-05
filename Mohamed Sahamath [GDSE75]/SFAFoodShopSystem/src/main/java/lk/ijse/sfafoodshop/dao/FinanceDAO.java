package lk.ijse.sfafoodshop.dao;

import lk.ijse.sfafoodshop.model.FinanceRow;
import lk.ijse.sfafoodshop.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FinanceDAO {
    public void refreshCurrentMonthSummary() throws Exception {
        LocalDate now = LocalDate.now();
        String month = now.getMonth().name().substring(0, 1) + now.getMonth().name().substring(1).toLowerCase();
        int year = now.getYear();
        double rent = 20000.00;
        double otherExpense = getExistingOtherExpense(month, year);
        double totalSalaryPaid = queryValue("SELECT COALESCE(SUM(amount), 0) FROM salary_payment WHERE payment_month = ? AND payment_year = ?", month, year);
        double totalIncome = queryValue("SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE MONTHNAME(order_date) = ? AND YEAR(order_date) = ?", month, year);
        double purchaseExpense = queryValue("SELECT COALESCE(SUM(buying_price * quantity), 0) FROM product WHERE MONTHNAME(buying_date) = ? AND YEAR(buying_date) = ?", month, year);
        double totalExpense = rent + otherExpense + totalSalaryPaid + purchaseExpense;
        double profit = totalIncome - totalExpense;
        upsertExpense(month, year, rent, otherExpense, totalSalaryPaid, purchaseExpense, totalExpense);
        upsertIncome(month, year, totalIncome);
        upsertProfit(month, year, totalIncome, totalExpense, profit);
    }

    private double getExistingOtherExpense(String month, int year) throws Exception {
        String sql = "SELECT other_expense FROM monthly_expense WHERE expense_month = ? AND expense_year = ?";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, month);
            statement.setInt(2, year);
            ResultSet resultSet = statement.executeQuery();
            return resultSet.next() ? resultSet.getDouble(1) : 0.0;
        }
    }

    public void updateOtherExpense(String month, int year, double otherExpense) throws Exception {
        String sql = """
                INSERT INTO monthly_expense (expense_month, expense_year, rent, other_expense, total_salary_paid, product_purchase_expense, total_expense)
                VALUES (?, ?, 20000.00, ?, 0.00, 0.00, 20000.00 + ?)
                ON DUPLICATE KEY UPDATE other_expense = VALUES(other_expense)
                """;
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, month);
            statement.setInt(2, year);
            statement.setDouble(3, otherExpense);
            statement.setDouble(4, otherExpense);
            statement.executeUpdate();
        }
        refreshCurrentMonthSummary();
    }

    private void upsertExpense(String month, int year, double rent, double otherExpense, double totalSalaryPaid, double purchaseExpense, double totalExpense) throws Exception {
        String sql = """
                INSERT INTO monthly_expense (expense_month, expense_year, rent, other_expense, total_salary_paid, product_purchase_expense, total_expense)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                rent = VALUES(rent), other_expense = VALUES(other_expense), total_salary_paid = VALUES(total_salary_paid),
                product_purchase_expense = VALUES(product_purchase_expense), total_expense = VALUES(total_expense)
                """;
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, month); statement.setInt(2, year); statement.setDouble(3, rent); statement.setDouble(4, otherExpense);
            statement.setDouble(5, totalSalaryPaid); statement.setDouble(6, purchaseExpense); statement.setDouble(7, totalExpense);
            statement.executeUpdate();
        }
    }

    private void upsertIncome(String month, int year, double totalIncome) throws Exception {
        String sql = "INSERT INTO monthly_income (income_month, income_year, total_income) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE total_income = VALUES(total_income)";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, month); statement.setInt(2, year); statement.setDouble(3, totalIncome); statement.executeUpdate();
        }
    }

    private void upsertProfit(String month, int year, double totalIncome, double totalExpense, double profitAmount) throws Exception {
        String sql = """
                INSERT INTO monthly_profit (profit_month, profit_year, total_income, total_expense, profit_amount)
                VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE total_income = VALUES(total_income), total_expense = VALUES(total_expense), profit_amount = VALUES(profit_amount)
                """;
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, month); statement.setInt(2, year); statement.setDouble(3, totalIncome); statement.setDouble(4, totalExpense); statement.setDouble(5, profitAmount); statement.executeUpdate();
        }
    }

    private double queryValue(String sql, String month, int year) throws Exception {
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, month); statement.setInt(2, year);
            ResultSet resultSet = statement.executeQuery();
            return resultSet.next() ? resultSet.getDouble(1) : 0.0;
        }
    }

    public List<FinanceRow> getExpenseRows() throws Exception {
        List<FinanceRow> rows = new ArrayList<>();
        String sql = "SELECT expense_month, expense_year, rent, other_expense, total_salary_paid, product_purchase_expense, total_expense FROM monthly_expense ORDER BY expense_year DESC, expense_id DESC";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) rows.add(new FinanceRow(resultSet.getString("expense_month"), resultSet.getInt("expense_year"), resultSet.getDouble("rent"), resultSet.getDouble("other_expense"), resultSet.getDouble("total_salary_paid"), resultSet.getDouble("product_purchase_expense"), resultSet.getDouble("total_expense")));
        }
        return rows;
    }

    public List<FinanceRow> getIncomeRows() throws Exception {
        List<FinanceRow> rows = new ArrayList<>();
        String sql = "SELECT income_month, income_year, total_income FROM monthly_income ORDER BY income_year DESC, income_id DESC";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) rows.add(new FinanceRow(resultSet.getString("income_month"), resultSet.getInt("income_year"), resultSet.getDouble("total_income"), 0, 0, 0, 0));
        }
        return rows;
    }

    public List<FinanceRow> getProfitRows() throws Exception {
        List<FinanceRow> rows = new ArrayList<>();
        String sql = "SELECT profit_month, profit_year, total_income, total_expense, profit_amount FROM monthly_profit ORDER BY profit_year DESC, profit_id DESC";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) rows.add(new FinanceRow(resultSet.getString("profit_month"), resultSet.getInt("profit_year"), resultSet.getDouble("total_income"), resultSet.getDouble("total_expense"), resultSet.getDouble("profit_amount"), 0, 0));
        }
        return rows;
    }
}
