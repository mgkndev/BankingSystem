
package service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

import model.Account;
import model.BankCard;
import model.CardRequest;
import model.CardStatus;
import model.CardType;
import model.CheckingAccount;
import model.Customer;
import model.SavingsAccount;
import model.ServiceRequest;
import model.Transaction;
import model.TransactionType;
import model.Urgency;
import model.CreditCard;
import structure.Node;

public class DataManager {

    private static final String DATA_DIR = "bank_data";
    private static final String CUSTOMERS_FILE = DATA_DIR + "/customers.txt";
    private static final String ACCOUNTS_FILE = DATA_DIR + "/accounts.txt";
    private static final String TRANSACTIONS_FILE = DATA_DIR + "/transactions.txt";
    private static final String REQUESTS_FILE = DATA_DIR + "/requests.txt";

    private static final String CARDS_FILE = DATA_DIR + "/bank_cards.txt";
    private static final String CARD_REQUESTS_FILE = DATA_DIR + "/card_requests.txt";
    private static final String HOLDINGS_FILE = DATA_DIR + "/holdings.txt";

    public static void saveAll(BankService bankService, CardService cardService) {
        File dir = new File(DATA_DIR);

        if (!dir.exists()) {
            dir.mkdirs();
        }

        saveCustomers();
        saveAccountsAndTransactions();
        saveServiceRequests(bankService);
        saveCards(cardService);
        saveCardRequests(cardService);
        saveHoldings();
    }

    public static void loadAll(BankService bankService, CardService cardService) {
        File dir = new File(DATA_DIR);

        if (!dir.exists()) {
            return;
        }

        loadCustomers();
        loadAccounts();
        loadTransactions();
        loadServiceRequests(bankService);
        loadCards(cardService);
        loadCardRequests(cardService);
        loadHoldings();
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

                accWriter.write(
                        acc.getAccountNumber() + "|" + type + "|" +
                        acc.getCustomer().getId() + "|" + acc.getBalance() + "|" + extra
                );
                accWriter.newLine();

                Node current = acc.getHistory().getHead();

                while (current != null) {
                    Transaction tx = current.getTransaction();

                    txWriter.write(
                            acc.getAccountNumber() + "|" + tx.getType() + "|" +
                            tx.getAmount() + "|" + tx.getBalanceAfter() + "|" + tx.getTime()
                    );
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
                writer.write(
                        req.getCustomer().getId() + "|" +
                        req.getUrgency() + "|" +
                        escape(req.getDescription())
                );
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving service requests: " + e.getMessage());
        }
    }

