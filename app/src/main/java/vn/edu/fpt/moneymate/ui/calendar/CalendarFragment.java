package vn.edu.fpt.moneymate.ui.calendar;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CalendarView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import vn.edu.fpt.moneymate.R;
import vn.edu.fpt.moneymate.adapter.TransactionAdapter;
import vn.edu.fpt.moneymate.model.Transaction;
import vn.edu.fpt.moneymate.network.ApiService;
import vn.edu.fpt.moneymate.network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CalendarFragment extends Fragment {

    // ... (các biến giữ nguyên) ...
    private CalendarView calendarView;
    private TextView textSummaryIncome, textSummaryExpense, textSummaryTotal;
    private RecyclerView recyclerViewCalendar;
    private TransactionAdapter transactionAdapter;
    private ApiService apiService;
    private NumberFormat currencyFormatter;
    private SimpleDateFormat apiDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_calendar, container, false);

        currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        // Khởi tạo ApiService VỚI Context an toàn hơn trong onViewCreated
        // apiService = RetrofitClient.getClient(getContext()).create(ApiService.class);

        // Ánh xạ Views
        calendarView = root.findViewById(R.id.calendar_view);
        textSummaryIncome = root.findViewById(R.id.text_summary_income);
        textSummaryExpense = root.findViewById(R.id.text_summary_expense);
        textSummaryTotal = root.findViewById(R.id.text_summary_total);
        recyclerViewCalendar = root.findViewById(R.id.recycler_view_calendar);

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Khởi tạo ApiService ở đây (an toàn hơn)
        if (getContext() != null) {
            apiService = RetrofitClient.getClient(getContext()).create(ApiService.class);
        } else {
            // Xử lý trường hợp context null (hiếm khi xảy ra ở đây)
            System.err.println("CalendarFragment: Context is null in onViewCreated!");
            return; // Không thể tiếp tục nếu không có context
        }


        setupRecyclerView();
        setupCalendarView();

        // Tải dữ liệu cho ngày hiện tại khi mở màn hình
        loadTransactionsForDate(Calendar.getInstance());
    }

    private void setupRecyclerView() { /* ... giữ nguyên ... */
        recyclerViewCalendar.setLayoutManager(new LinearLayoutManager(getContext()));
        transactionAdapter = new TransactionAdapter(getContext(), new ArrayList<>());
        recyclerViewCalendar.setAdapter(transactionAdapter);
    }

    private void setupCalendarView() { /* ... giữ nguyên ... */
        calendarView.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(@NonNull CalendarView view, int year, int month, int dayOfMonth) {
                Calendar selectedCalendar = Calendar.getInstance();
                selectedCalendar.set(year, month, dayOfMonth);
                loadTransactionsForDate(selectedCalendar);
            }
        });
    }

    private void loadTransactionsForDate(Calendar calendar) {
        // Kiểm tra apiService trước khi gọi
        if (apiService == null) {
            if (getContext() != null) Toast.makeText(getContext(), "Lỗi khởi tạo mạng", Toast.LENGTH_SHORT).show();
            return;
        }

        String dateString = apiDateFormat.format(calendar.getTime());
        System.out.println("Đang tải giao dịch cho ngày: " + dateString);

        Call<List<Transaction>> call = apiService.getTransactionsByDate(dateString);

        call.enqueue(new Callback<List<Transaction>>() {
            @Override
            public void onResponse(Call<List<Transaction>> call, Response<List<Transaction>> response) {
                // **KIỂM TRA TRƯỚC KHI DÙNG CONTEXT HOẶC VIEW**
                if (!isAdded() || getContext() == null) {
                    System.out.println("CalendarFragment: Fragment detached before onResponse");
                    return; // Fragment đã bị hủy, không làm gì cả
                }

                if (response.isSuccessful() && response.body() != null) {
                    List<Transaction> transactions = response.body();
                    System.out.println("Đã tải " + transactions.size() + " giao dịch.");
                    updateUI(transactions);
                } else {
                    Toast.makeText(getContext(), "Không thể tải giao dịch (Lỗi: " + response.code() + ")", Toast.LENGTH_SHORT).show();
                    updateUI(new ArrayList<>());
                }
            }

            @Override
            public void onFailure(Call<List<Transaction>> call, Throwable t) {
                // **KIỂM TRA TRƯỚC KHI DÙNG CONTEXT HOẶC VIEW**
                if (!isAdded() || getContext() == null) {
                    System.out.println("CalendarFragment: Fragment detached before onFailure");
                    return; // Fragment đã bị hủy, không làm gì cả
                }
                // Dòng 115 giờ đã an toàn
                Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                updateUI(new ArrayList<>());
            }
        });
    }

    // Hàm cập nhật giao diện (Summary Card và RecyclerView)
    private void updateUI(List<Transaction> transactions) {
        // **KIỂM TRA VIEW TRƯỚC KHI CẬP NHẬT** (phòng trường hợp view bị hủy)
        if (textSummaryIncome == null || textSummaryExpense == null || textSummaryTotal == null || transactionAdapter == null) {
            System.out.println("CalendarFragment: Views are null in updateUI");
            return;
        }

        double dailyIncome = 0;
        double dailyExpense = 0;

        for (Transaction tx : transactions) {
            if (tx.getAmount() > 0) {
                dailyIncome += tx.getAmount();
            } else {
                dailyExpense += tx.getAmount();
            }
        }
        double dailyTotal = dailyIncome + dailyExpense;

        textSummaryIncome.setText(currencyFormatter.format(dailyIncome));
        textSummaryExpense.setText(currencyFormatter.format(dailyExpense));
        textSummaryTotal.setText(currencyFormatter.format(dailyTotal));

        transactionAdapter.updateData(transactions);
    }
}

