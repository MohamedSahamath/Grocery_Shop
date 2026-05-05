package lk.ijse.sfafoodshop.model;

import java.time.LocalDateTime;

public class PendingEmployeeRequest {
    private int requestId;
    private String fullName;
    private String jobRole;
    private String address;
    private String phoneNumber;
    private String username;
    private String password;
    private LocalDateTime requestDate;

    public PendingEmployeeRequest() {}
    public PendingEmployeeRequest(int requestId, String fullName, String jobRole, String address, String phoneNumber, String username, String password, LocalDateTime requestDate) {
        this.requestId = requestId; this.fullName = fullName; this.jobRole = jobRole; this.address = address; this.phoneNumber = phoneNumber;
        this.username = username; this.password = password; this.requestDate = requestDate;
    }
    public int getRequestId() { return requestId; }
    public void setRequestId(int requestId) { this.requestId = requestId; }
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
    public LocalDateTime getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDateTime requestDate) { this.requestDate = requestDate; }
}
