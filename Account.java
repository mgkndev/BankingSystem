package model;
import structure.TransactionHistory;

public abstract class Account implements Transactable {
    private Customer customer;
    protected double balance;
    private String accountNumber;

    public Account(Customer customer, String accountNumber){
        this.customer = customer;
        this.accountNumber = accountNumber;
    }

    public Customer getCustomer() {
        return customer;
    }

    public String getAccountNumber()
    {
        return accountNumber;
    }

    protected TransactionHistory history = new TransactionHistory();

    public void printHistory() {
        history.printTransactionHistory();
    }

    public abstract String getAccountType();

    @Override
    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public void printAccountInfo() {
        System.out.println(getAccountType() + " | No: " + accountNumber + " | Owner: " + customer.getName() + " | Balance: " + balance);
    }


    @Override
    public boolean deposit(double amount) {
        if(!Double.isFinite(amount) || amount <= 0){
            System.out.println("Nice try.");
            return false;
        }
        balance += amount;
        history.addTransaction(new Transaction(TransactionType.DEPOSIT, amount, balance));
        return true;
    }

    @Override
    public boolean withdraw(double amount) {
        if(amount > balance){
            System.out.println("Insufficient Funds.");
            return false;
        }
        if(!Double.isFinite(amount) || amount <= 0){
            System.out.println("Nice try.");
            return false;
        }
        balance -= amount;
        System.out.println("Successfully Withdrawn " + amount);
        System.out.println("Balance Left: " + getBalance());
        history.addTransaction(new Transaction(TransactionType.WITHDRAW, amount, balance));
        return true;
    }

    @Override 
    public boolean payBill(double amount){
        if(amount > balance){
            System.out.println("Insufficient Funds.");
            return false;
        }
        if(!Double.isFinite(amount) || amount <= 0){
            System.out.println("Nice try.");
            return false;
        }
        balance -= amount;
        System.out.println("Successfully Paid " + amount);
        System.out.println("Balance Left: " + getBalance());
        history.addTransaction(new Transaction(TransactionType.BILL, amount, balance));
        return true;
    }

    @Override
    public boolean send(double amount){
        if(amount > balance){
            System.out.println("Insufficient Funds.");
            return false;
        }
        if(!Double.isFinite(amount) || amount <= 0){
            System.out.println("Nice try.");
            return false;
        }
        balance -= amount;
        System.out.println("Successfully Sent " + amount);
        System.out.println("Balance Left: " + getBalance());
        history.addTransaction(new Transaction(TransactionType.TRANSFER, amount, balance));
        return true;
    }

    @Override 
    public boolean recieve(double amount){
        if(!Double.isFinite(amount) || amount <= 0){
            System.out.println("Nice try.");
            return false;
        }
        balance += amount;
        System.out.println("Successfully Recieved " + amount);
        System.out.println("New Balance: " + getBalance());
        history.addTransaction(new Transaction(TransactionType.TRANSFER, amount, balance));
        return true;
    }

    public TransactionHistory getHistory() {
        return history;
    }
}
