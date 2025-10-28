// File mới
package vn.edu.fpt.moneymate.network;

public class AuthRequest {
    private String username; // Có thể null khi login
    private String email;
    private String password;

    public AuthRequest(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
    }

}
