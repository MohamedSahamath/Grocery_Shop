package lk.ijse.sfafoodshop.dao;

import lk.ijse.sfafoodshop.model.Employee;
import lk.ijse.sfafoodshop.model.PendingEmployeeRequest;
import lk.ijse.sfafoodshop.util.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {
    public void savePendingRequest(PendingEmployeeRequest request) throws Exception {
        String sql = "INSERT INTO pending_employee_request (full_name, job_role, address, phone_number, username, password) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, request.getFullName());
            statement.setString(2, request.getJobRole());
            statement.setString(3, request.getAddress());
            statement.setString(4, request.getPhoneNumber());
            statement.setString(5, request.getUsername());
            statement.setString(6, request.getPassword());
            statement.executeUpdate();
        }
    }

    public boolean canResetPassword(String username, String phoneNumber) throws Exception {
        String sql = "SELECT employee_id FROM employee WHERE username = ? AND phone_number = ?";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, phoneNumber);
            ResultSet resultSet = statement.executeQuery();
            return resultSet.next();
        }
    }

    public void updatePassword(String username, String phoneNumber, String newPassword) throws Exception {
        String sql = "UPDATE employee SET password = ? WHERE username = ? AND phone_number = ?";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, newPassword);
            statement.setString(2, username);
            statement.setString(3, phoneNumber);
            statement.executeUpdate();
        }
    }

    public List<PendingEmployeeRequest> getAllPendingRequests() throws Exception {
        List<PendingEmployeeRequest> requests = new ArrayList<>();
        String sql = "SELECT * FROM pending_employee_request ORDER BY request_id DESC";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                requests.add(new PendingEmployeeRequest(
                        resultSet.getInt("request_id"),
                        resultSet.getString("full_name"),
                        resultSet.getString("job_role"),
                        resultSet.getString("address"),
                        resultSet.getString("phone_number"),
                        resultSet.getString("username"),
                        resultSet.getString("password"),
                        resultSet.getTimestamp("request_date").toLocalDateTime()
                ));
            }
        }
        return requests;
    }

    public List<Employee> getAllEmployees() throws Exception {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM employee ORDER BY employee_id DESC";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Date date = resultSet.getDate("last_salary_credited_date");
                employees.add(new Employee(
                        resultSet.getInt("employee_id"),
                        resultSet.getString("full_name"),
                        resultSet.getString("job_role"),
                        resultSet.getString("address"),
                        resultSet.getString("phone_number"),
                        resultSet.getString("username"),
                        resultSet.getString("password"),
                        resultSet.getDouble("salary"),
                        date == null ? null : date.toLocalDate(),
                        resultSet.getBoolean("is_salary_credited")
                ));
            }
        }
        return employees;
    }

    public void approvePendingRequest(int requestId) throws Exception {
        String insertSql = """
                INSERT INTO employee (full_name, job_role, address, phone_number, username, password, salary)
                SELECT full_name, job_role, address, phone_number, username, password,
                       CASE
                           WHEN job_role = 'Cashier' THEN 30000.00
                           WHEN job_role = 'Supplier Manager' THEN 40000.00
                           ELSE 0.00
                       END
                FROM pending_employee_request
                WHERE request_id = ?
                """;
        String deleteSql = "DELETE FROM pending_employee_request WHERE request_id = ?";
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement insertStatement = connection.prepareStatement(insertSql);
                 PreparedStatement deleteStatement = connection.prepareStatement(deleteSql)) {
                insertStatement.setInt(1, requestId);
                int inserted = insertStatement.executeUpdate();
                if (inserted == 0) {
                    connection.rollback();
                    throw new SQLException("Pending request not found.");
                }
                deleteStatement.setInt(1, requestId);
                deleteStatement.executeUpdate();
                connection.commit();
            } catch (Exception e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void denyPendingRequest(int requestId) throws Exception {
        String sql = "DELETE FROM pending_employee_request WHERE request_id = ?";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, requestId);
            statement.executeUpdate();
        }
    }

    public void updateEmployee(Employee employee) throws Exception {
        String sql = "UPDATE employee SET full_name = ?, job_role = ?, address = ?, phone_number = ?, username = ?, password = ?, salary = ? WHERE employee_id = ?";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, employee.getFullName());
            statement.setString(2, employee.getJobRole());
            statement.setString(3, employee.getAddress());
            statement.setString(4, employee.getPhoneNumber());
            statement.setString(5, employee.getUsername());
            statement.setString(6, employee.getPassword());
            statement.setDouble(7, employee.getSalary());
            statement.setInt(8, employee.getEmployeeId());
            statement.executeUpdate();
        }
    }

    public void deleteEmployee(int employeeId) throws Exception {
        String sql = "DELETE FROM employee WHERE employee_id = ?";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, employeeId);
            statement.executeUpdate();
        }
    }

    public void creditSalary(Employee employee) throws Exception {
        LocalDate today = LocalDate.now();
        if (employee.getLastSalaryCreditedDate() != null && employee.getLastSalaryCreditedDate().plusDays(30).isAfter(today)) {
            throw new IllegalStateException("Salary can be credited only once in 30 days.");
        }
        String updateEmployeeSql = "UPDATE employee SET last_salary_credited_date = ?, is_salary_credited = ? WHERE employee_id = ?";
        String insertSalarySql = "INSERT INTO salary_payment (employee_id, payment_date, amount, payment_month, payment_year) VALUES (?, ?, ?, MONTHNAME(?), YEAR(?))";
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement updateStatement = connection.prepareStatement(updateEmployeeSql);
                 PreparedStatement insertStatement = connection.prepareStatement(insertSalarySql)) {
                updateStatement.setDate(1, Date.valueOf(today));
                updateStatement.setBoolean(2, true);
                updateStatement.setInt(3, employee.getEmployeeId());
                updateStatement.executeUpdate();

                insertStatement.setInt(1, employee.getEmployeeId());
                insertStatement.setDate(2, Date.valueOf(today));
                insertStatement.setDouble(3, employee.getSalary());
                insertStatement.setDate(4, Date.valueOf(today));
                insertStatement.setDate(5, Date.valueOf(today));
                insertStatement.executeUpdate();
                connection.commit();
            } catch (Exception e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }
}
