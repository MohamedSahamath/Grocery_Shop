package lk.ijse.sfafoodshop.model;

public class FinanceRow {
    private String month;
    private int year;
    private double amount1;
    private double amount2;
    private double amount3;
    private double amount4;
    private double amount5;

    public FinanceRow() {}
    public FinanceRow(String month, int year, double amount1, double amount2, double amount3, double amount4, double amount5) {
        this.month = month; this.year = year; this.amount1 = amount1; this.amount2 = amount2; this.amount3 = amount3; this.amount4 = amount4; this.amount5 = amount5;
    }
    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public double getAmount1() { return amount1; }
    public void setAmount1(double amount1) { this.amount1 = amount1; }
    public double getAmount2() { return amount2; }
    public void setAmount2(double amount2) { this.amount2 = amount2; }
    public double getAmount3() { return amount3; }
    public void setAmount3(double amount3) { this.amount3 = amount3; }
    public double getAmount4() { return amount4; }
    public void setAmount4(double amount4) { this.amount4 = amount4; }
    public double getAmount5() { return amount5; }
    public void setAmount5(double amount5) { this.amount5 = amount5; }
}
