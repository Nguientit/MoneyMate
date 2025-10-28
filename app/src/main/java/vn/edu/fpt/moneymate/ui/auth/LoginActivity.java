// Đặt file này trong: app/src/main/java/vn/edu/fpt/moneymate/ui/auth/LoginActivity.java
package vn.edu.fpt.moneymate.ui.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;

import vn.edu.fpt.moneymate.MainActivity;
import vn.edu.fpt.moneymate.R;
import vn.edu.fpt.moneymate.network.ApiService;
import vn.edu.fpt.moneymate.network.AuthRequest;
import vn.edu.fpt.moneymate.network.AuthResponse;
import vn.edu.fpt.moneymate.network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import vn.edu.fpt.moneymate.ui.auth.SetPinActivity;
public class LoginActivity extends AppCompatActivity {

    private TextInputEditText editTextEmail;
    private TextInputEditText editTextPassword;
    private Button buttonLogin;
    private TextView buttonGoToRegister;
    private ApiService apiService;

    public static final String PREFS_NAME = "auth_prefs";
    public static final String TOKEN_KEY = "jwt_token";
    public static final String IS_PIN_SET_KEY = "isPinSet";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        apiService = RetrofitClient.getClient(this).create(ApiService.class);

        editTextEmail = findViewById(R.id.edit_text_email);
        editTextPassword = findViewById(R.id.edit_text_password);
        buttonLogin = findViewById(R.id.button_login);
        buttonGoToRegister = findViewById(R.id.button_go_to_register);

        buttonLogin.setOnClickListener(v -> handleLogin());
        buttonGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        checkIfLoggedIn();
    }

    private void checkIfLoggedIn() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String token = prefs.getString(TOKEN_KEY, null);
        if (token != null && !token.isEmpty()) {
            navigateToMain();
        }
    }

    private void handleLogin() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editTextEmail.setError("Email không hợp lệ");
            editTextEmail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            editTextPassword.setError("Vui lòng nhập mật khẩu");
            editTextPassword.requestFocus();
            return;
        }

        buttonLogin.setEnabled(false);
        buttonLogin.setText("Đang đăng nhập...");

        AuthRequest loginRequest = new AuthRequest(null, email, password);

        Call<AuthResponse> call = apiService.loginUser(loginRequest);
        call.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                buttonLogin.setEnabled(true);
                buttonLogin.setText(R.string.btn_login);

                if (response.isSuccessful() && response.body() != null && response.body().getToken() != null) {
                    AuthResponse authResponse = response.body();
                    // Lưu token VÀ isPinSet
                    saveAuthData(
                            authResponse.getToken(),
                            authResponse.isPinSet(),
                            editTextEmail.getText().toString().trim(),
                            authResponse.getUsername()
                    );
                    Toast.makeText(LoginActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                    if (authResponse.isPinSet()) {
                        navigateToMain();
                    } else {
                        navigateTosetPin();
                    }
                } else {
                    String errorMessage = "Đăng nhập thất bại. ";
                    if (response.code() == 401) {
                        errorMessage += "Email hoặc mật khẩu không đúng.";
                    } else if (response.errorBody() != null) {
                        try {
                            errorMessage += response.errorBody().string();
                        } catch (Exception e) { e.printStackTrace(); }
                    } else {
                        errorMessage += "Lỗi: " + response.code();
                    }
                    Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                buttonLogin.setEnabled(true);
                buttonLogin.setText(R.string.btn_login);
                Toast.makeText(LoginActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveAuthData(String token, boolean isPinSet, String email, String username) {        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(TOKEN_KEY, token);
        editor.putBoolean("isPinSet", isPinSet);
        editor.putString("last_logged_in_email", email);
        editor.putString("last_logged_in_username", username);
        editor.apply();
    }
    private void navigateTosetPin() {
        Intent intent = new Intent(LoginActivity.this, SetPinActivity.class); // Activity mới
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}