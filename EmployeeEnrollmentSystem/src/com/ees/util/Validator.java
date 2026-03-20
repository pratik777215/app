package com.ees.util;
 
public class Validator {
 
    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }
 
    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("^[0-9]{10}$");
    }
 
    public static boolean isNotEmpty(String... fields) {
        for (String f : fields) if (f == null || f.trim().isEmpty()) return false;
        return true;
    }
 
    /** Returns error message or null if all valid */
    public static String validateRegistration(String firstName, String lastName,
                                               String email, String phone,
                                               String password, String confirmPassword) {
        if (!isNotEmpty(firstName, lastName, email, phone, password, confirmPassword))
            return "All fields are required.";
        if (!isValidEmail(email))
            return "Invalid email. Example: user@company.com";
        if (!isValidPhone(phone))
            return "Phone must be exactly 10 digits.";
        if (password.length() < 6)
            return "Password must be at least 6 characters.";
        if (!password.equals(confirmPassword))
            return "Passwords do not match.";
        return null;
    }
}