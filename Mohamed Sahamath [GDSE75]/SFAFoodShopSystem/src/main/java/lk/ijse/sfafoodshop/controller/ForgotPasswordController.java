package lk.ijse.sfafoodshop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import lk.ijse.sfafoodshop.MainApp;
import lk.ijse.sfafoodshop.dao.EmployeeDAO;
import lk.ijse.sfafoodshop.util.AlertUtil;
import lk.ijse.sfafoodshop.util.ValidationUtil;

public class ForgotPasswordController {
    @FXML private TextField txtUsername;
    @FXML private TextField txtPhone;
    @FXML private PasswordField txtNewPassword;
    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    @FXML
    public void initialize() { txtNewPassword.setDisable(true); }

    @FXML
    private void onSearch() {
        try {
            if (ValidationUtil.isBlank(txtUsername.getText()) || ValidationUtil.isBlank(txtPhone.getText())) {
                AlertUtil.warning("Validation", "Please enter username and phone number.");
                return;
            }
            if (employeeDAO.canResetPassword(txtUsername.getText().trim(), txtPhone.getText().trim())) {
                txtNewPassword.setDisable(false);
                AlertUtil.info("Found", "Employee found. Enter the new password.");
            } else {
                AlertUtil.warning("Not Found", "You are not an employee. Please sign up.");
            }
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onUpdate() {
        try {
            if (txtNewPassword.isDisabled()) {
                AlertUtil.warning("Validation", "Search the employee first.");
                return;
            }
            if (ValidationUtil.isBlank(txtNewPassword.getText())) {
                AlertUtil.warning("Validation", "Please enter a new password.");
                return;
            }
            employeeDAO.updatePassword(txtUsername.getText().trim(), txtPhone.getText().trim(), txtNewPassword.getText().trim());
            AlertUtil.info("Success", "Password updated successfully.");
            onBack();
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onBack() {
        try { MainApp.showView("view/login.fxml", "SFA Food Shop System", 520, 560); }
        catch (Exception e) { AlertUtil.error("Error", e.getMessage()); }
    }
}
