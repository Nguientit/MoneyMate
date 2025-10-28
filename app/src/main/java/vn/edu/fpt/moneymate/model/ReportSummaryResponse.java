// File mới
package vn.edu.fpt.moneymate.model;

// Lớp này phải khớp 100% với JSON mà Backend trả về
public class ReportSummaryResponse {
    private boolean success;
    private double totalExpense;
    private double totalIncome;
    private double totalNet;
    private double monthlyBudget;
    private double remainingBudget;

    // Getters (Retrofit/Gson cần để map dữ liệu)
    public boolean isSuccess() { return success; }
    public double getTotalExpense() { return totalExpense; }
    public double getTotalIncome() { return totalIncome; }
    public double getTotalNet() { return totalNet; }
    public double getMonthlyBudget() { return monthlyBudget; }
    public double getRemainingBudget() { return remainingBudget; }
}
