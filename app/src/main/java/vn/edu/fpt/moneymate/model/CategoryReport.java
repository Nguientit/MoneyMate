// File mới
package vn.edu.fpt.moneymate.model;

public class CategoryReport {
    private String categoryName;
    private double totalAmount;
    private float percentage; // Tỷ lệ (ví dụ: 0.3 cho 30%)
    private int iconResId; // (Sẽ dùng sau)

    public CategoryReport(String categoryName, double totalAmount, float percentage, int iconResId) {
        this.categoryName = categoryName;
        this.totalAmount = totalAmount;
        this.percentage = percentage;
        this.iconResId = iconResId;
    }

    // Getters
    public String getCategoryName() {
        return categoryName;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public float getPercentage() {
        return percentage;
    }

    public int getIconResId() {
        return iconResId;
    }
}