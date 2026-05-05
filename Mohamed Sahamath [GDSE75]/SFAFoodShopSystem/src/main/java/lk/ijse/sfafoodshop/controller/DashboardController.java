package lk.ijse.sfafoodshop.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import lk.ijse.sfafoodshop.MainApp;
import lk.ijse.sfafoodshop.dao.*;
import lk.ijse.sfafoodshop.model.*;
import lk.ijse.sfafoodshop.util.AlertUtil;
import lk.ijse.sfafoodshop.util.PdfReceiptGenerator;
import lk.ijse.sfafoodshop.util.Session;
import lk.ijse.sfafoodshop.util.ValidationUtil;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardController {
    @FXML private Label lblWelcome;
    @FXML private Label lblRole;
    @FXML private Tab tabEmployees;
    @FXML private Tab tabSuppliers;
    @FXML private Tab tabProducts;
    @FXML private Tab tabOrders;
    @FXML private Tab tabFinance;

    @FXML private TableView<PendingEmployeeRequest> tblPending;
    @FXML private TableColumn<PendingEmployeeRequest, Integer> colPendingId;
    @FXML private TableColumn<PendingEmployeeRequest, String> colPendingName;
    @FXML private TableColumn<PendingEmployeeRequest, String> colPendingRole;
    @FXML private TableColumn<PendingEmployeeRequest, String> colPendingPhone;
    @FXML private TableColumn<PendingEmployeeRequest, String> colPendingUsername;

    @FXML private TableView<Employee> tblEmployees;
    @FXML private TableColumn<Employee, Integer> colEmployeeId;
    @FXML private TableColumn<Employee, String> colEmployeeName;
    @FXML private TableColumn<Employee, String> colEmployeeRole;
    @FXML private TableColumn<Employee, String> colEmployeePhone;
    @FXML private TableColumn<Employee, Number> colEmployeeSalary;
    @FXML private TableColumn<Employee, String> colEmployeeLastCredit;
    @FXML private TableColumn<Employee, Boolean> colEmployeeCredit;
    @FXML private TextField txtEmployeeId;
    @FXML private TextField txtEmployeeName;
    @FXML private ComboBox<String> cmbEmployeeRole;
    @FXML private TextArea txtEmployeeAddress;
    @FXML private TextField txtEmployeePhone;
    @FXML private TextField txtEmployeeUsername;
    @FXML private PasswordField txtEmployeePassword;
    @FXML private TextField txtEmployeeSalary;
    @FXML private TextField txtEmployeeSearch;

    @FXML private TableView<Supplier> tblSuppliers;
    @FXML private TableColumn<Supplier, Integer> colSupplierId;
    @FXML private TableColumn<Supplier, String> colSupplierName;
    @FXML private TableColumn<Supplier, String> colSupplierAddress;
    @FXML private TableColumn<Supplier, String> colSupplierPhone;
    @FXML private TextField txtSupplierId;
    @FXML private TextField txtSupplierName;
    @FXML private TextArea txtSupplierAddress;
    @FXML private TextField txtSupplierPhone;
    @FXML private TextField txtSupplierSearch;

    @FXML private TableView<Product> tblProducts;
    @FXML private TableColumn<Product, Integer> colProductId;
    @FXML private TableColumn<Product, String> colProductName;
    @FXML private TableColumn<Product, String> colProductSupplier;
    @FXML private TableColumn<Product, Number> colProductBuy;
    @FXML private TableColumn<Product, Number> colProductSell;
    @FXML private TableColumn<Product, Number> colProductQty;
    @FXML private TextField txtProductId;
    @FXML private TextField txtProductName;
    @FXML private ComboBox<Supplier> cmbProductSupplier;
    @FXML private TextField txtBuyingPrice;
    @FXML private TextField txtSellingPrice;
    @FXML private TextField txtProductQty;
    @FXML private DatePicker dpBuyingDate;
    @FXML private TextField txtProductSearch;

    @FXML private TextField txtCustomerName;
    @FXML private TextField txtCustomerPhone;
    @FXML private TextField txtCustomerAddress;
    @FXML private TextField txtOrderProductId;
    @FXML private TextField txtOrderProductName;
    @FXML private TextField txtOrderAvailableQty;
    @FXML private TextField txtOrderUnitPrice;
    @FXML private TextField txtOrderQuantity;
    @FXML private Label lblGrandTotal;
    @FXML private Label lblReceiptInfo;
    @FXML private TableView<CartItem> tblCart;
    @FXML private TableColumn<CartItem, Integer> colCartProductId;
    @FXML private TableColumn<CartItem, String> colCartProductName;
    @FXML private TableColumn<CartItem, Number> colCartQty;
    @FXML private TableColumn<CartItem, Number> colCartUnit;
    @FXML private TableColumn<CartItem, Number> colCartTotal;

    @FXML private TableView<FinanceRow> tblExpenses;
    @FXML private TableColumn<FinanceRow, String> colExpenseMonth;
    @FXML private TableColumn<FinanceRow, Number> colExpenseYear;
    @FXML private TableColumn<FinanceRow, Number> colExpenseRent;
    @FXML private TableColumn<FinanceRow, Number> colExpenseOther;
    @FXML private TableColumn<FinanceRow, Number> colExpenseSalary;
    @FXML private TableColumn<FinanceRow, Number> colExpenseProduct;
    @FXML private TableColumn<FinanceRow, Number> colExpenseTotal;
    @FXML private TableView<FinanceRow> tblIncome;
    @FXML private TableColumn<FinanceRow, String> colIncomeMonth;
    @FXML private TableColumn<FinanceRow, Number> colIncomeYear;
    @FXML private TableColumn<FinanceRow, Number> colIncomeTotal;
    @FXML private TableView<FinanceRow> tblProfit;
    @FXML private TableColumn<FinanceRow, String> colProfitMonth;
    @FXML private TableColumn<FinanceRow, Number> colProfitYear;
    @FXML private TableColumn<FinanceRow, Number> colProfitIncome;
    @FXML private TableColumn<FinanceRow, Number> colProfitExpense;
    @FXML private TableColumn<FinanceRow, Number> colProfitAmount;
    @FXML private TextField txtOtherExpense;

    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final FinanceDAO financeDAO = new FinanceDAO();
    private final ObservableList<CartItem> cartItems = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        lblWelcome.setText("Welcome, " + Session.getDisplayName());
        lblRole.setText("Role: " + Session.getRole());
        cmbEmployeeRole.setItems(FXCollections.observableArrayList("Cashier", "Supplier Manager"));
        dpBuyingDate.setValue(LocalDate.now());

        configureTables();
        configureSelectionListeners();
        applyRolePermissions();

        try {
            refreshAllData();
        } catch (Exception e) {
            AlertUtil.error("Startup Error", e.getMessage());
        }
    }

    private void configureTables() {
        configureResizePolicies();
        tblEmployees.setEditable(true);
        colEmployeeCredit.setEditable(true);

        colPendingId.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getRequestId()));
        colPendingName.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getFullName()));
        colPendingRole.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getJobRole()));
        colPendingPhone.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getPhoneNumber()));
        colPendingUsername.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getUsername()));

        colEmployeeId.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getEmployeeId()));
        colEmployeeName.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getFullName()));
        colEmployeeRole.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getJobRole()));
        colEmployeePhone.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getPhoneNumber()));
        colEmployeeSalary.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getSalary()));
        colEmployeeLastCredit.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().getLastSalaryCreditedDate() == null ? "-" : data.getValue().getLastSalaryCreditedDate().toString()
        ));
        colEmployeeCredit.setCellValueFactory(data -> new SimpleBooleanProperty(false));
        colEmployeeCredit.setCellFactory(column -> new TableCell<>() {
            private final CheckBox checkBox = new CheckBox();
            {
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                setAlignment(javafx.geometry.Pos.CENTER);
                checkBox.setOnAction(event -> {
                    Employee employee = getTableView().getItems().get(getIndex());
                    try {
                        employeeDAO.creditSalary(employee);
                        AlertUtil.info("Success", "Salary credited for " + employee.getFullName() + ".");
                        refreshAllData();
                    } catch (Exception e) {
                        AlertUtil.error("Salary Error", e.getMessage());
                        try {
                            refreshAllData();
                        } catch (Exception ex) {
                            AlertUtil.error("Refresh Error", ex.getMessage());
                        }
                    } finally {
                        checkBox.setSelected(false);
                    }
                });
            }

            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    checkBox.setSelected(false);
                    setGraphic(checkBox);
                }
            }
        });

        colSupplierId.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getSupplierId()));
        colSupplierName.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getSupplierName()));
        colSupplierAddress.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getAddress()));
        colSupplierPhone.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getPhoneNumber()));

        colProductId.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getProductId()));
        colProductName.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getProductName()));
        colProductSupplier.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getSupplierName()));
        colProductBuy.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getBuyingPrice()));
        colProductSell.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getSellingPrice()));
        colProductQty.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getQuantity()));

        colCartProductId.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getProductId()));
        colCartProductName.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getProductName()));
        colCartQty.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getQuantity()));
        colCartUnit.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getUnitPrice()));
        colCartTotal.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getLineTotal()));
        tblCart.setItems(cartItems);

        colExpenseMonth.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getMonth()));
        colExpenseYear.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getYear()));
        colExpenseRent.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getAmount1()));
        colExpenseOther.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getAmount2()));
        colExpenseSalary.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getAmount3()));
        colExpenseProduct.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getAmount4()));
        colExpenseTotal.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getAmount5()));

        colIncomeMonth.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getMonth()));
        colIncomeYear.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getYear()));
        colIncomeTotal.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getAmount1()));

        colProfitMonth.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getMonth()));
        colProfitYear.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getYear()));
        colProfitIncome.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getAmount1()));
        colProfitExpense.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getAmount2()));
        colProfitAmount.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getAmount3()));
    }

    private void configureResizePolicies() {
        tblPending.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tblEmployees.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tblSuppliers.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tblProducts.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tblCart.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tblExpenses.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tblIncome.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tblProfit.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void configureSelectionListeners() {
        tblPending.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, value) -> {
            if (value != null) {
                txtEmployeeId.clear();
                txtEmployeeName.setText(value.getFullName());
                cmbEmployeeRole.setValue(value.getJobRole());
                txtEmployeeAddress.setText(value.getAddress());
                txtEmployeePhone.setText(value.getPhoneNumber());
                txtEmployeeUsername.setText(value.getUsername());
                txtEmployeePassword.setText(value.getPassword());
                txtEmployeeSalary.setText("Cashier".equals(value.getJobRole()) ? "30000.00" : "40000.00");
            }
        });

        tblEmployees.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, value) -> {
            if (value != null) {
                txtEmployeeId.setText(String.valueOf(value.getEmployeeId()));
                txtEmployeeName.setText(value.getFullName());
                cmbEmployeeRole.setValue(value.getJobRole());
                txtEmployeeAddress.setText(value.getAddress());
                txtEmployeePhone.setText(value.getPhoneNumber());
                txtEmployeeUsername.setText(value.getUsername());
                txtEmployeePassword.setText(value.getPassword());
                txtEmployeeSalary.setText(String.format("%.2f", value.getSalary()));
            }
        });

        tblSuppliers.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, value) -> {
            if (value != null) {
                txtSupplierId.setText(String.valueOf(value.getSupplierId()));
                txtSupplierName.setText(value.getSupplierName());
                txtSupplierAddress.setText(value.getAddress());
                txtSupplierPhone.setText(value.getPhoneNumber());
            }
        });

        tblProducts.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, value) -> {
            if (value != null) {
                txtProductId.setText(String.valueOf(value.getProductId()));
                txtProductName.setText(value.getProductName());
                txtBuyingPrice.setText(String.valueOf(value.getBuyingPrice()));
                txtSellingPrice.setText(String.valueOf(value.getSellingPrice()));
                txtProductQty.setText(String.valueOf(value.getQuantity()));
                dpBuyingDate.setValue(value.getBuyingDate());
                selectSupplierInCombo(value.getSupplierId());
            }
        });
    }

    private void applyRolePermissions() {
        if (Session.isAdmin()) {
            return;
        }
        if ("Supplier Manager".equalsIgnoreCase(Session.getRole())) {
            tabEmployees.setDisable(true);
            tabFinance.setDisable(true);
            return;
        }
        if ("Cashier".equalsIgnoreCase(Session.getRole())) {
            tabEmployees.setDisable(true);
            tabSuppliers.setDisable(true);
            tabProducts.setDisable(true);
            tabFinance.setDisable(true);
        }
    }

    private void refreshAllData() throws Exception {
        if (!tabEmployees.isDisable()) {
            tblPending.setItems(FXCollections.observableArrayList(employeeDAO.getAllPendingRequests()));
            tblEmployees.setItems(FXCollections.observableArrayList(employeeDAO.getAllEmployees()));
        }
        if (!tabSuppliers.isDisable() || !tabProducts.isDisable()) {
            List<Supplier> suppliers = supplierDAO.getAllSuppliers();
            tblSuppliers.setItems(FXCollections.observableArrayList(suppliers));
            cmbProductSupplier.setItems(FXCollections.observableArrayList(suppliers));
            tblProducts.setItems(FXCollections.observableArrayList(productDAO.getAllProducts()));
        }
        if (!tabFinance.isDisable()) {
            financeDAO.refreshCurrentMonthSummary();
            tblExpenses.setItems(FXCollections.observableArrayList(financeDAO.getExpenseRows()));
            tblIncome.setItems(FXCollections.observableArrayList(financeDAO.getIncomeRows()));
            tblProfit.setItems(FXCollections.observableArrayList(financeDAO.getProfitRows()));
        }
        updateGrandTotal();
    }

    private void selectSupplierInCombo(int supplierId) {
        for (Supplier supplier : cmbProductSupplier.getItems()) {
            if (supplier.getSupplierId() == supplierId) {
                cmbProductSupplier.setValue(supplier);
                break;
            }
        }
    }

    @FXML
    private void onApproveRequest() {
        try {
            PendingEmployeeRequest request = tblPending.getSelectionModel().getSelectedItem();
            if (request == null) {
                AlertUtil.warning("Selection", "Please select a pending request.");
                return;
            }
            employeeDAO.approvePendingRequest(request.getRequestId());
            AlertUtil.info("Success", "Employee approved successfully.");
            refreshAllData();
            clearEmployeeForm();
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onDenyRequest() {
        try {
            PendingEmployeeRequest request = tblPending.getSelectionModel().getSelectedItem();
            if (request == null) {
                AlertUtil.warning("Selection", "Please select a pending request.");
                return;
            }
            employeeDAO.denyPendingRequest(request.getRequestId());
            AlertUtil.info("Success", "Pending request denied.");
            refreshAllData();
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onRefreshEmployees() {
        try {
            refreshAllData();
        } catch (Exception e) {
            AlertUtil.error("Refresh Error", e.getMessage());
        }
    }

    @FXML
    private void onSearchEmployee() {
        String keyword = txtEmployeeSearch.getText().trim().toLowerCase();
        try {
            if (keyword.isEmpty()) {
                tblEmployees.setItems(FXCollections.observableArrayList(employeeDAO.getAllEmployees()));
                return;
            }
            ObservableList<Employee> filtered = FXCollections.observableArrayList();
            for (Employee employee : employeeDAO.getAllEmployees()) {
                if (String.valueOf(employee.getEmployeeId()).contains(keyword)
                        || employee.getFullName().toLowerCase().contains(keyword)
                        || employee.getPhoneNumber().toLowerCase().contains(keyword)) {
                    filtered.add(employee);
                }
            }
            tblEmployees.setItems(filtered);
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onUpdateEmployee() {
        try {
            if (ValidationUtil.isBlank(txtEmployeeId.getText())) {
                AlertUtil.warning("Validation", "Please select an employee.");
                return;
            }
            if (ValidationUtil.isBlank(txtEmployeeName.getText()) || cmbEmployeeRole.getValue() == null
                    || ValidationUtil.isBlank(txtEmployeeAddress.getText()) || ValidationUtil.isBlank(txtEmployeePhone.getText())
                    || ValidationUtil.isBlank(txtEmployeeUsername.getText()) || ValidationUtil.isBlank(txtEmployeePassword.getText())
                    || ValidationUtil.isBlank(txtEmployeeSalary.getText())) {
                AlertUtil.warning("Validation", "Please fill all employee fields.");
                return;
            }
            Employee employee = new Employee();
            employee.setEmployeeId(Integer.parseInt(txtEmployeeId.getText()));
            employee.setFullName(txtEmployeeName.getText().trim());
            employee.setJobRole(cmbEmployeeRole.getValue());
            employee.setAddress(txtEmployeeAddress.getText().trim());
            employee.setPhoneNumber(txtEmployeePhone.getText().trim());
            employee.setUsername(txtEmployeeUsername.getText().trim());
            employee.setPassword(txtEmployeePassword.getText().trim());
            employee.setSalary(Double.parseDouble(txtEmployeeSalary.getText().trim()));
            employeeDAO.updateEmployee(employee);
            AlertUtil.info("Success", "Employee updated.");
            refreshAllData();
            clearEmployeeForm();
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onDeleteEmployee() {
        try {
            if (ValidationUtil.isBlank(txtEmployeeId.getText())) {
                AlertUtil.warning("Validation", "Please select an employee.");
                return;
            }
            employeeDAO.deleteEmployee(Integer.parseInt(txtEmployeeId.getText()));
            AlertUtil.info("Success", "Employee deleted.");
            refreshAllData();
            clearEmployeeForm();
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onClearEmployee() {
        clearEmployeeForm();
    }

    private void clearEmployeeForm() {
        txtEmployeeId.clear();
        txtEmployeeName.clear();
        cmbEmployeeRole.setValue(null);
        txtEmployeeAddress.clear();
        txtEmployeePhone.clear();
        txtEmployeeUsername.clear();
        txtEmployeePassword.clear();
        txtEmployeeSalary.clear();
    }

    @FXML
    private void onSaveSupplier() {
        try {
            if (ValidationUtil.isBlank(txtSupplierName.getText()) || ValidationUtil.isBlank(txtSupplierAddress.getText()) || ValidationUtil.isBlank(txtSupplierPhone.getText())) {
                AlertUtil.warning("Validation", "Please fill all supplier fields.");
                return;
            }
            supplierDAO.saveSupplier(new Supplier(0, txtSupplierName.getText().trim(), txtSupplierAddress.getText().trim(), txtSupplierPhone.getText().trim()));
            AlertUtil.info("Success", "Supplier saved.");
            refreshAllData();
            clearSupplierForm();
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onUpdateSupplier() {
        try {
            if (ValidationUtil.isBlank(txtSupplierId.getText())) {
                AlertUtil.warning("Validation", "Please select a supplier.");
                return;
            }
            supplierDAO.updateSupplier(new Supplier(Integer.parseInt(txtSupplierId.getText()), txtSupplierName.getText().trim(), txtSupplierAddress.getText().trim(), txtSupplierPhone.getText().trim()));
            AlertUtil.info("Success", "Supplier updated.");
            refreshAllData();
            clearSupplierForm();
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onDeleteSupplier() {
        try {
            if (ValidationUtil.isBlank(txtSupplierId.getText())) {
                AlertUtil.warning("Validation", "Please select a supplier.");
                return;
            }
            supplierDAO.deleteSupplier(Integer.parseInt(txtSupplierId.getText()));
            AlertUtil.info("Success", "Supplier deleted.");
            refreshAllData();
            clearSupplierForm();
        } catch (Exception e) {
            AlertUtil.error("Delete Error", e.getMessage());
        }
    }

    @FXML
    private void onSearchSupplier() {
        String keyword = txtSupplierSearch.getText().trim().toLowerCase();
        try {
            if (keyword.isEmpty()) {
                tblSuppliers.setItems(FXCollections.observableArrayList(supplierDAO.getAllSuppliers()));
                return;
            }
            ObservableList<Supplier> filtered = FXCollections.observableArrayList();
            for (Supplier supplier : supplierDAO.getAllSuppliers()) {
                if (String.valueOf(supplier.getSupplierId()).contains(keyword)
                        || supplier.getSupplierName().toLowerCase().contains(keyword)
                        || supplier.getPhoneNumber().toLowerCase().contains(keyword)) {
                    filtered.add(supplier);
                }
            }
            tblSuppliers.setItems(filtered);
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onClearSupplier() {
        clearSupplierForm();
    }

    private void clearSupplierForm() {
        txtSupplierId.clear();
        txtSupplierName.clear();
        txtSupplierAddress.clear();
        txtSupplierPhone.clear();
        txtSupplierSearch.clear();
    }

    @FXML
    private void onSaveProduct() {
        try {
            productDAO.saveOrMergeProduct(buildProductFromForm(false));
            AlertUtil.info("Success", "Product saved. If the same product already existed for that supplier, quantity was added.");
            refreshAllData();
            clearProductForm();
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onUpdateProduct() {
        try {
            productDAO.updateProduct(buildProductFromForm(true));
            AlertUtil.info("Success", "Product updated.");
            refreshAllData();
            clearProductForm();
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onDeleteProduct() {
        try {
            if (ValidationUtil.isBlank(txtProductId.getText())) {
                AlertUtil.warning("Validation", "Please select a product.");
                return;
            }
            productDAO.deleteProduct(Integer.parseInt(txtProductId.getText()));
            AlertUtil.info("Success", "Product deleted.");
            refreshAllData();
            clearProductForm();
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onSearchProduct() {
        String keyword = txtProductSearch.getText().trim().toLowerCase();
        try {
            if (keyword.isEmpty()) {
                tblProducts.setItems(FXCollections.observableArrayList(productDAO.getAllProducts()));
                return;
            }
            ObservableList<Product> filtered = FXCollections.observableArrayList();
            for (Product product : productDAO.getAllProducts()) {
                if (String.valueOf(product.getProductId()).contains(keyword)
                        || product.getProductName().toLowerCase().contains(keyword)
                        || product.getSupplierName().toLowerCase().contains(keyword)) {
                    filtered.add(product);
                }
            }
            tblProducts.setItems(filtered);
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onClearProduct() {
        clearProductForm();
    }

    private void clearProductForm() {
        txtProductId.clear();
        txtProductName.clear();
        cmbProductSupplier.setValue(null);
        txtBuyingPrice.clear();
        txtSellingPrice.clear();
        txtProductQty.clear();
        txtProductSearch.clear();
        dpBuyingDate.setValue(LocalDate.now());
    }

    private Product buildProductFromForm(boolean requireId) {
        if (ValidationUtil.isBlank(txtProductName.getText()) || cmbProductSupplier.getValue() == null
                || ValidationUtil.isBlank(txtBuyingPrice.getText()) || ValidationUtil.isBlank(txtSellingPrice.getText())
                || ValidationUtil.isBlank(txtProductQty.getText()) || dpBuyingDate.getValue() == null) {
            throw new IllegalArgumentException("Please fill all product fields.");
        }
        Product product = new Product();
        if (requireId) {
            if (ValidationUtil.isBlank(txtProductId.getText())) {
                throw new IllegalArgumentException("Please select a product.");
            }
            product.setProductId(Integer.parseInt(txtProductId.getText()));
        }
        product.setProductName(txtProductName.getText().trim());
        product.setSupplierId(cmbProductSupplier.getValue().getSupplierId());
        product.setBuyingPrice(Double.parseDouble(txtBuyingPrice.getText().trim()));
        product.setSellingPrice(Double.parseDouble(txtSellingPrice.getText().trim()));
        product.setQuantity(Integer.parseInt(txtProductQty.getText().trim()));
        product.setBuyingDate(dpBuyingDate.getValue());
        return product;
    }

    @FXML
    private void onFindCustomer() {
        try {
            if (ValidationUtil.isBlank(txtCustomerPhone.getText())) {
                AlertUtil.warning("Validation", "Please enter customer phone number.");
                return;
            }
            Customer customer = customerDAO.findByPhone(txtCustomerPhone.getText().trim());
            if (customer == null) {
                AlertUtil.info("Customer", "Customer not found. Enter name and address to create a new customer.");
                txtCustomerName.requestFocus();
                return;
            }
            txtCustomerName.setText(customer.getCustomerName());
            txtCustomerAddress.setText(customer.getAddress());
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onFindProductForOrder() {
        try {
            if (ValidationUtil.isBlank(txtOrderProductId.getText())) {
                AlertUtil.warning("Validation", "Please enter product ID.");
                return;
            }
            Product product = productDAO.findById(Integer.parseInt(txtOrderProductId.getText().trim()));
            if (product == null) {
                AlertUtil.warning("Not Found", "Product not found.");
                return;
            }
            txtOrderProductName.setText(product.getProductName());
            txtOrderAvailableQty.setText(String.valueOf(product.getQuantity()));
            txtOrderUnitPrice.setText(String.format("%.2f", product.getSellingPrice()));
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onAddToBill() {
        try {
            if (ValidationUtil.isBlank(txtOrderProductId.getText()) || ValidationUtil.isBlank(txtOrderProductName.getText())
                    || ValidationUtil.isBlank(txtOrderQuantity.getText()) || ValidationUtil.isBlank(txtOrderUnitPrice.getText())) {
                AlertUtil.warning("Validation", "Find a product and enter quantity first.");
                return;
            }
            int productId = Integer.parseInt(txtOrderProductId.getText().trim());
            int availableQty = Integer.parseInt(txtOrderAvailableQty.getText().trim());
            int quantity = Integer.parseInt(txtOrderQuantity.getText().trim());
            if (quantity <= 0) {
                AlertUtil.warning("Validation", "Quantity must be greater than zero.");
                return;
            }
            if (quantity > availableQty) {
                AlertUtil.warning("Validation", "Ordered quantity cannot be greater than available stock.");
                return;
            }
            double unitPrice = Double.parseDouble(txtOrderUnitPrice.getText().trim());
            double lineTotal = quantity * unitPrice;

            for (CartItem item : cartItems) {
                if (item.getProductId() == productId) {
                    int newQty = item.getQuantity() + quantity;
                    if (newQty > availableQty) {
                        AlertUtil.warning("Validation", "Total bill quantity exceeds available stock.");
                        return;
                    }
                    item.setQuantity(newQty);
                    item.setLineTotal(newQty * item.getUnitPrice());
                    tblCart.refresh();
                    updateGrandTotal();
                    onResetProductEntry();
                    return;
                }
            }

            cartItems.add(new CartItem(productId, txtOrderProductName.getText().trim(), quantity, unitPrice, lineTotal));
            updateGrandTotal();
            onResetProductEntry();
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onRemoveCartItem() {
        CartItem selected = tblCart.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.warning("Selection", "Please select a bill item.");
            return;
        }
        cartItems.remove(selected);
        updateGrandTotal();
    }

    @FXML
    private void onResetProductEntry() {
        txtOrderProductId.clear();
        txtOrderProductName.clear();
        txtOrderAvailableQty.clear();
        txtOrderUnitPrice.clear();
        txtOrderQuantity.clear();
    }

    private void updateGrandTotal() {
        double total = 0.0;
        for (CartItem item : cartItems) {
            total += item.getLineTotal();
        }
        lblGrandTotal.setText(String.format("Grand Total: LKR %.2f", total));
    }

    @FXML
    private void onGenerateReceipt() {
        try {
            if (ValidationUtil.isBlank(txtCustomerName.getText()) || ValidationUtil.isBlank(txtCustomerPhone.getText()) || ValidationUtil.isBlank(txtCustomerAddress.getText())) {
                AlertUtil.warning("Validation", "Please fill customer details.");
                return;
            }
            if (cartItems.isEmpty()) {
                AlertUtil.warning("Validation", "Please add at least one item to the bill.");
                return;
            }

            Customer customer = new Customer(0, txtCustomerName.getText().trim(), txtCustomerAddress.getText().trim(), txtCustomerPhone.getText().trim());
            int orderId = orderDAO.placeOrder(customer, cartItems);
            Path filePath = PdfReceiptGenerator.generate(orderId, customer, cartItems, LocalDateTime.now());
            lblReceiptInfo.setText("Receipt saved: " + filePath.toAbsolutePath());
            AlertUtil.info("Success", "Order saved and receipt generated successfully.");

            cartItems.clear();
            updateGrandTotal();
            txtCustomerName.clear();
            txtCustomerPhone.clear();
            txtCustomerAddress.clear();
            onResetProductEntry();
            if (!tabFinance.isDisable()) {
                refreshAllData();
            }
        } catch (Exception e) {
            AlertUtil.error("Receipt Error", e.getMessage());
        }
    }

    @FXML
    private void onSaveOtherExpense() {
        try {
            if (ValidationUtil.isBlank(txtOtherExpense.getText())) {
                AlertUtil.warning("Validation", "Please enter the other expense amount.");
                return;
            }
            LocalDate today = LocalDate.now();
            String month = today.getMonth().name().substring(0, 1) + today.getMonth().name().substring(1).toLowerCase();
            financeDAO.updateOtherExpense(month, today.getYear(), Double.parseDouble(txtOtherExpense.getText().trim()));
            AlertUtil.info("Success", "Other expense saved.");
            refreshAllData();
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onRefreshFinance() {
        try {
            refreshAllData();
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    @FXML
    private void onLogout() {
        try {
            Session.clear();
            MainApp.showView("view/login.fxml", "SFA Food Shop System", 520, 560);
        } catch (Exception e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }
}
