package service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

import model.Account;
import model.CheckingAccount;
import model.Customer;
import model.SavingsAccount;
import model.ServiceRequest;
import model.Transaction;
import model.TransactionType;
import model.Urgency;
import structure.Node;

public class DataManager {

    private static final String DATA_DIR = "bank_data";
    private static final String CUSTOMERS_FILE = DATA_DIR + "/customers.txt";
    private static final String ACCOUNTS_FILE = DATA_DIR + "/accounts.txt";
    private static final String TRANSACTIONS_FILE = DATA_DIR + "/transactions.txt";
    private static final String REQUESTS_FILE = DATA_DIR + "/requests.txt";

    public static void saveAll(BankService bankService) {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        saveCustomers();
        saveAccountsAndTransactions();
        saveServiceRequests(bankService);
    }

    public static void loadAll(BankService bankService) {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            return;
        }

        loadCustomers();
        loadAccounts();
        loadTransactions();
        loadServiceRequests(bankService);
    }

    private static void saveCustomers() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CUSTOMERS_FILE))) {
            for (Customer c : CreateCustomer.getCustomers().values()) {
                writer.write(c.getId() + "|" + escape(c.getName()) + "|" + escape(c.getPassword()));
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving customers: " + e.getMessage());
        }
    }

    private static void saveAccountsAndTransactions() {
        try (BufferedWriter accWriter = new BufferedWriter(new FileWriter(ACCOUNTS_FILE));
             BufferedWriter txWriter = new BufferedWriter(new FileWriter(TRANSACTIONS_FILE))) {

            for (Account acc : CreateAccount.getAccounts().values()) {
                String type = (acc instanceof CheckingAccount) ? "CHECKING" : "SAVINGS";
                double extra = (acc instanceof CheckingAccount)
                        ? ((CheckingAccount) acc).getOverdraftLimit()
                        : ((SavingsAccount) acc).getInterestRate();

                accWriter.write(acc.getAccountNumber() + "|" + type + "|" + acc.getCustomer().getId() + "|" + acc.getBalance() + "|" + extra);
                accWriter.newLine();

                Node current = acc.getHistory().getHead();
                while (current != null) {
                    Transaction tx = current.getTransaction();
                    txWriter.write(acc.getAccountNumber() + "|" + tx.getType() + "|" + tx.getAmount() + "|" + tx.getBalanceAfter() + "|" + tx.getTime());
                    txWriter.newLine();
                    current = current.getNext();
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving accounts and transactions: " + e.getMessage());
        }
    }

    private static void saveServiceRequests(BankService bankService) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(REQUESTS_FILE))) {
            for (ServiceRequest req : bankService.getPendingRequests()) {
                writer.write(req.getCustomer().getId() + "|" + req.getUrgency() + "|" + escape(req.getDescription()));
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving service requests: " + e.getMessage());
        }
    }

    private static void loadCustomers() {
        File file = new File(CUSTOMERS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", 3);
                if (parts.length < 3) continue;
                int id = Integer.parseInt(parts[0]);
                String name = unescape(parts[1]);
                String password = unescape(parts[2]);
                CreateCustomer.getCustomers().put(id, new Customer(name, id, password));
            }
        } catch (Exception e) {
            System.out.println("Error loading customers: " + e.getMessage());
        }
    }

    private static void loadAccounts() {
        File file = new File(ACCOUNTS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", 5);
                if (parts.length < 5) continue;
                String accNo = parts[0];
                String type = parts[1];
                int customerId = Integer.parseInt(parts[2]);
                double balance = Double.parseDouble(parts[3]);
                double extra = Double.parseDouble(parts[4]);

                Customer owner = CreateCustomer.getCustomers().get(customerId);
                if (owner == null) continue;

                Account acc;
                if ("CHECKING".equals(type)) {
                    acc = new CheckingAccount(owner, accNo, extra);
                } else {
                    acc = new SavingsAccount(owner, accNo, extra);
                }
                acc.setBalance(balance);

                int numericSuffix = extractCounter(accNo);
                CreateAccount.putLoadedAccount(acc, numericSuffix + 1);
            }
        } catch (Exception e) {
            System.out.println("Error loading accounts: " + e.getMessage());
        }
    }

    private static void loadTransactions() {
        File file = new File(TRANSACTIONS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", 5);
                if (parts.length < 5) continue;
                String accNo = parts[0];
                TransactionType type = TransactionType.valueOf(parts[1]);
                double amount = Double.parseDouble(parts[2]);
                double balanceAfter = Double.parseDouble(parts[3]);
                LocalDateTime time = LocalDateTime.parse(parts[4]);

                Account acc = CreateAccount.getAccounts().get(accNo);
                if (acc != null) {
                    acc.getHistory().addTransaction(new Transaction(type, amount, balanceAfter, time));
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading transactions: " + e.getMessage());
        }
    }

    private static void loadServiceRequests(BankService bankService) {
        File file = new File(REQUESTS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", 3);
                if (parts.length < 3) continue;
                int customerId = Integer.parseInt(parts[0]);
                Urgency urgency = Urgency.valueOf(parts[1]);
                String desc = unescape(parts[2]);

                Customer customer = CreateCustomer.getCustomers().get(customerId);
                if (customer != null) {
                    bankService.addServiceRequest(customer, desc, urgency);
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading service requests: " + e.getMessage());
        }
    }

    private static int extractCounter(String accNo) {
        try {
            return Integer.parseInt(accNo.substring(4));
        } catch (Exception e) {
            return 0;
        }
    }

    private static String escape(String text) {
        return text == null ? "" : text.replace("|", "/").replace("\n", " ");
    }

    private static String unescape(String text) {
        return text == null ? "" : text;
    }
}