package vn.edu.fpt.moneymate.network;

import android.content.Context; // <-- Import Context

import okhttp3.OkHttpClient; // <-- Import OkHttpClient
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String BASE_URL = "http://10.0.2.2:5000/api/"; // Đã sửa port thành 5000 theo log của bạn

    private static Retrofit retrofit = null;
    private static OkHttpClient okHttpClient = null; // Khai báo OkHttpClient

    // Hàm getClient CHÍNH, yêu cầu Context
    public static Retrofit getClient(Context context) {
        // Chỉ tạo OkHttpClient một lần
        if (okHttpClient == null) {
            okHttpClient = new OkHttpClient.Builder()
                    .addInterceptor(new AuthInterceptor(context)) // <-- THÊM INTERCEPTOR Ở ĐÂY
                    .build();
        }

        // Chỉ tạo Retrofit một lần
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient) // <-- SỬ DỤNG OkHttpClient CÓ INTERCEPTOR
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
}

