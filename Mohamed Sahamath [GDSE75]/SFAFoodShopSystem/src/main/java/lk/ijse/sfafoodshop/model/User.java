package lk.ijse.sfafoodshop.model;

public class User {
    private String displayName;
    private String username;
    private String role;

    public User() {}
    public User(String displayName, String username, String role) {
        this.displayName = displayName; this.username = username; this.role = role;
    }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
