package model;

public class SavingsAccount extends Account implements InterestBearing {
    private double interestRate;
    public SavingsAccount(Customer customer, String accountNumber)
    {
        super(customer, accountNumber);
        interestRate = 5.0;
    }
    public SavingsAccount(Customer customer, String accountNumber, double interestRate)
    {
        super(customer, accountNumber);
        this.interestRate = Math.min(100.0, Math.max(0.0, interestRate));
    }

    public double getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(double interestRate)
    {
        this.interestRate = Math.min(100.0, Math.max(0.0, interestRate));
    }

    @Override
    public String getAccountType() {
        return "Savings Account";
    }

    @Override
    public void addInterest()
    {
        if (balance <= 0 || interestRate <= 0) {
            System.out.println("Nice Try.");
            return;
        }
        double amount = balance * (interestRate / 100);
        balance += amount;
        history.addTransaction(new Transaction(TransactionType.INTEREST, amount, balance));
    }
}
