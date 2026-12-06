package model;

public class CheckingAccount extends Account {
    private double overdraftLimit;

    public CheckingAccount(Customer customer) {
        super(customer);
        this.overdraftLimit = 500.0;
    }

    public CheckingAccount(Customer customer, double overdraftLimit) {
        super(customer);
        this.overdraftLimit = overdraftLimit;
    }

    public double getOverdraftLimit() {
        return overdraftLimit;
    }

    public void setOverdraftLimit(double overdraftLimit) {
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public String getAccountType() {
        return "Checking Account";
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Nice try.");
            return false;
        }

        if (amount > balance + overdraftLimit) {
            System.out.println("Insufficient Funds. (Overdraft limit exceeded).");
            return false;
        }

        balance -= amount;
        System.out.println("Successfully Withdrawn " + amount);
        System.out.println("Balance Left:  " + getBalance());
        history.addTransaction(new Transaction(TransactionType.WITHDRAW, amount, balance));
        return true;
    }
}