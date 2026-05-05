package lk.ijse.sfafoodshop.util;

public class ValidationUtil {
    private ValidationUtil() {}
    public static boolean isBlank(String value) { return value == null || value.trim().isEmpty(); }
    public static boolean isValidPhone(String phone) { return phone != null && phone.matches("\\d{10,15}"); }
}
