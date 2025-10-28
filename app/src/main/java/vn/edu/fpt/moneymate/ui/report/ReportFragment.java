package vn.edu.fpt.moneymate.ui.report;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.tabs.TabLayout;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import vn.edu.fpt.moneymate.R;
import vn.edu.fpt.moneymate.adapter.ReportAdapter;
import vn.edu.fpt.moneymate.model.CategoryReport;
import vn.edu.fpt.moneymate.model.ReportSummaryResponse;
import vn.edu.fpt.moneymate.network.ApiService;
import vn.edu.fpt.moneymate.network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReportFragment extends Fragment {

    private TextView textReportTotalExpense, textReportTotalIncome, textReportTotalNet;
    private TextView textBudgetRemaining, textBudgetTotal;
    private ProgressBar progressBarBudget;
    private TextView textCurrentMonth;
    private ImageButton btnPrevMonth, btnNextMonth;

    private ApiService apiService;
    private NumberFormat currencyFormatter;

    private TabLayout tabLayout;
    private PieChart pieChartBudget;
    private PieChart pieChartReport;
    private RecyclerView recyclerView;
    private ReportAdapter reportAdapter;

    // **SỬA LỖI: Khởi tạo Calendar ở đây hoặc đầu onViewCreated**
    private Calendar currentCalendar;
    private SimpleDateFormat monthFormat = new SimpleDateFormat("yyyy-MM", Locale.US);
    private SimpleDateFormat displayMonthFormat = new SimpleDateFormat("MM/yyyy", Locale.getDefault());


    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_report, container, false);

        currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        // Không khởi tạo Calendar ở đây nữa

        // Ánh xạ Views
        tabLayout = root.findViewById(R.id.tab_layout_report);
        pieChartReport = root.findViewById(R.id.pie_chart_report);
        recyclerView = root.findViewById(R.id.recycler_view_report);
        textReportTotalExpense = root.findViewById(R.id.text_report_total_expense);
        textReportTotalIncome = root.findViewById(R.id.text_report_total_income);
        textReportTotalNet = root.findViewById(R.id.text_report_total_net);
        textBudgetRemaining = root.findViewById(R.id.text_budget_remaining);
        textBudgetTotal = root.findViewById(R.id.text_budget_total);
        pieChartBudget = root.findViewById(R.id.pie_chart_budget);
        textCurrentMonth = root.findViewById(R.id.text_current_month);
        btnPrevMonth = root.findViewById(R.id.btn_prev_month);
        btnNextMonth = root.findViewById(R.id.btn_next_month);

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // **SỬA LỖI: Khởi tạo Calendar NGAY ĐÂY**
        currentCalendar = Calendar.getInstance();

        // Khởi tạo ApiService
        if (getContext() != null) {
            apiService = RetrofitClient.getClient(getContext()).create(ApiService.class);
        } else {
            System.err.println("ReportFragment: Context is null in onViewCreated!");
            // Hiển thị lỗi cho người dùng nếu cần
            Toast.makeText(getActivity(), "Lỗi khởi tạo màn hình báo cáo", Toast.LENGTH_SHORT).show();
            return; // Không thể tiếp tục nếu không có context
        }

        setupTabs();
        setupRecyclerView();
        setupCategoryPieChart();
        setupBudgetPieChart();
        setupMonthNavigation();

        // Tải dữ liệu lần đầu
        updateCurrentMonthDisplay(); // Gọi sau khi đã khởi tạo currentCalendar
        loadSummaryDataFromApi();
    }

    private void setupBudgetPieChart() {
        pieChartBudget.setUsePercentValues(false); // Không dùng % trực tiếp ở đây
        pieChartBudget.getDescription().setEnabled(false);
        pieChartBudget.setDrawHoleEnabled(true);    // Vẽ lỗ ở giữa (Donut)
        pieChartBudget.setHoleColor(Color.TRANSPARENT); // Lỗ trong suốt
        pieChartBudget.setTransparentCircleRadius(58f); // Kích thước vòng trong suốt
        pieChartBudget.setHoleRadius(55f);             // Kích thước lỗ
        pieChartBudget.setDrawCenterText(true);       // Vẽ chữ ở giữa
        pieChartBudget.setCenterTextSize(18f);
        pieChartBudget.setCenterTextColor(Color.DKGRAY);
        pieChartBudget.setRotationEnabled(false);     // Không cho xoay
        pieChartBudget.setHighlightPerTapEnabled(false); // Không cho nhấn vào
        pieChartBudget.getLegend().setEnabled(false);    // Ẩn chú thích
        pieChartBudget.setDrawEntryLabels(false);     // Ẩn nhãn trên các phần
    }
    // Hàm này giờ đã an toàn vì currentCalendar đã được khởi tạo
    private void updateCurrentMonthDisplay() {
        textCurrentMonth.setText(displayMonthFormat.format(currentCalendar.getTime()));
    }

    // ... (Các hàm còn lại giữ nguyên như code bạn đã chọn trên Canvas) ...
    private void setupMonthNavigation() { /* ... giữ nguyên ... */
        btnPrevMonth.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, -1);
            updateCurrentMonthDisplay();
            loadSummaryDataFromApi(); // Tải lại summary
        });
        btnNextMonth.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, 1);
            updateCurrentMonthDisplay();
            loadSummaryDataFromApi(); // Tải lại summary
        });
    }

    private String getSelectedType() { /* ... giữ nguyên ... */
        return tabLayout.getSelectedTabPosition() == 0 ? "expense" : "income";
    }

    private void loadSummaryDataFromApi() {
        if (apiService == null) { /* ... */ return; }
        Call<ReportSummaryResponse> call = apiService.getReportSummary();
        call.enqueue(new Callback<ReportSummaryResponse>() {
            @Override
            public void onResponse(Call<ReportSummaryResponse> call, Response<ReportSummaryResponse> response) {
                if (!isAdded() || getContext() == null) return;
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    ReportSummaryResponse summary = response.body();

                    // Cập nhật Summary Card
                    textReportTotalExpense.setText(currencyFormatter.format(summary.getTotalExpense()));
                    textReportTotalIncome.setText(currencyFormatter.format(summary.getTotalIncome()));
                    textReportTotalNet.setText(currencyFormatter.format(summary.getTotalNet()));

                    // Cập nhật Budget Card Text
                    textBudgetRemaining.setText(currencyFormatter.format(summary.getRemainingBudget()));
                    textBudgetTotal.setText("trên tổng " + currencyFormatter.format(summary.getMonthlyBudget()));

                    // **CẬP NHẬT BIỂU ĐỒ NGÂN SÁCH**
                    updateBudgetPieChart(summary.getTotalExpense(), summary.getMonthlyBudget());

                    // Tải breakdown cho tab hiện tại
                    loadReportData(getSelectedType());
                } else {
                    Toast.makeText(getContext(), "Không thể tải tóm tắt", Toast.LENGTH_SHORT).show();
                    // Reset Budget Chart nếu lỗi
                    updateBudgetPieChart(0, 1); // Hiển thị 0%
                }
            }
            @Override
            public void onFailure(Call<ReportSummaryResponse> call, Throwable t) {
                if (!isAdded() || getContext() == null) return;
                Toast.makeText(getContext(), "Lỗi kết nối summary: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                // Reset Budget Chart nếu lỗi
                updateBudgetPieChart(0, 1); // Hiển thị 0%
            }
        });
    }

    private void updateBudgetPieChart(double totalExpense, double monthlyBudget) {
        if (pieChartBudget == null || getContext() == null) return;

        float spentAmount = (float) Math.abs(totalExpense); // Lấy số dương
        float budgetAmount = (float) monthlyBudget;
        float remainingAmount = Math.max(0, budgetAmount - spentAmount); // Còn lại (không âm)

        float spentPercent = 0f;
        if (budgetAmount > 0) {
            spentPercent = (spentAmount / budgetAmount) * 100f;
        }

        ArrayList<PieEntry> entries = new ArrayList<>();
        ArrayList<Integer> colors = new ArrayList<>();

        // Thêm phần đã chi tiêu
        entries.add(new PieEntry(spentAmount, "Đã chi"));
        // Chọn màu dựa trên % đã chi
        if (spentPercent > 80) {
            colors.add(ContextCompat.getColor(getContext(), R.color.accentRed)); // Đỏ nếu > 80%
        } else if (spentPercent > 50) {
            colors.add(ContextCompat.getColor(getContext(), R.color.primaryOrange)); // Cam nếu > 50%
        } else {
            colors.add(ContextCompat.getColor(getContext(), R.color.accentGreen)); // Xanh nếu <= 50%
        }


        // Thêm phần còn lại (chỉ thêm nếu còn > 0 để tránh lỗi vẽ)
        if (remainingAmount > 0.01) { // Thêm một ngưỡng nhỏ
            entries.add(new PieEntry(remainingAmount, "Còn lại"));
            colors.add(ContextCompat.getColor(getContext(), R.color.backgroundLightGray)); // Màu xám cho phần còn lại
        } else if (spentAmount == 0) {
            // Nếu chưa chi gì, vẽ 1 vòng màu xám
            entries.add(new PieEntry(1f, "Chưa chi")); // Giá trị nhỏ để vẽ
            colors.add(ContextCompat.getColor(getContext(), R.color.backgroundLightGray));
        }


        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setDrawValues(false); // Không hiển thị giá trị trên các phần

        PieData data = new PieData(dataSet);
        pieChartBudget.setData(data);

        // Cập nhật chữ ở giữa
        String centerText = String.format(Locale.US, "%.0f%%", Math.min(spentPercent, 100f)); // Giới hạn ở 100%
        pieChartBudget.setCenterText(centerText);

        pieChartBudget.invalidate(); // Vẽ lại
        pieChartBudget.animateY(1000);
    }
    private void setupTabs() { /* ... giữ nguyên ... */
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_expense));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_income));
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) { loadReportData(getSelectedType()); }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupRecyclerView() { /* ... giữ nguyên ... */
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        reportAdapter = new ReportAdapter(getContext(), new ArrayList<>(), "expense");
        recyclerView.setAdapter(reportAdapter);
    }

    private void setupCategoryPieChart() { /* ... giữ nguyên ... */
        pieChartReport.setUsePercentValues(true);
        pieChartReport.getDescription().setEnabled(false);
        pieChartReport.setExtraOffsets(5, 10, 5, 5);
        pieChartReport.setDragDecelerationFrictionCoef(0.95f);
        pieChartReport.setDrawHoleEnabled(true);
        pieChartReport.setHoleColor(Color.WHITE);
        pieChartReport.setTransparentCircleRadius(61f);
        pieChartReport.setDrawEntryLabels(false);
        pieChartReport.getLegend().setEnabled(false);
    }

    private void loadReportData(String type) { /* ... giữ nguyên ... */
        if (apiService == null) {
            if (getContext() != null) Toast.makeText(getContext(), "Lỗi mạng (breakdown)", Toast.LENGTH_SHORT).show();
            return;
        }
        String currentMonth = monthFormat.format(currentCalendar.getTime());
        Call<List<CategoryReport>> call = apiService.getCategoryBreakdown(type, currentMonth);
        call.enqueue(new Callback<List<CategoryReport>>() {
            @Override
            public void onResponse(Call<List<CategoryReport>> call, Response<List<CategoryReport>> response) {
                if (!isAdded() || getContext() == null) return;
                if (response.isSuccessful() && response.body() != null) {
                    List<CategoryReport> reportList = response.body();
                    updateReportUI(reportList, type);
                } else {
                    Toast.makeText(getContext(), "Không thể tải chi tiết báo cáo", Toast.LENGTH_SHORT).show();
                    updateReportUI(new ArrayList<>(), type);
                }
            }
            @Override
            public void onFailure(Call<List<CategoryReport>> call, Throwable t) {
                if (!isAdded() || getContext() == null) return;
                Toast.makeText(getContext(), "Lỗi kết nối chi tiết: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                updateReportUI(new ArrayList<>(), type);
            }
        });
    }

    // Hàm cập nhật RecyclerView và PieChart Breakdown theo Category (ĐÃ SỬA LỖI)
    private void updateReportUI(List<CategoryReport> reportList, String type) {
        // **1. Kiểm tra các thành phần cần thiết**
        if (reportAdapter == null || pieChartReport == null || getContext() == null) {
            System.err.println("ReportFragment: Views/Context are null in updateReportUI");
            return;
        }

        // **2. Cập nhật RecyclerView Adapter**
        reportAdapter.updateData(reportList, type);

        // **3. Xử lý trường hợp danh sách rỗng**
        if (reportList == null || reportList.isEmpty()) {
            pieChartReport.clear();
            pieChartReport.setCenterText(type.equals("expense") ? "Không có chi tiêu" : "Không có thu nhập");
            pieChartReport.invalidate();
            return;
        }

        // **4. Chuẩn bị dữ liệu cho PieChart**
        ArrayList<PieEntry> pieEntries = new ArrayList<>();
        for (CategoryReport item : reportList) {
            pieEntries.add(new PieEntry((float) Math.abs(item.getTotalAmount()), item.getCategoryName()));
        }

        // **5. Cấu hình PieDataSet**
        PieDataSet dataSet = new PieDataSet(pieEntries, "Phân loại");
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(5f);

        // **SỬA LỖI MÀU SẮC:** Dùng mảng int[] và add vào ArrayList
        ArrayList<Integer> colors = new ArrayList<>();
        if (type.equals("expense")) {
            for (int c : ColorTemplate.MATERIAL_COLORS) colors.add(c);
            for (int c : ColorTemplate.VORDIPLOM_COLORS) colors.add(c);
            colors.add(ContextCompat.getColor(getContext(), R.color.primaryOrange));
        } else {
            colors.add(ContextCompat.getColor(getContext(), R.color.accentGreen));
        }
        dataSet.setColors(colors);

        // Cấu hình đường chỉ dẫn
        dataSet.setValueLinePart1OffsetPercentage(80.f);
        dataSet.setValueLinePart1Length(0.4f);
        dataSet.setValueLinePart2Length(0.4f);
        dataSet.setYValuePosition(PieDataSet.ValuePosition.OUTSIDE_SLICE);

        // **6. Cấu hình PieData**
        PieData data = new PieData(dataSet);

        // **SỬA LỖI FORMAT PERCENTAGE:** Khởi tạo PercentFormatter với PieChart
        // Nó sẽ tự động định dạng thành %
        data.setValueFormatter(new PercentFormatter(pieChartReport)); // <-- Sửa ở đây

        data.setValueTextSize(11f);
        data.setValueTextColor(Color.DKGRAY);

        // **7. Cập nhật PieChart**
        pieChartReport.setData(data);
        pieChartReport.setUsePercentValues(true); // Quan trọng
        pieChartReport.setCenterText(type.equals("expense") ? "Chi tiêu" : "Thu nhập");
        pieChartReport.setCenterTextSize(16f);
        pieChartReport.invalidate(); // Vẽ lại
        pieChartReport.animateY(1100);
    }
}