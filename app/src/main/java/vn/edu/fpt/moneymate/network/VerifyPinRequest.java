package vn.edu.fpt.moneymate.network;

public class VerifyPinRequest {
    final String email;
    final String pin;
    public VerifyPinRequest(String email, String pin) {
        this.email = email;
        this.pin = pin;
    }
}