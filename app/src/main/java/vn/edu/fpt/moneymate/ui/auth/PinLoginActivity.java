package vn.edu.fpt.moneymate.ui.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import vn.edu.fpt.moneymate.MainActivity;
import vn.edu.fpt.moneymate.R;
import vn.edu.fpt.moneymate.network.ApiService;
import vn.edu.fpt.moneymate.network.AuthResponse;
import vn.edu.fpt.moneymate.network.RetrofitClient;
import vn.edu.fpt.moneymate.network.VerifyPinRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PinLoginActivity extends AppCompatActivity implements View.OnClickListener {

    private StringBuilder currentInput = new StringBuilder();
    private List<ImageView> pinDots = new ArrayList<>();
    private TextView textSwitchUser;
    private ApiService apiService;
    private TextView textUserGreeting;

    // Lưu email user đã đăng nhập (cần thiết cho API Verify Pin)
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pin_login);

        apiService = RetrofitClient.getClient(this).create(ApiService.class);

        // Ánh xạ TextViews
        textSwitchUser = findViewById(R.id.text_switch_user); // OK
        TextView greeting = findViewById(R.id.text_user_greeting); // OK

        // Lấy thông tin user đã đăng nhập gần nhất
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        userEmail = prefs.getString("last_logged_in_email", "guest");

        // Cập nhật UI
        greeting.setText("Xin chào, " + prefs.getString("last_logged_in_username", "Guest") + "!");

        // Ánh xạ PIN Dots
        pinDots.add(findViewById(R.id.pin_dot_1));
        pinDots.add(findViewById(R.id.pin_dot_2));
        pinDots.add(findViewById(R.id.pin_dot_3));
        pinDots.add(findViewById(R.id.pin_dot_4));

        setupNumpadListeners();

        // Xử lý nút Đăng nhập bằng Email
        textSwitchUser.setOnClickListener(v -> {
            // Xóa token và chuyển sang màn hình Login đầy đủ
            prefs.edit().remove(LoginActivity.TOKEN_KEY).apply();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void setupNumpadListeners() {
        View numpadInclude = findViewById(R.id.numpad_include);
        if (numpadInclude != null) {
            // Gắn Listener cho tất cả các nút
            numpadInclude.findViewById(R.id.numpad_0).setOnClickListener(this);
            numpadInclude.findViewById(R.id.numpad_1).setOnClickListener(this);
            numpadInclude.findViewById(R.id.numpad_2).setOnClickListener(this);
            numpadInclude.findViewById(R.id.numpad_3).setOnClickListener(this);
            numpadInclude.findViewById(R.id.numpad_4).setOnClickListener(this);
            numpadInclude.findViewById(R.id.numpad_5).setOnClickListener(this);
            numpadInclude.findViewById(R.id.numpad_6).setOnClickListener(this);
            numpadInclude.findViewById(R.id.numpad_7).setOnClickListener(this);
            numpadInclude.findViewById(R.id.numpad_8).setOnClickListener(this);
            numpadInclude.findViewById(R.id.numpad_9).setOnClickListener(this);
            numpadInclude.findViewById(R.id.numpad_delete).setOnClickListener(this);
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.numpad_delete) {
            if (currentInput.length() > 0) {
                currentInput.deleteCharAt(currentInput.length() - 1);
            }
        } else if (v instanceof Button || v instanceof TextView) { // Chấp nhận cả TextView (nếu dùng)
            if (currentInput.length() < 4) {
                // Chỉ lấy số từ các nút
                if (v.getId() != R.id.numpad_delete && v.getId() != R.id.numpad_include) {
                    currentInput.append(((TextView) v).getText());
                }
            }
        }

        updatePinDots();

        if (currentInput.length() == 4) {
            verifyPin(currentInput.toString());
        }
    }

    private void updatePinDots() {
        for (int i = 0; i < 4; i++) {
            pinDots.get(i).setActivated(i < currentInput.length());
        }
    }

    private void verifyPin(String pin) {
        setNumpadEnabled(false);
        Toast.makeText(this, "Đang xác thực...", Toast.LENGTH_SHORT).show();

        VerifyPinRequest request = new VerifyPinRequest(userEmail, pin);
        Call<AuthResponse> call = apiService.verifyPin(request);

        call.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                setNumpadEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().getToken() != null) {
                    // PIN đúng -> Lưu token mới và vào Main
                    SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
                    prefs.edit().putString(LoginActivity.TOKEN_KEY, response.body().getToken()).apply();

                    Toast.makeText(PinLoginActivity.this, "Xác thực thành công!", Toast.LENGTH_LONG).show();

                    Intent intent = new Intent(PinLoginActivity.this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    // PIN sai
                    Toast.makeText(PinLoginActivity.this, "Mã PIN không đúng. Thử lại.", Toast.LENGTH_LONG).show();
                    currentInput.setLength(0);
                    updatePinDots();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                setNumpadEnabled(true);
                Toast.makeText(PinLoginActivity.this, "Lỗi kết nối server.", Toast.LENGTH_LONG).show();
                currentInput.setLength(0);
                updatePinDots();
            }
        });
    }

    private void setNumpadEnabled(boolean enabled) {
        View numpadInclude = findViewById(R.id.numpad_include);
        if (numpadInclude != null) {
            // Vô hiệu hóa chính thẻ include
            numpadInclude.setEnabled(enabled);
            numpadInclude.setAlpha(enabled ? 1.0f : 0.5f);

            // Vô hiệu hóa các nút con (rất quan trọng)
            if (numpadInclude instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) numpadInclude;
                for (int i = 0; i < viewGroup.getChildCount(); i++) {
                    View child = viewGroup.getChildAt(i);
                    child.setEnabled(enabled);
                }
            }
        }
    }
}