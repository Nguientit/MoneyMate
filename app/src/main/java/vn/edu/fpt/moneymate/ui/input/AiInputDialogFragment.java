package vn.edu.fpt.moneymate.ui.input;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.Toast; // Import Toast
import com.google.android.material.textfield.TextInputEditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import com.google.android.material.button.MaterialButton;

// Import các lớp mới
import java.util.List;
import vn.edu.fpt.moneymate.R;
import vn.edu.fpt.moneymate.model.Transaction;
import vn.edu.fpt.moneymate.network.AiRequest;
import vn.edu.fpt.moneymate.network.ApiService;
import vn.edu.fpt.moneymate.network.RetrofitClient;
import com.google.gson.Gson; // Import Gson
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AiInputDialogFragment extends DialogFragment {

    private TextInputEditText editTextInput;
    private MaterialButton buttonSave;
    private ApiService apiService; // Thêm ApiService

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_ai_input, container, false);
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        }

        // Khởi tạo ApiService
        apiService = RetrofitClient.getClient(requireContext()).create(ApiService.class);

        editTextInput = view.findViewById(R.id.edit_text_ai_input);
        buttonSave = view.findViewById(R.id.button_ai_save);

        // --- CẬP NHẬT LOGIC CLICK ---
        buttonSave.setOnClickListener(v -> {
            String inputText = editTextInput.getText().toString();
            if (inputText.trim().isEmpty()) {
                Toast.makeText(getContext(), "Vui lòng nhập nội dung", Toast.LENGTH_SHORT).show();
                return;
            }

            // Vô hiệu hóa nút, hiển thị loading
            buttonSave.setEnabled(false);
            buttonSave.setText("Đang xử lý AI...");

            // Gọi API mới
            callAiProcessApi(inputText);
        });

        return view;
    }

    private void callAiProcessApi(String text) {
        // Tạo request body: { "text": "..." }
        AiRequest request = new AiRequest(text);

        Call<List<Transaction>> call = apiService.processAiText(request);

        call.enqueue(new Callback<List<Transaction>>() {
            @Override
            public void onResponse(Call<List<Transaction>> call, Response<List<Transaction>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // THÀNH CÔNG: Gemini đã trả về 1 List<Transaction>
                    List<Transaction> transactions = response.body();

                    // Chuyển List này thành chuỗi JSON để gửi sang ConfirmDialog
                    String jsonResult = new Gson().toJson(transactions);

                    openConfirmDialog(jsonResult); // Mở Dialog xác nhận
                    dismiss(); // Đóng Dialog AI Input

                } else {
                    // THẤT BẠI: Server (hoặc Gemini) báo lỗi
                    Toast.makeText(getContext(), "Lỗi xử lý AI từ server", Toast.LENGTH_SHORT).show();
                    buttonSave.setEnabled(true);
                    buttonSave.setText(R.string.dialog_ai_btn_save);
                }
            }

            @Override
            public void onFailure(Call<List<Transaction>> call, Throwable t) {
                // THẤT BẠI: Không kết nối được (sai IP, mất mạng...)
                Toast.makeText(getContext(), "Không thể kết nối: " + t.getMessage(), Toast.LENGTH_LONG).show();
                buttonSave.setEnabled(true);
                buttonSave.setText(R.string.dialog_ai_btn_save);
            }
        });
    }


    @Override
    public void onStart() {
        // ... (code onStart giữ nguyên) ...
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.90);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private void openConfirmDialog(String jsonResult) {
        ConfirmDialogFragment confirmDialog = new ConfirmDialogFragment(jsonResult);
        confirmDialog.show(getParentFragmentManager(), "ConfirmDialog");
    }
}