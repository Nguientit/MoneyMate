// File mới
package vn.edu.fpt.moneymate.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import vn.edu.fpt.moneymate.R;
import vn.edu.fpt.moneymate.model.CategoryReport;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ReportViewHolder> {

    private Context context;
    private List<CategoryReport> reportList;
    private NumberFormat currencyFormatter;
    private String reportType; // "expense" hoặc "income"

    public ReportAdapter(Context context, List<CategoryReport> reportList, String reportType) {
        this.context = context;
        this.reportList = reportList;
        this.reportType = reportType;
        this.currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_item_report_category, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        CategoryReport item = reportList.get(position);

        holder.textCategoryName.setText(item.getCategoryName());
        holder.textCategoryAmount.setText(currencyFormatter.format(item.getTotalAmount()));
        String percentageText = String.format(Locale.US, "%.1f%%", item.getPercentage() * 100);
        holder.textCategoryPercentage.setText(percentageText);

        holder.imageCategoryIcon.setImageResource(getIconForCategory(item.getCategoryName())); // Gọi hàm helper

        if (reportType.equals("expense")) {
            holder.textCategoryAmount.setTextColor(ContextCompat.getColor(context, R.color.accentRed));
        } else {
            holder.textCategoryAmount.setTextColor(ContextCompat.getColor(context, R.color.accentGreen));
        }
    }

    @Override
    public int getItemCount() {
        return reportList.size();
    }

    public static class ReportViewHolder extends RecyclerView.ViewHolder {
        ImageView imageCategoryIcon;
        TextView textCategoryName;
        TextView textCategoryAmount;
        TextView textCategoryPercentage;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            imageCategoryIcon = itemView.findViewById(R.id.image_category_icon);
            textCategoryName = itemView.findViewById(R.id.text_category_name);
            textCategoryAmount = itemView.findViewById(R.id.text_category_amount);
            textCategoryPercentage = itemView.findViewById(R.id.text_category_percentage);
        }
    }

    // Hàm để cập nhật dữ liệu khi đổi tab
    public void updateData(List<CategoryReport> newList, String newType) {
        this.reportList = newList;
        this.reportType = newType;
        notifyDataSetChanged();
    }

    private int getIconForCategory(String categoryName) {
        if (categoryName == null) return R.drawable.ic_category_other; // Default

        switch (categoryName) {
            // Expense Categories
            case "Ăn uống":         return R.drawable.ic_category_food;
            case "Di chuyển":       return R.drawable.ic_category_transport;
            case "Mua sắm":         return R.drawable.ic_category_shopping;
            case "Giải trí":        return R.drawable.ic_category_entertainment;
            case "Hóa đơn":         return R.drawable.ic_category_bills;
            case "Y tế":            return R.drawable.ic_category_health;
            case "Giáo dục":        return R.drawable.ic_category_education;
            case "Nhà cửa":         return R.drawable.ic_category_home;
            case "Mỹ phẩm":         return R.drawable.ic_category_cosmetics;
            case "Giặt giũ":        return R.drawable.ic_category_laundry;
            case "Phí liên lạc":     return R.drawable.ic_category_phone;

            // Income Categories
            case "Tiền lương":      return R.drawable.ic_income_salary;
            case "Phụ cấp":         return R.drawable.ic_income_allowance;
            case "Tiền thưởng":     return R.drawable.ic_income_bonus;
            case "Thu nhập phụ":    return R.drawable.ic_income_side;
            case "Đầu tư":          return R.drawable.ic_income_investment;
            case "Thu nhập khác":   return R.drawable.ic_income_other; // Make sure this icon exists

            // Default
            default:                return R.drawable.ic_category_other;
        }
    }
}