package vn.edu.fpt.moneymate.network;

import java.util.List;

import retrofit2.http.GET;
import retrofit2.http.Query;
import vn.edu.fpt.moneymate.model.Transaction;
import vn.edu.fpt.moneymate.model.ReportSummaryResponse;
import vn.edu.fpt.moneymate.model.CategoryReport;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

// (class BatchSaveResponse giữ nguyên)
class BatchSaveResponse {
    public boolean success;
    public String message;
}


// Class mới cho Request Body của Verify PIN

public interface ApiService {

    // API Lưu (đã có)
    @POST("transactions/batch-save")
    Call<BatchSaveResponse> saveBatchTransactions(@Body List<Transaction> transactions);

    @POST("ai/process-text")
    Call<List<Transaction>> processAiText(@Body AiRequest request);

    @GET("reports/summary")
    Call<ReportSummaryResponse> getReportSummary();

    @GET("reports/category-breakdown")
    Call<List<CategoryReport>> getCategoryBreakdown(
            @Query("type") String type,
            @Query("month") String month
    );

    @POST("auth/login")
    Call<AuthResponse> loginUser(@Body AuthRequest request);

    @POST("auth/register")
    Call<AuthResponse> registerUser(@Body AuthRequest request);

    // Backend trả về chính Transaction đã lưu (bao gồm cả _id từ MongoDB)
    @POST("transactions") // Endpoint là /api/transactions (POST)
    Call<Transaction> saveSingleTransaction(@Body Transaction transaction);

    @GET("transactions") // Endpoint là /api/transactions (GET)
    Call<List<Transaction>> getTransactionsByDate(
            @Query("date") String date // Định dạng "YYYY-MM-DD"
    );

    @POST("auth/set-pin")
    Call<AuthResponse> setPin(@Body SetPinRequest request);

    // API MỚI: Xác thực PIN (Không yêu cầu token)
    @POST("auth/verify-pin")
    Call<AuthResponse> verifyPin(@Body VerifyPinRequest request);
}