package service;

import model.Account;
import model.CheckingAccount;
import model.Customer;

public class AdminService {
    private final SearchService searchService = new SearchService();

    public Customer adminFindCustomer(int id){
        if(!requireAdmin()){
            return null;
        }
        return searchService.findCustomer(id);
    }

    public Account adminFindAccount(String id){
        if(!requireAdmin()){
            return null;
        }
        return searchService.findAccount(id);
    }

    public void adminListCustomers() {
        if (!requireAdmin()) {
            return;
        }
        searchService.listAllCustomers();
    }

    public void adminListAccounts() {
        if (!requireAdmin()) {
            return;
        }
        searchService.listAllAccounts();
    }

    public boolean adminAddMoney(String accountNumber, double amount) {
        if (!requireAdmin()) {
            return false;
        }
        Account account = searchService.findAccount(accountNumber);
        if (account == null) {
            System.out.println("Account not found.");
            return false;
        }
        return account.deposit(amount);
    }

    public boolean adminRemoveMoney(String accountNumber, double amount) {
        if (!requireAdmin()) {
            return false;
        }
        Account account = searchService.findAccount(accountNumber);
        if (account == null) {
            System.out.println("Account not found.");
            return false;
        }
        return account.withdraw(amount);
    }

    public boolean adminSetOverdraftLimit(String accountNumber, double overdraftLimit) {
        if (!requireAdmin()) {
            return false;
        }
        Account account = searchService.findAccount(accountNumber);
        if (account == null) {
            System.out.println("Account not found.");
            return false;
        }
        if (account.getClass() != CheckingAccount.class) {
            System.out.println("Overdraft limit can only be changed for checking accounts.");
            return false;
        }
        if (overdraftLimit < 0) {
            System.out.println("Overdraft limit cannot be negative.");
            return false;
        }
        ((CheckingAccount) account).setOverdraftLimit(overdraftLimit);
        return true;
    }

    public boolean adminDeleteAccount(String accountNumber) {
        if (!requireAdmin()) {
            return false;
        }
        Account account = searchService.findAccount(accountNumber);
        if (account == null) {
            System.out.println("Account not found.");
            return false;
        }
        CreateAccount.getAccounts().remove(accountNumber);
        return true;
    }

    public boolean adminDeleteCustomer(int customerId) {
        if (!requireAdmin()) {
            return false;
        }
        Customer customer = searchService.findCustomer(customerId);
        if (customer == null) {
            System.out.println("Customer not found.");
            return false;
        }
        for (Account account : CreateAccount.getAccounts().values()) {
            if (account.getCustomer() == customer) {
                System.out.println("Delete the customer's accounts before deleting the customer.");
                return false;
            }
        }
        new CreateCustomer().deleteCustomer(customerId);
        return true;
    }

    public void adminProcessNextServiceRequest(BankService bankService) {
        if (!requireAdmin()) {
            return;
        }
        if (bankService == null) {
            System.out.println("Bank service is unavailable.");
            return;
        }
        bankService.proccessNextServiceRequest();
    }

    private boolean requireAdmin() {
        if (!AuthService.isAdmin()) {
            System.out.println("Admin login required.");
            return false;
        }
        return true;
    }
}
