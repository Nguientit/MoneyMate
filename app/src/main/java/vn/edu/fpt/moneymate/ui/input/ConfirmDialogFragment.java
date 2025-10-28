package vn.edu.fpt.moneymate.ui.input;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast; // Thêm Toast để debug
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager; // Import
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;

// Import thư viện Gson
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import vn.edu.fpt.moneymate.R;
// Import các lớp mới
import vn.edu.fpt.moneymate.adapter.ConfirmAdapter;
import vn.edu.fpt.moneymate.model.Transaction;

public class ConfirmDialogFragment extends DialogFragment {

    private String rawJsonResult; // Biến để nhận dữ liệu
    private List<Transaction> transactionList; // Danh sách giao dịch

    private RecyclerView recyclerView;
    private MaterialButton buttonConfirmSave;
    private TextView textMessage;
    private ConfirmAdapter adapter; // Khai báo Adapter

    public ConfirmDialogFragment(String rawJsonResult) {
        this.rawJsonResult = rawJsonResult;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_confirm, container, false);
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        }
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recycler_view_confirm);
        buttonConfirmSave = view.findViewById(R.id.button_confirm_save);
        textMessage = view.findViewById(R.id.text_dialog_message);

        // Bước 1: Parse 'rawJsonResult' (từ String -> List<Transaction>)
        try {
            Gson gson = new Gson();
            Type listType = new TypeToken<ArrayList<Transaction>>() {}.getType();
            transactionList = gson.fromJson(rawJsonResult, listType);
        } catch (Exception e) {
            e.printStackTrace();
            // Nếu lỗi parse, tạo danh sách rỗng
            transactionList = new ArrayList<>();
            Toast.makeText(getContext(), "Lỗi phân tích dữ liệu AI", Toast.LENGTH_SHORT).show();
        }

        // Cập nhật thông báo
        String message = getString(R.string.dialog_confirm_message, transactionList.size());
        textMessage.setText(message);

        // Bước 2: Cài đặt RecyclerView
        adapter = new ConfirmAdapter(getContext(), transactionList);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);


        // Bước 3: Xử lý sự kiện click "XÁC NHẬN LƯU"
        buttonConfirmSave.setOnClickListener(v -> {
            // Đây là nơi bạn sẽ gọi API để lưu 'transactionList' lên Backend (MongoDB)

            System.out.println("LOGIC: Gửi " + transactionList.size() + " giao dịch lên Backend (MongoDB)...");
            // (Code gọi API của bạn (ví dụ: dùng Retrofit/Volley) sẽ ở đây)

            // Sau khi lưu thành công:
            Toast.makeText(getContext(), "Đã lưu thành công!", Toast.LENGTH_SHORT).show();
            dismiss(); // Đóng Dialog xác nhận
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        // Thiết lập kích thước cho Dialog (90% chiều rộng)
        Dialog dialog = getDialog();
        if (dialog != null) {
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.90);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }
}