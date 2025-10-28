package vn.edu.fpt.moneymate.ui.input;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentResultListener;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment; // Sử dụng BottomSheet cho đẹp

import vn.edu.fpt.moneymate.R;

public class CalculatorDialogFragment extends BottomSheetDialogFragment implements View.OnClickListener {

    // Interface để gửi kết quả về Fragment cha
//    public interface CalculatorListener {
//        void onCalculatorResult(String result);
//    }

    private TextView textDisplay;
    private StringBuilder currentInput = new StringBuilder();
//    private CalculatorListener listener;
    private String initialValue; // Giá trị ban đầu (nếu có)
    public static final String REQUEST_KEY = "calculator_request";
    public static final String KEY_RESULT = "calculator_result";
    // Hàm khởi tạo để nhận giá trị ban đầu
    public static CalculatorDialogFragment newInstance(String initialValue) {
        CalculatorDialogFragment fragment = new CalculatorDialogFragment();
        Bundle args = new Bundle();
        args.putString("initialValue", initialValue);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_calculator, container, false);

        textDisplay = view.findViewById(R.id.text_calculator_display);

        // Lấy giá trị ban đầu (nếu có)
        if (getArguments() != null) { /* ... lấy initialValue ... */
            initialValue = getArguments().getString("initialValue", "0");
            if (!initialValue.equals("0") && !initialValue.isEmpty()) { // Sửa kiểm tra isEmpty
                currentInput.append(initialValue);
            }
        }
        updateDisplay();


        // Gắn sự kiện click cho các nút
        view.findViewById(R.id.btn_0).setOnClickListener(this);
        view.findViewById(R.id.btn_1).setOnClickListener(this);
        view.findViewById(R.id.btn_2).setOnClickListener(this);
        view.findViewById(R.id.btn_3).setOnClickListener(this);
        view.findViewById(R.id.btn_4).setOnClickListener(this);
        view.findViewById(R.id.btn_5).setOnClickListener(this);
        view.findViewById(R.id.btn_6).setOnClickListener(this);
        view.findViewById(R.id.btn_7).setOnClickListener(this);
        view.findViewById(R.id.btn_8).setOnClickListener(this);
        view.findViewById(R.id.btn_9).setOnClickListener(this);
        view.findViewById(R.id.btn_00).setOnClickListener(this);
        view.findViewById(R.id.btn_dot).setOnClickListener(this);
        view.findViewById(R.id.btn_ac).setOnClickListener(this);
        view.findViewById(R.id.btn_del).setOnClickListener(this);
        view.findViewById(R.id.btn_ok).setOnClickListener(this);

        return view;
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_ok) {
            // --- SỬA LOGIC NÚT OK ---
            String result = currentInput.length() > 0 ? currentInput.toString() : "0";
            // Tạo Bundle chứa kết quả
            Bundle resultBundle = new Bundle();
            resultBundle.putString(KEY_RESULT, result);
            // Gửi kết quả về Fragment cha thông qua FragmentManager của cha
            getParentFragmentManager().setFragmentResult(REQUEST_KEY, resultBundle);

            dismiss(); // Đóng dialog
            return;
        } else if (id == R.id.btn_ac) {
            currentInput.setLength(0);
        } else if (id == R.id.btn_del) {
            // ... (logic xóa giữ nguyên) ...
            if (currentInput.length() > 0) {
                currentInput.deleteCharAt(currentInput.length() - 1);
            }
        } else if (id == R.id.btn_dot) {
            // ... (logic dấu chấm giữ nguyên) ...
            if (!currentInput.toString().contains(".")) {
                if (currentInput.length() == 0) currentInput.append("0");
                currentInput.append(".");
            }
        } else if (v instanceof Button) {
            // Nút số (0-9) hoặc 00
            String text = ((Button) v).getText().toString();
            // Xử lý trường hợp nhập số 0 đầu tiên
            if (currentInput.length() == 1 && currentInput.toString().equals("0") && !text.equals(".")) {
                if (!text.equals("0") && !text.equals("00")) { // Nếu là 0 rồi nhập số khác 0
                    currentInput.setLength(0); // Xóa số 0 cũ
                } else {
                    // Nếu là 0 rồi nhập 0 hoặc 00, không làm gì cả
                    updateDisplay();
                    return;
                }
            }

            // Giới hạn độ dài (ví dụ: 12 ký tự)
            if (currentInput.length() < 12) {
                // Nếu là 00
                if (text.equals(getString(R.string.calculator_00))) {
                    // Chỉ thêm 00 nếu không phải là số 0 đầu tiên
                    if (currentInput.length() > 0 && !currentInput.toString().equals("0")) {
                        if (currentInput.length() <= 10) { // Đảm bảo đủ chỗ cho 2 số 0
                            currentInput.append("00");
                        } else if (currentInput.length() == 11) {
                            currentInput.append("0"); // Chỉ thêm 1 số 0
                        }
                    }
                } else {
                    if (currentInput.length() == 1 && currentInput.toString().equals("0")) {
                        currentInput.setLength(0); // Xóa số 0 cũ trước khi thêm số mới
                    }
                    currentInput.append(text);
                }
            }
        }
        updateDisplay();
    }

    private void updateDisplay() {
        if (currentInput.length() == 0) {
            textDisplay.setText("0");
        } else {
            textDisplay.setText(currentInput.toString());
        }
    }

    // Ghi đè để dùng style BottomSheet
    @Override
    public int getTheme() {
        return com.google.android.material.R.style.Theme_MaterialComponents_Light_BottomSheetDialog;
    }
}