    // Kartları dosyaya kaydeder.
    private static void saveCards(CardService cardService) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CARDS_FILE))) {

            for (BankCard card : cardService.getAllCardsForPersistence()) {
                if (card instanceof CreditCard) {
                    CreditCard cc = (CreditCard) card;
                    writer.write(
                            cc.getCardId() + "|CREDIT|" +
                            cc.getCustomerId() + "|" +
                            cc.getAccountNumber() + "|" +
                            cc.getIssueDate() + "|" +
                            cc.isActive() + "|" +
                            cc.getCreditLimit() + "|" +
                            cc.getCurrentDebt()
                    );
                } else {
                    writer.write(
                            card.getCardId() + "|DEBIT|" +
                            card.getCustomerId() + "|" +
                            card.getAccountNumber() + "|" +
                            card.getIssueDate() + "|" +
                            card.isActive()
                    );
                }

                writer.newLine();
            }

        } catch (IOException e) {
            System.out.println("Error saving cards: " + e.getMessage());
        }
    }

    // Bütün kart başvurularını, durumlarıyla birlikte kaydeder.
    private static void saveCardRequests(CardService cardService) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CARD_REQUESTS_FILE))) {

            for (CardRequest request : cardService.getAllRequestsForPersistence()) {
                writer.write(
                        request.getRequestDate() + "|" + 
                        request.getCustomerId() + "|" +
                        request.getAccountNumber() + "|" +
                        request.getStatus() + "|" +
                        request.getRequestDate() + "|" +
                        request.getCardType()
                );

                writer.newLine();
            }

        } catch (IOException e) {
            System.out.println("Error saving card requests: " + e.getMessage());
        }
    }

    private static void saveHoldings() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HOLDINGS_FILE))) {
            for (Customer c : CreateCustomer.getCustomers().values()) {
                for (java.util.Map.Entry<String, Double> entry : c.getHoldings().entrySet()) {
                    writer.write(c.getId() + "|" + entry.getKey() + "|" + entry.getValue());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving holdings: " + e.getMessage());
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

                CreateCustomer.getCustomers().put(
                        id,
                        new Customer(name, id, password)
                );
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
                    acc.getHistory().addTransaction(
                            new Transaction(type, amount, balanceAfter, time)
                    );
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

    // Kayıtlı kartları yükler.
    private static void loadCards(CardService cardService) {
        File file = new File(CARDS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length < 5) continue;

                BankCard card;

                if (parts.length == 5) {
                    String cardId = parts[0];
                    int customerId = Integer.parseInt(parts[1]);
                    String accountNumber = parts[2];
                    LocalDateTime issueDate = LocalDateTime.parse(parts[3]);
                    boolean active = Boolean.parseBoolean(parts[4]);

                    Account account = CreateAccount.getAccounts().get(accountNumber);
                    if (account == null || account.getCustomer().getId() != customerId) {
                        continue;
                    }

                    card = new BankCard(cardId, customerId, accountNumber, issueDate, active);
                } else {
                    String cardId = parts[0];
                    String cardType = parts[1];
                    int customerId = Integer.parseInt(parts[2]);
                    String accountNumber = parts[3];
                    LocalDateTime issueDate = LocalDateTime.parse(parts[4]);
                    boolean active = Boolean.parseBoolean(parts[5]);

                    Account account = CreateAccount.getAccounts().get(accountNumber);
                    if (account == null || account.getCustomer().getId() != customerId) {
                        continue;
                    }

                    if ("CREDIT".equals(cardType) && parts.length >= 8) {
                        double creditLimit = Double.parseDouble(parts[6]);
                        double currentDebt = Double.parseDouble(parts[7]);
                        card = new CreditCard(
                                cardId,
                                customerId,
                                accountNumber,
                                issueDate,
                                active,
                                creditLimit,
                                currentDebt
                        );
                    } else {
                        card = new BankCard(cardId, customerId, accountNumber, issueDate, active);
                    }
                }

                cardService.loadCard(card);
            }

        } catch (Exception e) {
            System.out.println("Error loading cards: " + e.getMessage());
        }
    }

    // Kart başvurularını yükler.
    private static void loadCardRequests(CardService cardService) {
        File file = new File(CARD_REQUESTS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length < 5) continue;

                String requestId = parts[0];
                int customerId = Integer.parseInt(parts[1]);
                String accountNumber = parts[2];
                CardStatus status = CardStatus.valueOf(parts[3]);
                LocalDateTime requestDate = LocalDateTime.parse(parts[4]);

                CardType cardType = (parts.length >= 6)
                        ? CardType.valueOf(parts[5])
                        : CardType.DEBIT;

                Account account = CreateAccount.getAccounts().get(accountNumber);

                if (account == null ||
                        account.getCustomer().getId() != customerId) {
                    continue;
                }

                CardRequest request = new CardRequest(
                        customerId,
                        accountNumber,
                        status,
                        requestId,
                        requestDate,
                        cardType
                );

                cardService.loadRequest(request);
            }

        } catch (Exception e) {
            System.out.println("Error loading card requests: " + e.getMessage());
        }
    }

    private static void loadHoldings() {
        File file = new File(HOLDINGS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length < 3) continue;

                int customerId = Integer.parseInt(parts[0]);
                String assetCode = parts[1];
                double amount = Double.parseDouble(parts[2]);

                Customer customer = CreateCustomer.getCustomers().get(customerId);
                if (customer != null && amount > 0) {
                    customer.addHolding(assetCode, amount);
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading holdings: " + e.getMessage());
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
