// File mới: Lớp đại diện cho 1 Giao dịch (đã được AI bóc tách)
package vn.edu.fpt.moneymate.model;

import java.io.Serializable;
import java.util.Date;

// Implement Serializable để có thể truyền giữa các Dialog/Fragment
public class Transaction implements Serializable {
    private String type; // "expense" hoặc "income"
    private String category; // "Ăn uống", "Tiền lương",...
    private String description; // "Ăn phở", "Lương tháng 10",...
    private double amount; // Số tiền (chi là âm, thu là dương)
    private Date date;
    // Constructor rỗng cần thiết cho việc parse JSON (ví dụ dùng Gson)
    public Transaction() {
    }

    // Constructor đầy đủ
    public Transaction(String type, String category, String description, double amount) {
        this.type = type;
        this.category = category;
        this.description = description;
        this.amount = amount;
    }

    // Getters and Setters
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }
    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }
}

