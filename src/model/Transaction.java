package model;

import java.time.LocalDateTime;

public class Transaction {
    private final TransactionType type;
    private final double amount;
    private final double balanceAfter;
    private final LocalDateTime time;
    
    public Transaction(TransactionType type, double amount, double balanceAfter){
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.time = LocalDateTime.now();
    }
    
    public Transaction(TransactionType type, double amount, double balanceAfter, LocalDateTime time) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.time = time;
    }

    public TransactionType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void printTransaction(){
        System.out.println("Transaction type: " + getType());
        System.out.println("Amount: " + getAmount());
        System.out.println("Balance After: " + getBalanceAfter());
        System.out.println("Transaction Date: " + getTime());
    }
}
