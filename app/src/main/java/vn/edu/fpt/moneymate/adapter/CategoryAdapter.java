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
import com.google.android.material.card.MaterialCardView;

import java.util.List;

import vn.edu.fpt.moneymate.R;
import vn.edu.fpt.moneymate.model.Category;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private List<Category> categoryList;
    private Context context;
    private int selectedPosition = RecyclerView.NO_POSITION;
    private OnCategorySelectedListener listener;

    public interface OnCategorySelectedListener {
        void onCategorySelected(Category category);
        void onCategoryDeselected();
    }
    public CategoryAdapter(Context context, List<Category> categoryList, OnCategorySelectedListener listener) {
        this.context = context;
        this.categoryList = categoryList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.grid_item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categoryList.get(position);

        holder.textCategoryName.setText(category.getName());
        holder.imageCategoryIcon.setImageResource(category.getIconResId());

        // Cập nhật trạng thái được chọn (selected)
        if (selectedPosition == position) {
            holder.cardCategory.setStrokeColor(ContextCompat.getColor(context, R.color.primaryOrange));
            holder.cardCategory.setStrokeWidth(4);
        } else {
            holder.cardCategory.setStrokeColor(ContextCompat.getColor(context, R.color.backgroundLightGray));
            holder.cardCategory.setStrokeWidth(1);
        }

        // Click listener
        holder.itemView.setOnClickListener(v -> {
            int previousSelected = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            if (selectedPosition == RecyclerView.NO_POSITION) return;

            if (previousSelected != -1) notifyItemChanged(previousSelected);
            notifyItemChanged(selectedPosition);
        });
        holder.cardCategory.setOnClickListener(v -> { // <--- THAY ĐỔI Ở ĐÂY
            int clickedPosition = holder.getAdapterPosition();
            if (clickedPosition == RecyclerView.NO_POSITION) return;

            if (selectedPosition == clickedPosition) {
                // Bỏ chọn
                int oldPosition = selectedPosition;
                selectedPosition = RecyclerView.NO_POSITION;
                notifyItemChanged(oldPosition);
                if (listener != null) listener.onCategoryDeselected();

            } else {
                // Chọn mới
                int oldPosition = selectedPosition;
                selectedPosition = clickedPosition;
                if (oldPosition != RecyclerView.NO_POSITION) {
                    notifyItemChanged(oldPosition);
                }
                notifyItemChanged(selectedPosition);
                if (listener != null) listener.onCategorySelected(categoryList.get(selectedPosition));
            }
        });
    }


    @Override
    public int getItemCount() {
        return categoryList.size();
    }

    // Lớp ViewHolder để giữ các View
    public static class CategoryViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardCategory;
        ImageView imageCategoryIcon;
        TextView textCategoryName;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            cardCategory = itemView.findViewById(R.id.card_category);
            imageCategoryIcon = itemView.findViewById(R.id.image_category_icon);
            textCategoryName = itemView.findViewById(R.id.text_category_name);
        }
    }

    // Hàm để lấy Category đang được chọn
    public Category getSelectedCategory() {
        if (selectedPosition != -1 && selectedPosition < categoryList.size()) {
            return categoryList.get(selectedPosition);
        }
        return null;
    }

    // Hàm clearSelection (đã có)
    public void clearSelection() {
        if (selectedPosition != RecyclerView.NO_POSITION) {
            int oldPosition = selectedPosition;
            selectedPosition = RecyclerView.NO_POSITION;
            notifyItemChanged(oldPosition);
            if (listener != null) listener.onCategoryDeselected();
        }
    }
}

