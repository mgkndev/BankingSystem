package service;
import model.Customer;
import model.SavingsAccount;
import model.Urgency;
import model.Account;
import model.CheckingAccount;
import model.ServiceRequest;
import structure.ServiceRequestQueue;
import java.util.HashMap;

public class BankService {
    private HashMap<Integer, Customer> customers = new HashMap<>();
    private ServiceRequestQueue serviceRequestQueue = new ServiceRequestQueue();
    private HashMap<String, Account> accounts = new HashMap<>();
    int accountCount = 0;

    public void createCustomer(String name, int id)
    {
        Customer newCustomer = new Customer(name, id);
        customers.put(id, newCustomer);
    }
   public void openCheckingAccount(Customer customer, double initialDeposit, double overdraftLimit)
    {
        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }

        if (initialDeposit < 0 || overdraftLimit < 0) {
            System.out.println("Nice try .Invalid amount.");
            return;
        }

        String accountNumber = "TR" + accountCount;

        Account checkingAccount = new CheckingAccount(customer, accountNumber, overdraftLimit);

        if (initialDeposit > 0) {
            checkingAccount.deposit(initialDeposit);
        }

        accountCount++;
        accounts.put(accountNumber, checkingAccount);

        System.out.println("Checking account created: " + accountNumber);
    }
    public void openSavingsAccount(Customer customer, double initialDeposit, double interestRate)
    {
        if (customer == null) {
        System.out.println("Customer not found.");
        return;
    }
         if (initialDeposit < 0) {
        System.out.println("Nice try.Invalid initial deposit.");
        return;
    }
        String accountNumber = "TR" + accountCount;
        Account savingsAccount = new SavingsAccount(customer, accountNumber, interestRate);
         if (initialDeposit > 0) {
        savingsAccount.deposit(initialDeposit);
    }
        accountCount++;
        accounts.put(accountNumber, savingsAccount);
        System.out.println("Saving account created:"+accountNumber);
    }
    public Account findAccount(String accountNumber)
    {
        return accounts.get(accountNumber);
    }
    public Customer findCustomer(int customerId)
    {
        return customers.get(customerId);
    }
    public void deposit(String accountNumber, double amount)
    {
        Account account=findAccount(accountNumber);
        if(account==null){
            System.out.println("Account not found.");
          return;
        }
       
        account.deposit(amount);
    }
    public void withdraw(String accountNumber, double amount)
    {
        Account account=findAccount(accountNumber);
        if(account==null){
            System.out.println("Account not found.");
          return;
        }
        
        account.withdraw(amount);
    }
   public void transferMoney(String from, String to, double amount)
{
    Account sender = findAccount(from);
    Account receiver = findAccount(to);

    if (sender == null || receiver == null) {
        System.out.println("Account not found.");
        return;
    }

    if (sender == receiver) {
        System.out.println("Cannot transfer to the same account.");
        return;
    }

    if (amount <= 0) {
        System.out.println("Nice Try.");
        return;
    }

    if (!sender.withdraw(amount)) {
        System.out.println("Transfer Failed.");
        return;
    }

    if (!receiver.deposit(amount)) {
        sender.deposit(amount);
        System.out.println("Transfer failed. Amount refunded.");
        return;
    }

    System.out.println("Transfer successful.");
}
    public void addServiceRequest(Customer customer, String description, Urgency urgency)
    {
        ServiceRequest serviceRequest = new ServiceRequest(customer, description, urgency);
        serviceRequestQueue.push(serviceRequest);
    }
    public void proccessNextServiceRequest()
    {
        ServiceRequest topRequest = serviceRequestQueue.pop();
        topRequest.printRequestInfo();
    }
    public void printAccountHistory(String accountNumber)
    {
        accounts.get(accountNumber).printHistory();
    }
    public void listAllCustomers()
    {
        for (Customer customer : customers.values())
        {
            customer.printCustomer();
        }
    }
    public void listAllAccounts()
    {
        for (Account account : accounts.values())
        {
            account.printHistory();
        }
    }
}
