package vn.edu.fpt.moneymate.ui.input;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import vn.edu.fpt.moneymate.R;

public class NoteInputDialogFragment extends DialogFragment {

    // Keys cho Fragment Result API
    public static final String REQUEST_KEY = "note_input_request";
    public static final String KEY_RESULT_NOTE = "note_result";
    public static final String KEY_INITIAL_NOTE = "initial_note";

    private TextInputEditText editTextInputNote;
    private MaterialButton buttonSave;
    private Button buttonCancel;
    private String initialNote = "";

    // Hàm tạo instance và truyền ghi chú hiện tại (nếu có)
    public static NoteInputDialogFragment newInstance(String currentNote) {
        NoteInputDialogFragment fragment = new NoteInputDialogFragment();
        Bundle args = new Bundle();
        args.putString(KEY_INITIAL_NOTE, currentNote);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_note_input, container, false);
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        }

        // Lấy ghi chú ban đầu
        if (getArguments() != null) {
            initialNote = getArguments().getString(KEY_INITIAL_NOTE, "");
        }

        // Ánh xạ views
        editTextInputNote = view.findViewById(R.id.edit_text_note_input);
        buttonSave = view.findViewById(R.id.button_note_save);
        buttonCancel = view.findViewById(R.id.button_note_cancel);

        // Hiển thị ghi chú ban đầu
        if (!initialNote.isEmpty() && !initialNote.equals(getString(R.string.hint_note))) {
            editTextInputNote.setText(initialNote);
            editTextInputNote.requestFocus(); // Tự động focus
            editTextInputNote.setSelection(initialNote.length()); // Di chuyển con trỏ về cuối
        }


        // Xử lý sự kiện nút Lưu
        buttonSave.setOnClickListener(v -> {
            String noteResult = editTextInputNote.getText().toString().trim();
            // Tạo Bundle chứa kết quả
            Bundle resultBundle = new Bundle();
            resultBundle.putString(KEY_RESULT_NOTE, noteResult);
            // Gửi kết quả về Fragment cha
            getParentFragmentManager().setFragmentResult(REQUEST_KEY, resultBundle);
            dismiss(); // Đóng dialog
        });

        // Xử lý sự kiện nút Hủy
        buttonCancel.setOnClickListener(v -> dismiss());

        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        // Set kích thước dialog
        Dialog dialog = getDialog();
        if (dialog != null) {
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.90);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            // Tự động mở bàn phím (tùy chọn)
            // dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
    }
}
