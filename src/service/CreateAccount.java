package service;
import java.util.HashMap;
import model.Customer;
import model.SavingsAccount;
import model.Account;
import model.CheckingAccount;

public class CreateAccount {
    public static final int MAX_ACCOUNTS_PER_CUSTOMER = 3;
    private static int counter = 0;
    private static HashMap<String, Account> accounts = new HashMap<>();

    public static int countCustomerAccounts(Customer customer) {
        if (customer == null) return 0;
        int count = 0;
        for (Account acc : accounts.values()) {
            if (acc.getCustomer() != null && acc.getCustomer().getId() == customer.getId()) {
                count++;
            }
        }
        return count;
    }

    public void openCheckingAccount(Customer customer,double overdraftLimit){
        if(customer == null){
            System.out.println("no");
            return;
        }
        if (countCustomerAccounts(customer) >= MAX_ACCOUNTS_PER_CUSTOMER) {
            System.out.println("Nice try: Maximum account limit reached (" + MAX_ACCOUNTS_PER_CUSTOMER + " accounts per customer).");
            return;
        }
        String accountNumber = "TR-C" + counter;
        CheckingAccount newAccount = new CheckingAccount(customer,accountNumber,overdraftLimit);
        counter++;
        accounts.put(accountNumber,newAccount);
        System.out.println("Checking account successfully created for customer " + customer.getId() + " with account number: " + accountNumber);
    }

    public void openSavingsAccount(Customer customer,double interestRate){
        if(customer == null){
            System.out.println("no");
            return;
        }
        if (countCustomerAccounts(customer) >= MAX_ACCOUNTS_PER_CUSTOMER) {
            System.out.println("Nice try: Maximum account limit reached (" + MAX_ACCOUNTS_PER_CUSTOMER + " accounts per customer).");
            return;
        }
        String accountNumber = "TR-S" + counter;
        SavingsAccount newAccount = new SavingsAccount(customer, accountNumber, interestRate);
        counter++;
        accounts.put(accountNumber, newAccount);
        System.out.println("Savings account successfully created for customer " + customer.getId() + " with account number: " + accountNumber);
    }
    public static HashMap<String,Account> getAccounts(){
        return accounts;
    }
    public static void putLoadedAccount(Account account, int nextCounter) {
        accounts.put(account.getAccountNumber(), account);
        if (nextCounter > counter) {
            counter = nextCounter;
        }
    }
}
