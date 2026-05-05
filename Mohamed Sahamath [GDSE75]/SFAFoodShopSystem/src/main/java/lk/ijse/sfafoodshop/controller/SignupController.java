package lk.ijse.sfafoodshop.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import lk.ijse.sfafoodshop.MainApp;
import lk.ijse.sfafoodshop.dao.EmployeeDAO;
import lk.ijse.sfafoodshop.model.PendingEmployeeRequest;
import lk.ijse.sfafoodshop.util.AlertUtil;
import lk.ijse.sfafoodshop.util.ValidationUtil;

public class SignupController {
    @FXML private TextField txtFullName;
    @FXML private ComboBox<String> cmbRole;
    @FXML private TextArea txtAddress;
    @FXML private TextField txtPhone;
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    @FXML
    public void initialize() { cmbRole.setItems(FXCollections.observableArrayList("Cashier", "Supplier Manager")); }

    @FXML
    private void onAcceptMe() {
        try {
            if (ValidationUtil.isBlank(txtFullName.getText()) || cmbRole.getValue() == null || ValidationUtil.isBlank(txtAddress.getText())
                    || ValidationUtil.isBlank(txtPhone.getText()) || ValidationUtil.isBlank(txtUsername.getText()) || ValidationUtil.isBlank(txtPassword.getText())) {
                AlertUtil.warning("Validation", "Please fill all fields.");
                return;
            }
            if (!ValidationUtil.isValidPhone(txtPhone.getText())) {
                AlertUtil.warning("Validation", "Phone number must contain 10 to 15 digits.");
                return;
            }
            PendingEmployeeRequest request = new PendingEmployeeRequest();
            request.setFullName(txtFullName.getText().trim());
            request.setJobRole(cmbRole.getValue());
            request.setAddress(txtAddress.getText().trim());
            request.setPhoneNumber(txtPhone.getText().trim());
            request.setUsername(txtUsername.getText().trim());
            request.setPassword(txtPassword.getText().trim());
            employeeDAO.savePendingRequest(request);
            AlertUtil.info("Success", "Signup request sent. Please wait for admin approval.");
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
