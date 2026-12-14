package model;

public class CheckingAccount extends Account {
    private double overdraftLimit;

    public static final double MAX_OVERDRAFT_LIMIT = 10000.0;
    public static final double DEFAULT_OVERDRAFT_LIMIT = 500;

    public CheckingAccount(Customer customer, String accountNumber) {
        super(customer, accountNumber);
        this.overdraftLimit = DEFAULT_OVERDRAFT_LIMIT;
    }

    public CheckingAccount(Customer customer, String accountNumber, double overdraftLimit) {
        super(customer, accountNumber);
        if (!Double.isFinite(overdraftLimit) || overdraftLimit < 0 || overdraftLimit > MAX_OVERDRAFT_LIMIT) {
            throw new IllegalArgumentException("Nice Try. (Overdraft limit must be between 0 and " + MAX_OVERDRAFT_LIMIT + ")");
        }
        this.overdraftLimit = overdraftLimit;
        
    }

    public double getOverdraftLimit() {
        return overdraftLimit;
    }

    public void setOverdraftLimit(double overdraftLimit) {
        if (!Double.isFinite(overdraftLimit) || overdraftLimit < 0 || overdraftLimit > MAX_OVERDRAFT_LIMIT) {
            throw new IllegalArgumentException("Nice Try. (Overdraft limit must be between 0 and " + MAX_OVERDRAFT_LIMIT + ")");
        }
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public String getAccountType() {
        return "Checking Account";
    }

    @Override
    public boolean withdraw(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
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
    @Override 
    public boolean payBill(double amount){
        if (!Double.isFinite(amount) || amount <= 0) {
            System.out.println("Nice try.");
            return false;
        }

        if (amount > balance + overdraftLimit) {
            System.out.println("Insufficient Funds. (Overdraft limit exceeded).");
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
        if (!Double.isFinite(amount) || amount <= 0) {
            System.out.println("Nice try.");
            return false;
        }
        if (amount > balance + overdraftLimit) {
            System.out.println("Insufficient Funds. (Overdraft limit exceeded).");
            return false;
        }
        balance -= amount;
        System.out.println("Successfully Sent " + amount);
        System.out.println("Balance Left: " + getBalance());
        history.addTransaction(new Transaction(TransactionType.TRANSFER, amount, balance));
        return true;
    }
}
