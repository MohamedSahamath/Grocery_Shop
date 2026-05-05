package lk.ijse.sfafoodshop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import lk.ijse.sfafoodshop.MainApp;
import lk.ijse.sfafoodshop.dao.AuthDAO;
import lk.ijse.sfafoodshop.model.User;
import lk.ijse.sfafoodshop.util.AlertUtil;
import lk.ijse.sfafoodshop.util.Session;
import lk.ijse.sfafoodshop.util.ValidationUtil;

public class LoginController {
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    private final AuthDAO authDAO = new AuthDAO();

    @FXML
    private void onLogin() {
        try {
            String username = txtUsername.getText();
            String password = txtPassword.getText();
            if (ValidationUtil.isBlank(username) || ValidationUtil.isBlank(password)) {
                AlertUtil.warning("Validation", "Please enter username and password.");
                return;
            }
            User user = authDAO.login(username, password);
            if (user == null) {
                AlertUtil.error("Login Failed", "Invalid username or password.");
                return;
            }
            Session.start(user.getDisplayName(), user.getUsername(), user.getRole());
            MainApp.showView("view/dashboard.fxml", "SFA Food Shop Dashboard", 1024, 640);
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onSignup() {
        try { MainApp.showView("view/signup.fxml", "Employee Signup", 620, 620); }
        catch (Exception e) { AlertUtil.error("Error", e.getMessage()); }
    }

    @FXML
    private void onForgotPassword() {
        try { MainApp.showView("view/forgot-password.fxml", "Forgot Password", 580, 430); }
        catch (Exception e) { AlertUtil.error("Error", e.getMessage()); }
    }
}
