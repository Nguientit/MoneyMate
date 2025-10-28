package vn.edu.fpt.moneymate.ui.other;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import vn.edu.fpt.moneymate.R;

public class OtherFragment extends Fragment {

    private TextView settingPinLock;
    private TextView settingLogout;
    // ... (khai báo các TextView khác nếu bạn muốn xử lý click)

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_other, container, false);

        settingPinLock = root.findViewById(R.id.setting_pin_lock);
        settingLogout = root.findViewById(R.id.setting_logout);

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Xử lý sự kiện click cho "Khóa mật mã"
        settingPinLock.setOnClickListener(v -> {
            // **CẬP NHẬT: Dùng NavController để điều hướng**
            NavController navController = Navigation.findNavController(v);
            navController.navigate(R.id.action_navigation_other_to_pinLockFragment);
        });

        // Xử lý sự kiện click cho "Đăng xuất"
        settingLogout.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Hiển thị Dialog xác nhận Đăng xuất", Toast.LENGTH_SHORT).show();
            // (Code logic đăng xuất ở đây)
        });
    }
}