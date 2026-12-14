import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

import model.Account;
import model.CheckingAccount;
import model.Customer;
import model.Urgency;
import service.AdminService;
import service.AuthService;
import service.BankService;
import service.CreateAccount;
import service.CreateCustomer;
import service.SearchService;

public class Main {
    private final Scanner scanner;
    private final AuthService authService = new AuthService();
    private final CreateCustomer customerCreator = new CreateCustomer();
    private final CreateAccount accountCreator = new CreateAccount();
    private final SearchService searchService = new SearchService();
    private final BankService bankService = new BankService();
    private final AdminService adminService = new AdminService();

    private Main(Scanner scanner) {
        this.scanner = scanner;
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            new Main(scanner).run();
        }
    }

    private void run() {
        boolean running = true;
        while (running) {
            clearScreen();
            System.out.println("\n=== Banking System ===");
            System.out.println("1. Register customer");
            System.out.println("2. Customer login");
            System.out.println("3. Admin login");
            System.out.println("0. Exit");

            switch (readInt("Choose an option: ")) {
                case 1:
                    registerCustomer();
                    pauseForEnter();
                    break;
                case 2:
                    customerLogin();
                    break;
                case 3:
                    adminLogin();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option.");
                    pauseForEnter();
            }
        }
        System.out.println("Goodbye.");
    }

    private void registerCustomer() {
        String name = readNonEmpty("Name: ");
        int id = readInt("Customer ID: ");
        if (id <= 0) {
            System.out.println("Customer ID must be positive.");
            return;
        }
        if (CreateCustomer.getCustomers().containsKey(id)) {
            System.out.println("A customer with that ID already exists.");
            return;
        }

        String password = readNonEmpty("Password: ");
        customerCreator.create(name, id, password);
    }

    private void customerLogin() {
        authService.logout();
        int id = readInt("Customer ID: ");
        String password = readNonEmpty("Password: ");

        if (!authService.login(id, password)) {
            System.out.println("Customer login failed.");
            pauseForEnter();
            return;
        }

        Customer customer = AuthService.getCurrentCustomer();
        System.out.println("Welcome, " + customer.getName() + ".");
        customerMenu(customer);
        authService.logout();
        System.out.println("Logged out.");
        pauseForEnter();
    }

    private void adminLogin() {
        authService.logout();
        String username = readNonEmpty("Admin username: ");
        String password = readNonEmpty("Admin password: ");

        if (!authService.login(username, password)) {
            System.out.println("Admin login failed.");
            pauseForEnter();
            return;
        }

        System.out.println("Admin login successful.");
        adminMenu();
        authService.logout();
        System.out.println("Logged out.");
        pauseForEnter();
    }

    private void customerMenu(Customer customer) {
        boolean loggedIn = true;
        while (loggedIn) {
            clearScreen();
            System.out.println("\n=== Customer Menu ===");
            System.out.println("1. List my accounts");
            System.out.println("2. Open an account");
            System.out.println("3. Deposit");
            System.out.println("4. Withdraw");
            System.out.println("5. Transfer");
            System.out.println("6. Pay a bill");
            System.out.println("7. Show transaction history");
            System.out.println("8. Create a service request");
            System.out.println("0. Log out");

            switch (readInt("Choose an option: ")) {
                case 1:
                    listCustomerAccounts(customer);
                    break;
                case 2:
                    openAccount(customer);
                    break;
                case 3:
                    deposit(customer);
                    break;
                case 4:
                    withdraw(customer);
                    break;
                case 5:
                    transfer(customer);
                    break;
                case 6:
                    payBill(customer);
                    break;
                case 7:
                    showCustomerHistory(customer);
                    break;
                case 8:
                    createServiceRequest(customer);
                    break;
                case 0:
                    loggedIn = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
            if (loggedIn) {
                pauseForEnter();
            }
        }
    }

    private void listCustomerAccounts(Customer customer) {
        List<Account> accounts = getCustomerAccounts(customer);
        if (accounts.isEmpty()) {
            System.out.println("You do not have any accounts.");
            return;
        }
        for (Account account : accounts) {
            account.printAccountInfo();
        }
    }

    private void openAccount(Customer customer) {
        System.out.println("1. Checking account");
        System.out.println("2. Savings account");
        int type = readInt("Choose an account type: ");

        if (type == 1) {
            double limit = readFiniteDouble("Overdraft limit: ");
            if (limit < 0) {
                System.out.println("Overdraft limit cannot be negative.");
                return;
            }
            accountCreator.openCheckingAccount(customer, limit);
        } else if (type == 2) {
            double rate = readFiniteDouble("Interest rate (0-100): ");
            if (rate < 0 || rate > 100) {
                System.out.println("Interest rate must be between 0 and 100.");
                return;
            }
            accountCreator.openSavingsAccount(customer, rate);
        } else {
            System.out.println("Invalid account type.");
        }
    }

    private void deposit(Customer customer) {
        Account account = selectCustomerAccount(customer, "Choose an account to deposit into:");
        if (account == null) {
            return;
        }
        double amount = readFiniteDouble("Amount: ");
        bankService.deposit(account.getAccountNumber(), amount);
        account.printAccountInfo();
    }

    private void withdraw(Customer customer) {
        Account account = selectCustomerAccount(customer, "Choose an account to withdraw from:");
        if (account == null) {
            return;
        }
        double amount = readFiniteDouble("Amount: ");
        bankService.withdraw(account.getAccountNumber(), amount);
        account.printAccountInfo();
    }

    private void transfer(Customer customer) {
        Account sender = selectCustomerAccount(customer, "Choose the account to transfer from:");
        if (sender == null) {
            return;
        }

        List<Account> recipients = getAllAccounts();
        recipients.remove(sender);
        Account receiver = chooseAccount(
                recipients,
                "Choose the account to transfer to:",
                "There are no other accounts to transfer to.",
                false);
        if (receiver == null) {
            return;
        }

        double amount = readFiniteDouble("Amount: ");
        bankService.transferMoney(sender.getAccountNumber(), receiver.getAccountNumber(), amount);
        sender.printAccountInfo();
    }

    private void payBill(Customer customer) {
        Account account = selectCustomerAccount(customer, "Choose an account to pay from:");
        if (account == null) {
            return;
        }
        String billType = selectBillType();
        double amount = (int) (Math.random() * 1000);
        bankService.payBills(account.getAccountNumber(), billType, amount);
        account.printAccountInfo();
    }

    private String selectBillType() {
        while (true) {
        clearScreen();
            System.out.println("\nSelect Bill type");
            System.out.println("1. Electricity");
            System.out.println("2. Water");
            System.out.println("3. Gas");
            System.out.println("4. Internet");
            switch (readInt("Choose an option: ")) {
                case 1:
                    return "Electricity";
                case 2:
                    return "Water";
                case 3:
                    return "Gas";
                case 4:
                    return "Internet";
                default:
                    System.out.println("Invalid option.");
                if (true) {
                pauseForEnter();
            }
        }
    }
}

    private void showCustomerHistory(Customer customer) {
        Account account = selectCustomerAccount(customer, "Choose an account to view:");
        if (account != null) {
            account.printHistory();
        }
    }

    private void createServiceRequest(Customer customer) {
        String description = readNonEmpty("Request description: ");
        System.out.println("1. Low");
        System.out.println("2. Medium");
        System.out.println("3. High");

        Urgency urgency;
        switch (readInt("Urgency: ")) {
            case 1:
                urgency = Urgency.LOW;
                break;
            case 2:
                urgency = Urgency.MEDIUM;
                break;
            case 3:
                urgency = Urgency.HIGH;
                break;
            default:
                System.out.println("Invalid urgency.");
                return;
        }
        bankService.addServiceRequest(customer, description, urgency);
        System.out.println("Service request submitted.");
    }

    private void adminMenu() {
        boolean loggedIn = true;
        while (loggedIn) {
            clearScreen();
            System.out.println("\n=== Admin Menu ===");
            System.out.println("1. List all customers");
            System.out.println("2. List all accounts");
            System.out.println("3. Find customer");
            System.out.println("4. View account and history");
            System.out.println("5. Add money to an account");
            System.out.println("6. Withdraw money from an account");
            System.out.println("7. Set checking overdraft limit");
            System.out.println("8. Delete account");
            System.out.println("9. Delete customer");
            System.out.println("10. Process next service request");
            System.out.println("0. Log out");

            switch (readInt("Choose an option: ")) {
                case 1:
                    adminService.adminListCustomers();
                    break;
                case 2:
                    adminService.adminListAccounts();
                    break;
                case 3:
                    findCustomerAsAdmin();
                    break;
                case 4:
                    viewAccountAsAdmin();
                    break;
                case 5:
                    addMoneyAsAdmin();
                    break;
                case 6:
                    removeMoneyAsAdmin();
                    break;
                case 7:
                    setOverdraftLimitAsAdmin();
                    break;
                case 8:
                    deleteAccountAsAdmin();
                    break;
                case 9:
                    deleteCustomerAsAdmin();
                    break;
                case 10:
                    adminService.adminProcessNextServiceRequest(bankService);
                    break;
                case 0:
                    loggedIn = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
            if (loggedIn) {
                pauseForEnter();
            }
        }
    }

    private void findCustomerAsAdmin() {
        Customer customer = selectCustomer();
        if (customer == null) {
            return;
        }
        customer.printCustomer();
    }

    private void viewAccountAsAdmin() {
        Account account = selectAdminAccount("Choose an account to view:");
        if (account == null) {
            return;
        }
        account.printAccountInfo();
        account.printHistory();
    }

    private void addMoneyAsAdmin() {
        Account account = selectAdminAccount("Choose an account to add money to:");
        if (account == null) {
            return;
        }
        double amount = readFiniteDouble("Amount: ");
        if (adminService.adminAddMoney(account.getAccountNumber(), amount)) {
            System.out.println("Money added.");
            account.printAccountInfo();
        }
    }

    private void removeMoneyAsAdmin() {
        Account account = selectAdminAccount("Choose an account to withdraw from:");
        if (account == null) {
            return;
        }
        double amount = readFiniteDouble("Amount: ");
        if (adminService.adminRemoveMoney(account.getAccountNumber(), amount)) {
            account.printAccountInfo();
        }
    }

    private void setOverdraftLimitAsAdmin() {
        Account account = selectCheckingAccount();
        if (account == null) {
            return;
        }
        double limit = readFiniteDouble("New overdraft limit: ");
        if (adminService.adminSetOverdraftLimit(account.getAccountNumber(), limit)) {
            System.out.println("Overdraft limit updated.");
            account.printAccountInfo();
        }
    }

    private void deleteAccountAsAdmin() {
        Account account = selectAdminAccount("Choose an account to delete:");
        if (account == null) {
            return;
        }
        if (confirm("Delete this account? (y/n): ")
                && adminService.adminDeleteAccount(account.getAccountNumber())) {
            System.out.println("Account deleted.");
        }
    }

    private void deleteCustomerAsAdmin() {
        Customer customer = selectCustomer();
        if (customer == null) {
            return;
        }
        if (confirm("Delete this customer? (y/n): ")) {
            adminService.adminDeleteCustomer(customer.getId());
        }
    }

    private Account selectCustomerAccount(Customer customer, String prompt) {
        return chooseAccount(
                getCustomerAccounts(customer),
                prompt,
                "You do not have any accounts.");
    }

    private Account selectAdminAccount(String prompt) {
        return chooseAccount(getAllAccounts(), prompt, "There are no accounts.");
    }

    private Account selectCheckingAccount() {
        List<Account> checkingAccounts = new ArrayList<Account>();
        for (Account account : getAllAccounts()) {
            if (account instanceof CheckingAccount) {
                checkingAccounts.add(account);
            }
        }
        return chooseAccount(
                checkingAccounts,
                "Choose a checking account:",
                "There are no checking accounts.");
    }

    private Customer selectCustomer() {
        List<Customer> customers = new ArrayList<Customer>(CreateCustomer.getCustomers().values());
        customers.sort(Comparator.comparingInt(Customer::getId));
        if (customers.isEmpty()) {
            System.out.println("There are no customers.");
            return null;
        }

        System.out.println("Choose a customer:");
        for (int i = 0; i < customers.size(); i++) {
            Customer customer = customers.get(i);
            System.out.println((i + 1) + ". " + customer.getName() + " (ID: " + customer.getId() + ")");
        }
        System.out.println("0. Cancel");

        while (true) {
            int choice = readInt("Select a customer: ");
            if (choice == 0) {
                return null;
            }
            if (choice > 0 && choice <= customers.size()) {
                return customers.get(choice - 1);
            }
            System.out.println("Choose a number from the list.");
        }
    }

    private List<Account> getCustomerAccounts(Customer customer) {
        List<Account> accounts = new ArrayList<Account>();
        for (Account account : CreateAccount.getAccounts().values()) {
            if (account.getCustomer().getId() == customer.getId()) {
                accounts.add(account);
            }
        }
        accounts.sort(Comparator.comparing(Account::getAccountNumber));
        return accounts;
    }

    private List<Account> getAllAccounts() {
        List<Account> accounts = new ArrayList<Account>(CreateAccount.getAccounts().values());
        accounts.sort(Comparator.comparing(Account::getAccountNumber));
        return accounts;
    }

    private Account chooseAccount(List<Account> accounts, String prompt, String emptyMessage) {
        return chooseAccount(accounts, prompt, emptyMessage, true);
    }

    private Account chooseAccount(List<Account> accounts, String prompt, String emptyMessage,
            boolean showBalance) {
        if (accounts.isEmpty()) {
            System.out.println(emptyMessage);
            return null;
        }

        System.out.println(prompt);
        for (int i = 0; i < accounts.size(); i++) {
            Account account = accounts.get(i);
            System.out.print((i + 1) + ". ");
            if (showBalance) {
                account.printAccountInfo();
            } else {
                System.out.println(account.getAccountType() + " | No: "
                        + account.getAccountNumber() + " | Owner: "
                        + account.getCustomer().getName());
            }
        }
        System.out.println("0. Cancel");

        while (true) {
            int choice = readInt("Select an account: ");
            if (choice == 0) {
                return null;
            }
            if (choice > 0 && choice <= accounts.size()) {
                return accounts.get(choice - 1);
            }
            System.out.println("Choose a number from the list.");
        }
    }

    private boolean confirm(String prompt) {
        String answer = readNonEmpty(prompt);
        return answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes");
    }

    private void clearScreen() {
        ProcessBuilder processBuilder;
        if (System.getProperty("os.name").startsWith("Windows")) {
            processBuilder = new ProcessBuilder("cmd", "/c", "cls");
        } else {
            processBuilder = new ProcessBuilder("clear");
        }

        try {
            int exitCode = processBuilder.inheritIO().start().waitFor();
            if (exitCode != 0) {
                System.out.println("Could not clear the console (exit code " + exitCode + ").");
            }
        } catch (IOException exception) {
            System.out.println("Could not clear the console: " + exception.getMessage());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.out.println("Console clearing was interrupted.");
        }
    }

    private void pauseForEnter() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    private String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("A value is required.");
        }
    }

    private int readInt(String prompt) {
        while (true) {
            String value = readNonEmpty(prompt);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException exception) {
                System.out.println("Enter a valid whole number.");
            }
        }
    }

    private double readFiniteDouble(String prompt) {
        while (true) {
            String value = readNonEmpty(prompt);
            try {
                double number = Double.parseDouble(value);
                if (!Double.isNaN(number) && !Double.isInfinite(number)) {
                    return number;
                }
            } catch (NumberFormatException exception) {
                System.out.println("Enter a valid amount.");
                continue;
            }
            System.out.println("Enter a finite number.");
        }
    }
}
