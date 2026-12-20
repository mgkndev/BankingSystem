package model;

import java.time.LocalDate;

public class Bill {
    private final String billId;
    private final String billType;
    private final double amount;
    private final LocalDate dueDate;
    private boolean paid;

    public Bill(String billId, String billType, double amount, LocalDate dueDate) {
        this.billId = billId;
        this.billType = billType;
        this.amount = amount;
        this.dueDate = dueDate;
        this.paid = false;
    }

    public String getBillId() { return billId; }
    public String getBillType() { return billType; }
    public double getAmount() { return amount; }
    public LocalDate getDueDate() { return dueDate; }
    public boolean isPaid() { return paid; }
    public void markPaid() { this.paid = true; }

    @Override
    public String toString() {
        return String.format("%s | ₺%.2f | Due: %s", billType, amount, dueDate);
    }
}