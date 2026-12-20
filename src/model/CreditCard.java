package model;

import java.time.LocalDateTime;

public class CreditCard extends BankCard {

    public static final double DEFAULT_CREDIT_LIMIT = 2000.0;
    public static final double MAX_CREDIT_LIMIT = 25000.0;

    private double creditLimit;
    private double currentDebt;

    public CreditCard(String cardId, int customerId, String accountNumber) {
        this(cardId, customerId, accountNumber, DEFAULT_CREDIT_LIMIT);
    }

    public CreditCard(String cardId, int customerId, String accountNumber, double creditLimit) {
        super(cardId, customerId, accountNumber);
        setCreditLimit(creditLimit);
        this.currentDebt = 0.0;
    }

    public CreditCard(String cardId, int customerId, String accountNumber,
                      LocalDateTime issueDate, boolean active,
                      double creditLimit, double currentDebt) {
        super(cardId, customerId, accountNumber, issueDate, active);
        setCreditLimit(creditLimit);
        this.currentDebt = Math.max(0.0, currentDebt);
    }

    public boolean spend(double amount) {
        if (!Double.isFinite(amount) || !isActive() || amount <= 0) {
            System.out.println("Nice Try.");
            return false;
        }
        if (amount > getAvailableLimit()) {
            return false;
        }
        currentDebt += amount;
        return true;
    }

    public boolean payDebt(double amount) {
        if (!Double.isFinite(amount) || amount <= 0 || currentDebt <= 0) {
            System.out.println("Nice Try.");
            return false;
        }
        if (amount > currentDebt) {
            amount = currentDebt;
        }
        currentDebt -= amount;
        return true;
    }

    public double getCreditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(double creditLimit) {
        if (!Double.isFinite(creditLimit) || creditLimit < 0 || creditLimit > MAX_CREDIT_LIMIT) {
            throw new IllegalArgumentException("Credit limit must be between 0 and " + MAX_CREDIT_LIMIT);
        }
        this.creditLimit = creditLimit;
    }

    public double getCurrentDebt() {
        return currentDebt;
    }

    public double getAvailableLimit() {
        return creditLimit - currentDebt;
    }
}