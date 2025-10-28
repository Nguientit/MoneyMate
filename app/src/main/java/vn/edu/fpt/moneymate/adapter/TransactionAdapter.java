// Place this file in: app/src/main/java/vn/edu/fpt/moneymate/adapter/TransactionAdapter.java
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
import vn.edu.fpt.moneymate.model.Transaction;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private Context context;
    private List<Transaction> transactionList;
    private NumberFormat currencyFormatter;

    public TransactionAdapter(Context context, List<Transaction> transactionList) {
        this.context = context;
        this.transactionList = transactionList;
        this.currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction transaction = transactionList.get(position);

        holder.textDescription.setText(transaction.getDescription());
        holder.textAmount.setText(currencyFormatter.format(transaction.getAmount()));

        // **Use real icon based on category name**
        holder.imageCategoryIcon.setImageResource(getIconForCategory(transaction.getCategory())); // Call helper function

        // Set amount text color
        if (transaction.getAmount() < 0) {
            holder.textAmount.setTextColor(ContextCompat.getColor(context, R.color.accentRed));
        } else {
            holder.textAmount.setTextColor(ContextCompat.getColor(context, R.color.accentGreen));
        }
    }

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    public static class TransactionViewHolder extends RecyclerView.ViewHolder {
        ImageView imageCategoryIcon;
        TextView textDescription;
        TextView textAmount;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            imageCategoryIcon = itemView.findViewById(R.id.image_category_icon);
            textDescription = itemView.findViewById(R.id.text_transaction_description);
            textAmount = itemView.findViewById(R.id.text_transaction_amount);
        }
    }

    // Method to update data
    public void updateData(List<Transaction> newTransactions) {
        this.transactionList = newTransactions;
        notifyDataSetChanged();
    }

    // **Helper function to map category name to icon ID**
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