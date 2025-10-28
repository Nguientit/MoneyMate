// File mới: app/src/main/java/vn/edu/fpt/moneymate/LauncherActivity.java
package vn.edu.fpt.moneymate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import vn.edu.fpt.moneymate.ui.auth.LoginActivity;
import vn.edu.fpt.moneymate.ui.auth.PinLoginActivity;
import vn.edu.fpt.moneymate.ui.auth.SetPinActivity;

public class LauncherActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        String token = prefs.getString(LoginActivity.TOKEN_KEY, null);
        boolean isPinSet = prefs.getBoolean("isPinSet", false); // Đọc trạng thái PIN

        Intent intent;
        if (token != null && !token.isEmpty()) {
            // Đã đăng nhập trước đó
            if (isPinSet) {
                // Đã cài PIN -> Chuyển đến màn hình nhập PIN
                intent = new Intent(this, PinLoginActivity.class);
            } else {
                // Chưa cài PIN -> Vào thẳng MainActivity
                // (Hoặc có thể chuyển đến màn hình SetPinActivity nếu muốn ép cài PIN)
                intent = new Intent(this, MainActivity.class);
            }
        } else {
            // Chưa đăng nhập -> Chuyển đến màn hình Login
            intent = new Intent(this, LoginActivity.class);
        }

        // Thực hiện điều hướng
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish(); // Kết thúc LauncherActivity
    }
}