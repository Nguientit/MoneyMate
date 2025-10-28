// File mới: Lớp đại diện cho 1 Danh mục
package vn.edu.fpt.moneymate.model;

public class Category {
    private String name;
    private int iconResId;
    private String type;

    public Category(String name, int iconResId, String type) {
        this.name = name;
        this.iconResId = iconResId;
        this.type = type;
    }

    // Getters
    public String getName() {
        return name;
    }

    public int getIconResId() {
        return iconResId;
    }

    public String getType() {
        return type;
    }
}
