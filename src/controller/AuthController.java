package controller;

import java.util.Map;

public class AuthController {
    private static final Map<String, String> DISPATCHERS = Map.of(
        "dispatch.hub@parcel.np", "admin123",
        "ops@parcel.np", "ops123"
    );

    public boolean authenticate(String email, String password) {
        if (email == null || password == null) {
            return false;
        }
        String normalizedEmail = email.trim().toLowerCase();
        String expected = DISPATCHERS.get(normalizedEmail);
        return expected != null && expected.equals(password);
    }
}
