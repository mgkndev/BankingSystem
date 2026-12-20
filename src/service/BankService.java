package service;

import model.Account;
import model.Customer;
import model.ServiceRequest;
import model.Transaction;
import model.TransactionType;
import model.Urgency;
import model.MarketQuote;
import structure.ServiceRequestQueue;

public class BankService {
    private ServiceRequestQueue serviceRequestQueue = new ServiceRequestQueue();
    private SearchService searchService = new SearchService();

    public void deposit(String accountNumber, double amount) {
        Account account = searchService.findAccount(accountNumber);
        if (account == null) {
            System.out.println("Account not found.");
            return;
        }
        if (!isAccountOwnedByCurrentCustomer(account)) {
            System.out.println("Nice Try. (You don't own this account)");
            return;
        }
        account.deposit(amount);
    }

    public void withdraw(String accountNumber, double amount) {
        Account account = searchService.findAccount(accountNumber);
        if (account == null) {
            System.out.println("Account not found.");
            return;
        }
        if (!isAccountOwnedByCurrentCustomer(account))
        {
            System.out.println("Nice Try. (You don't own this account)");
            return;
        }
        account.withdraw(amount);
    }

    public void transferMoney(String from, String to, double amount) {
        Account sender = searchService.findAccount(from);
        Account receiver = searchService.findAccount(to);
        if (sender == null || receiver == null) {
            System.out.println("Account not found.");
            return;
        }
        if (!isAccountOwnedByCurrentCustomer(sender))
        {
            System.out.println("Nice Try. (You don't own this account)");
            return;
        }

        if (sender == receiver) {
            System.out.println("Cannot transfer to the same account.");
            return;
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            System.out.println("Nice Try.");
            return;
        }

        if (!sender.send(amount)) {
            System.out.println("Transfer Failed.");
            return;
        }

        if (!receiver.recieve(amount)) {
            sender.deposit(amount);
            System.out.println("Transfer failed. Amount refunded.");
            return;
        }
        System.out.println("Transfer successful.");
    }

    public void payBills(String accountNumber, String billType, double price){
        Account account = searchService.findAccount(accountNumber);
        if(account == null){
            System.out.println("Account not found.");
            return;
        }
        if (!isAccountOwnedByCurrentCustomer(account))
        {
            System.out.println("Nice Try. (You don't own this account)");
            return;
        }

        if (!Double.isFinite(price) || price <= 0) {
            System.out.println("Nice Try.");
            return;
        }

        if(account.payBill(price)){
            System.out.println("Payment successfull");
        }else{
            System.out.println("Payment failed");
        }
    }

    public boolean buyAsset(Customer customer, String accountNumber, MarketQuote quote, double amount) {
        if (customer == null || quote == null || amount <= 0) {
            System.out.println("Nice Try.");
            return false;
        }
        Account account = CreateAccount.getAccounts().get(accountNumber);
        if (account == null || account.getCustomer().getId() != customer.getId() || !isAccountOwnedByCurrentCustomer(account)) {
            System.out.println("Nice Try.");
            return false;
        }

        double totalCostTry = quote.getSellPrice()
                .multiply(java.math.BigDecimal.valueOf(amount))
                .doubleValue();

        if (account.getBalance() < totalCostTry) {
            System.out.println("Nice Try.");
            return false;
        }

        account.setBalance(account.getBalance() - totalCostTry);
        account.getHistory().addTransaction(
                new Transaction(TransactionType.WITHDRAW, totalCostTry, account.getBalance())
        );
        customer.addHolding(quote.getAssetCode(), amount);
        return true;
    }

    public boolean sellAsset(Customer customer, String accountNumber, MarketQuote quote, double amount) {
        if (customer == null || quote == null || amount <= 0) {
            System.out.println("Nice Try.");
            return false;
        }
        Account account = CreateAccount.getAccounts().get(accountNumber);
        if (account == null || account.getCustomer().getId() != customer.getId() || !isAccountOwnedByCurrentCustomer(account)) {
            System.out.println("Nice Try.");
            return false;
        }

        if (!customer.removeHolding(quote.getAssetCode(), amount)) {
            System.out.println("Nice Try.");
            return false;
        }

        double totalReceiveTry = quote.getBuyPrice()
                .multiply(java.math.BigDecimal.valueOf(amount))
                .doubleValue();

        account.setBalance(account.getBalance() + totalReceiveTry);
        account.getHistory().addTransaction(
                new Transaction(TransactionType.DEPOSIT, totalReceiveTry, account.getBalance())
        );
        return true;
    }

    public void addServiceRequest(Customer customer, String description, Urgency urgency) {
        ServiceRequest serviceRequest = new ServiceRequest(customer, description, urgency);
        serviceRequestQueue.push(serviceRequest);
    }

    public void proccessNextServiceRequest() {
        ServiceRequest topRequest = serviceRequestQueue.pop();
        if (topRequest != null) {
            topRequest.printRequestInfo();
        } else {
            System.out.println("No pending service requests.");
        }
    }
    private boolean isAccountOwnedByCurrentCustomer(Account account)
    {
        return AuthService.getCurrentCustomer() == account.getCustomer();
    }
    public java.util.List<ServiceRequest> getPendingRequests() {
        return serviceRequestQueue.getAllRequests();
    }
}
