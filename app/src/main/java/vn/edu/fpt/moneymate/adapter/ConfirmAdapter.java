// File mới
package vn.edu.fpt.moneymate.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import vn.edu.fpt.moneymate.R;
import vn.edu.fpt.moneymate.model.Transaction;

public class ConfirmAdapter extends RecyclerView.Adapter<ConfirmAdapter.ConfirmViewHolder> {

    private List<Transaction> transactionList;
    private Context context;
    private NumberFormat currencyFormatter;

    public ConfirmAdapter(Context context, List<Transaction> transactionList) {
        this.context = context;
        this.transactionList = transactionList;
        // Dùng NumberFormat để định dạng tiền tệ VNĐ
        this.currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    }

    @NonNull
    @Override
    public ConfirmViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_item_confirm, parent, false);
        return new ConfirmViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ConfirmViewHolder holder, int position) {
        Transaction transaction = transactionList.get(position);

        holder.textDescriptionValue.setText(transaction.getDescription());
        holder.textTypeValue.setText(transaction.getCategory());

        // Định dạng số tiền
        holder.textAmountValue.setText(currencyFormatter.format(transaction.getAmount()));

        // Đặt màu sắc dựa trên Thu (Income) hay Chi (Expense)
        if (transaction.getAmount() < 0) {
            // Chi (Expense) - Màu đỏ
            holder.textAmountValue.setTextColor(ContextCompat.getColor(context, R.color.accentRed));
        } else {
            // Thu (Income) - Màu xanh lá
            holder.textAmountValue.setTextColor(ContextCompat.getColor(context, R.color.accentGreen));
        }

        // TODO: Xử lý sự kiện click cho "Sửa?"
        holder.textEditCategory.setOnClickListener(v -> {
            // Mở một Dialog khác để cho phép người dùng chọn lại Category
            System.out.println("Edit category for: " + transaction.getDescription());
        });
    }

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    public static class ConfirmViewHolder extends RecyclerView.ViewHolder {
        TextView textTypeValue;
        TextView textDescriptionValue;
        TextView textAmountValue;
        TextView textEditCategory;

        public ConfirmViewHolder(@NonNull View itemView) {
            super(itemView);
            textTypeValue = itemView.findViewById(R.id.text_type_value);
            textDescriptionValue = itemView.findViewById(R.id.text_description_value);
            textAmountValue = itemView.findViewById(R.id.text_amount_value);
            textEditCategory = itemView.findViewById(R.id.text_edit_category);
        }
    }
}
