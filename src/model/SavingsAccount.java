package model;

public class SavingsAccount extends Account implements InterestBearing {
    private double interestRate;
    public static final double MAX_INTEREST_RATE = 25.0;
    public static final double DEFAULT_INTEREST_RATE = 5.0;

    public SavingsAccount(Customer customer, String accountNumber)
    {
        super(customer, accountNumber);
        interestRate = DEFAULT_INTEREST_RATE;
    }
    public SavingsAccount(Customer customer, String accountNumber, double interestRate)
    {
        super(customer, accountNumber);
        if (!Double.isFinite(interestRate) || interestRate <= 0 || interestRate > MAX_INTEREST_RATE) {
            throw new IllegalArgumentException("Nice Try. (Interest rate must be between 0.1% and " + MAX_INTEREST_RATE + "%)");
        }
        this.interestRate = interestRate;
    }

    public double getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(double interestRate)
    {
        if (!Double.isFinite(interestRate) || interestRate <= 0 || interestRate > MAX_INTEREST_RATE) {
            throw new IllegalArgumentException("Nice Try. (Interest rate must be between 0.1% and " + MAX_INTEREST_RATE + "%)");
        }
        this.interestRate = interestRate;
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
