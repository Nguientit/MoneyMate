// File mới
package vn.edu.fpt.moneymate.network;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

import vn.edu.fpt.moneymate.ui.auth.LoginActivity;
public class AuthInterceptor implements Interceptor {

    private Context context;
    // Tên file SharedPreferences và key phải khớp với LoginActivity
    private static final String PREFS_NAME = "auth_prefs";
    private static final String TOKEN_KEY = "jwt_token";

    public AuthInterceptor(Context context) {
        this.context = context.getApplicationContext(); // Dùng ApplicationContext để tránh memory leak
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        // Lấy yêu cầu gốc
        Request originalRequest = chain.request();

        // Lấy token từ SharedPreferences
        SharedPreferences prefs = context.getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE);
        String token = prefs.getString(LoginActivity.TOKEN_KEY, null);

        // Tạo yêu cầu mới (builder) từ yêu cầu gốc
        Request.Builder builder = originalRequest.newBuilder();

        // Nếu có token, thêm Header Authorization
        if (token != null && !token.isEmpty()) {
            builder.header("Authorization", "Bearer " + token);
            System.out.println("Interceptor: Adding Auth Header with token: Bearer " + token.substring(0, 10) + "..."); // Log để debug
        } else {
            System.out.println("Interceptor: No token found in SharedPreferences."); // Log để debug
        }

        // Xây dựng yêu cầu mới với header (nếu có)
        Request newRequest = builder.build();

        // Cho phép yêu cầu đi tiếp với yêu cầu mới
        return chain.proceed(newRequest);
    }
}
