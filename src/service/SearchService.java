package service;

import model.Account;
import model.Customer;

public class SearchService {
    
    public Customer findCustomer(int customerId) {
        return CreateCustomer.getCustomers().get(customerId);
    }

    public Account findAccount(String accountNumber) {
        return CreateAccount.getAccounts().get(accountNumber);
    }

    public void printAccountHistory(String accountNumber) {
        Account account = findAccount(accountNumber);
        if (account != null) {
            account.printHistory();
        } else {
            System.out.println("Account not found.");
        }
    }

    public void listAllCustomers() {
        for (Customer customer : CreateCustomer.getCustomers().values()) {
            customer.printCustomer();
        }
    }

    public void listAllAccounts() {
        for (Account account : CreateAccount.getAccounts().values()) {
            account.printAccountInfo();
        }
    }
}
