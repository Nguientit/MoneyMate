package vn.edu.fpt.moneymate.ui.other;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import java.util.ArrayList;
import java.util.List;

import vn.edu.fpt.moneymate.R;

public class PinLockFragment extends Fragment implements View.OnClickListener {

    private StringBuilder pinBuilder = new StringBuilder();
    private List<ImageView> pinDots = new ArrayList<>();

    private ImageButton buttonBack;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_pin_lock, container, false);

        // Ánh xạ các dấu chấm PIN
        pinDots.add(root.findViewById(R.id.pin_dot_1));
        pinDots.add(root.findViewById(R.id.pin_dot_2));
        pinDots.add(root.findViewById(R.id.pin_dot_3));
        pinDots.add(root.findViewById(R.id.pin_dot_4));

        // Ánh xạ các nút số
        root.findViewById(R.id.numpad_0).setOnClickListener(this);
        root.findViewById(R.id.numpad_1).setOnClickListener(this);
        root.findViewById(R.id.numpad_2).setOnClickListener(this);
        root.findViewById(R.id.numpad_3).setOnClickListener(this);
        root.findViewById(R.id.numpad_4).setOnClickListener(this);
        root.findViewById(R.id.numpad_5).setOnClickListener(this);
        root.findViewById(R.id.numpad_6).setOnClickListener(this);
        root.findViewById(R.id.numpad_7).setOnClickListener(this);
        root.findViewById(R.id.numpad_8).setOnClickListener(this);
        root.findViewById(R.id.numpad_9).setOnClickListener(this);
        root.findViewById(R.id.numpad_delete).setOnClickListener(this);

        // Nút Back
        buttonBack = root.findViewById(R.id.button_back);
        buttonBack.setOnClickListener(v -> {
            // Quay lại màn hình Other
            Navigation.findNavController(v).popBackStack();
        });

        return root;
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.numpad_delete) {
            // Xử lý xóa
            if (pinBuilder.length() > 0) {
                pinBuilder.deleteCharAt(pinBuilder.length() - 1);
            }
        } else if (v instanceof TextView) {
            // Xử lý nhập số (chỉ cho phép 4 ký tự)
            if (pinBuilder.length() < 4) {
                pinBuilder.append(((TextView) v).getText());
            }
        }

        updatePinDots(); // Cập nhật giao diện dấu chấm

        // Kiểm tra nếu đã nhập đủ 4 số
        if (pinBuilder.length() == 4) {
            checkPin();
        }
    }

    private void updatePinDots() {
        for (int i = 0; i < pinDots.size(); i++) {
            if (i < pinBuilder.length()) {
                pinDots.get(i).setActivated(true); // Dùng state_activated
            } else {
                pinDots.get(i).setActivated(false);
            }
        }
    }

    private void checkPin() {
        String enteredPin = pinBuilder.toString();
        // TODO: Logic kiểm tra/lưu PIN thật

        Toast.makeText(getContext(), "PIN đã nhập: " + enteredPin, Toast.LENGTH_SHORT).show();

        // Sau khi kiểm tra, reset
        pinBuilder.setLength(0);

        // Cập nhật lại dots (delay 1 chút cho đẹp)
        new android.os.Handler().postDelayed(this::updatePinDots, 200);

        // (Trong tương lai, nếu PIN đúng, bạn sẽ quay lại)
        // Navigation.findNavController(getView()).popBackStack();
    }
}
