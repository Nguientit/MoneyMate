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
import vn.edu.fpt.moneymate.network.SetPinRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SetPinActivity extends AppCompatActivity implements View.OnClickListener {

    private enum PinState { SETTING_PIN, CONFIRM_PIN }

    private PinState currentState = PinState.SETTING_PIN;
    private StringBuilder currentInput = new StringBuilder();
    private String firstPin = "";
    private List<ImageView> pinDots = new ArrayList<>();
    private TextView textInstruction; // **SỬA LỖI: Ánh xạ thành công**
    private ApiService apiService;

    private static final String PREFS_NAME = LoginActivity.PREFS_NAME;
    private static final String IS_PIN_SET_KEY = LoginActivity.IS_PIN_SET_KEY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_pin);

        apiService = RetrofitClient.getClient(this).create(ApiService.class);

        // **SỬA LỖI: Ánh xạ TextView instruction**
        textInstruction = findViewById(R.id.text_pin_instruction);

        // Ánh xạ PIN Dots
        pinDots.add(findViewById(R.id.pin_dot_1));
        pinDots.add(findViewById(R.id.pin_dot_2));
        pinDots.add(findViewById(R.id.pin_dot_3));
        pinDots.add(findViewById(R.id.pin_dot_4));

        setupNumpadListeners();

        updateUI();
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
        } else if (v instanceof Button || v instanceof TextView) { // Chấp nhận cả TextView
            if (currentInput.length() < 4) {
                if (v.getId() != R.id.numpad_delete && v.getId() != R.id.numpad_include) {
                    currentInput.append(((TextView) v).getText());
                }
            }
        }

        updatePinDots();

        if (currentInput.length() == 4) {
            handlePinComplete(currentInput.toString());
        }
    }

    private void updatePinDots() {
        for (int i = 0; i < 4; i++) {
            pinDots.get(i).setActivated(i < currentInput.length());
        }
    }

    private void updateUI() {
        if (currentState == PinState.SETTING_PIN) {
            textInstruction.setText("Vui lòng nhập mã PIN mới (4 số)");
        } else {
            textInstruction.setText("Xác nhận lại mã PIN");
        }
        updatePinDots();
    }

    private void handlePinComplete(String pin) {
        if (currentState == PinState.SETTING_PIN) {
            firstPin = pin;
            currentInput.setLength(0); // Reset input
            currentState = PinState.CONFIRM_PIN;
            updateUI();
            Toast.makeText(this, "Nhập lại mã PIN để xác nhận", Toast.LENGTH_SHORT).show();

        } else { // CONFIRM_PIN
            if (pin.equals(firstPin)) {
                sendPinToServer(pin);
            } else {
                Toast.makeText(this, "Mã PIN không khớp. Vui lòng thử lại.", Toast.LENGTH_LONG).show();
                currentInput.setLength(0);
                currentState = PinState.SETTING_PIN;
                updateUI();
            }
        }
    }

    private void sendPinToServer(String pin) {
        setNumpadEnabled(false);
        textInstruction.setText("Đang lưu PIN...");

        Call<AuthResponse> call = apiService.setPin(new SetPinRequest(pin));
        call.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                setNumpadEnabled(true);
                if (response.isSuccessful()) {
                    SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                    prefs.edit().putBoolean(IS_PIN_SET_KEY, true).apply();

                    Toast.makeText(SetPinActivity.this, "Cài đặt PIN thành công!", Toast.LENGTH_LONG).show();

                    Intent intent = new Intent(SetPinActivity.this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(SetPinActivity.this, "Lỗi server: Không thể lưu PIN", Toast.LENGTH_LONG).show();
                    currentInput.setLength(0);
                    currentState = PinState.SETTING_PIN;
                    updateUI();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                setNumpadEnabled(true);
                Toast.makeText(SetPinActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_LONG).show();
                currentInput.setLength(0);
                currentState = PinState.SETTING_PIN;
                updateUI();
            }
        });
    }

    private void setNumpadEnabled(boolean enabled) {
        View numpadInclude = findViewById(R.id.numpad_include); // **SỬA LỖI**
        if (numpadInclude != null) {
            numpadInclude.setEnabled(enabled);
            numpadInclude.setAlpha(enabled ? 1.0f : 0.5f);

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