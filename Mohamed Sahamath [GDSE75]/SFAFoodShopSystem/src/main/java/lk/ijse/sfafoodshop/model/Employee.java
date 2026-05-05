package lk.ijse.sfafoodshop.model;

import java.time.LocalDate;

public class Employee {
    private int employeeId;
    private String fullName;
    private String jobRole;
    private String address;
    private String phoneNumber;
    private String username;
    private String password;
    private double salary;
    private LocalDate lastSalaryCreditedDate;
    private boolean salaryCredited;

    public Employee() {}
    public Employee(int employeeId, String fullName, String jobRole, String address, String phoneNumber, String username, String password, double salary, LocalDate lastSalaryCreditedDate, boolean salaryCredited) {
        this.employeeId = employeeId; this.fullName = fullName; this.jobRole = jobRole; this.address = address; this.phoneNumber = phoneNumber;
        this.username = username; this.password = password; this.salary = salary; this.lastSalaryCreditedDate = lastSalaryCreditedDate; this.salaryCredited = salaryCredited;
    }
    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }
    public LocalDate getLastSalaryCreditedDate() { return lastSalaryCreditedDate; }
    public void setLastSalaryCreditedDate(LocalDate lastSalaryCreditedDate) { this.lastSalaryCreditedDate = lastSalaryCreditedDate; }
    public boolean isSalaryCredited() { return salaryCredited; }
    public void setSalaryCredited(boolean salaryCredited) { this.salaryCredited = salaryCredited; }
}
