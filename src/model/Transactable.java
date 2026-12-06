package model;

public interface Transactable {
    boolean deposit(double amount);
    boolean withdraw(double amount);
    double getBalance();
}
