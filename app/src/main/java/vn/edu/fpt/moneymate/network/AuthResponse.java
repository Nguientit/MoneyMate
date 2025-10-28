package vn.edu.fpt.moneymate.network;

public class AuthResponse {
    private String message;
    private String token;
    private String userId;
    private String username;
    private boolean isPinSet;
    // Getters
    public String getMessage() {
        return message;
    }
    public String getToken() {
        return token;
    }
    public String getUserId() {
        return userId;
    }
    public String getUsername() {
        return username;
    }
    public boolean isPinSet() { return isPinSet; }
}
