package lk.ijse.sfafoodshop.util;

public class Session {
    private static String displayName;
    private static String username;
    private static String role;
    private Session() {}
    public static void start(String displayNameValue, String usernameValue, String roleValue) {
        displayName = displayNameValue;
        username = usernameValue;
        role = roleValue;
    }
    public static void clear() { displayName = null; username = null; role = null; }
    public static String getDisplayName() { return displayName; }
    public static String getUsername() { return username; }
    public static String getRole() { return role; }
    public static boolean isAdmin() { return "Admin".equalsIgnoreCase(role); }
}
