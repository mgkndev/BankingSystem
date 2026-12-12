package model;

public interface Transactable {
    boolean deposit(double amount);
    boolean withdraw(double amount);
    boolean payBill(double amount);
    boolean send(double amount);
    boolean recieve(double amount);
    double getBalance();
}
