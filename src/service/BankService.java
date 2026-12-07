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

    public void createCustomer(String name, int id)
    {
        Customer newCustomer = new Customer(name, id);
        customers.put(id, newCustomer);
    }
    public void openCheckingAccount(Customer customer, double initialDeposit, double overdraftLimit)
    {
        Account checkingAccount = new CheckingAccount(customer, accountNumber, overdraftLimit);
    }
    public void openSavingsAccount(Customer customer, double initialDeposit, double interestRate)
    {
        Account savingsAccount = new SavingsAccount(customer, accountNumber, interestRate);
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
        findAccount(accountNumber).deposit(amount);
    }
    public void withdraw(String accountNumber, double amount)
    {
        findAccount(accountNumber).withdraw(amount);
    }
    public void transferMoney(String from, String to, double amount)
    {
        findAccount(from).withdraw(amount);
        findAccount(to).deposit(amount);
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
