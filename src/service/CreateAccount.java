package service;
import java.util.HashMap;
import model.Customer;
import model.SavingsAccount;
import model.Account;
import model.CheckingAccount;

public class CreateAccount {
    private static int counter = 0;
    private static HashMap<String, Account> accounts = new HashMap<>();

    public void openCheckingAccount(Customer customer,double overdraftLimit){
        if(customer == null){
            System.out.println("no");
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
