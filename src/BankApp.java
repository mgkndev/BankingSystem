import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.TreeSet;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.Account;
import model.BankCard;
import model.CardRequest;
import model.CardType;
import model.CheckingAccount;
import model.CreditCard;
import model.Customer;
import model.MarketQuote;
import model.SavingsAccount;
import model.ServiceRequest;
import model.Transaction;
import model.TransactionType;
import model.Urgency;
import service.AdminService;
import service.AuthService;
import service.BankService;
import service.CardService;
import service.CreateAccount;
import service.CreateCustomer;
import service.DataManager;
import service.MarketDataService;
import service.SearchService;
import service.ChatBotService;
import structure.Node;
import structure.TransactionHistory;

public class BankApp extends Application {

    private final AuthService authService = new AuthService();
    private final CreateCustomer customerCreator = new CreateCustomer();
    private final CreateAccount accountCreator = new CreateAccount();
    private final BankService bankService = new BankService();
    private final AdminService adminService = new AdminService();
    private final SearchService searchService = new SearchService();
    private final CardService cardService = new CardService();
    private final ChatBotService chatbotService = new ChatBotService();

    private Stage primaryStage;
    private TextArea consoleOutput;
    private Timeline marketRefreshTimer;
    private String displayCurrency = "TRY";
    private BigDecimal usdTryRate;
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        DataManager.loadAll(bankService, cardService);
        primaryStage.setTitle("CoreBank Pro | Banking & Data Structures Simulation");
        primaryStage.setOnCloseRequest(e -> { stopMarketRefreshTimer(); DataManager.saveAll(bankService, cardService); });
        showAuthScreen();
        primaryStage.show();
        loadUsdTryRateInBackground();
    }

    private void showAuthScreen() {
        stopMarketRefreshTimer();
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #1e293b);");

        VBox authCard = new VBox(20);
        authCard.setMaxWidth(470);
        authCard.setPadding(new Insets(42));
        authCard.setStyle("-fx-background-color: linear-gradient(to bottom right, #ffffff, #f5f8ff); -fx-background-radius: 24; -fx-border-color: #dbe6f5; -fx-border-radius: 24;");
        authCard.setEffect(new DropShadow(34, Color.rgb(0, 0, 0, 0.32)));

        Label brandTitle = new Label("COREBANK");
        brandTitle.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 30));
        brandTitle.setTextFill(Color.web("#0f172a"));

        Label brandSub = new Label("Digital Banking & Management Simulation");
        brandSub.setFont(Font.font("Segoe UI", 13));
        brandSub.setTextFill(Color.web("#64748b"));

        VBox headerBox = new VBox(4, brandTitle, brandSub);
        headerBox.setAlignment(Pos.CENTER);

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px;");

        VBox loginForm = new VBox(14);
        loginForm.setPadding(new Insets(20, 5, 5, 5));
        TextField txtCustId = createStyledTextField("Customer ID (e.g., 101)");
        PasswordField txtCustPass = createStyledPasswordField("Password");
        Button btnCustLogin = createPrimaryButton("Customer Login", "#2563eb");
        btnCustLogin.setMaxWidth(Double.MAX_VALUE);

        btnCustLogin.setOnAction(e -> {
            try {
                authService.logout();
                int id = Integer.parseInt(txtCustId.getText().trim());
                String pass = txtCustPass.getText();
                if (authService.login(id, pass)) {
                    showCustomerDashboard(AuthService.getCurrentCustomer());
                } else {
                    showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid Customer ID or password.");
                }
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.WARNING, "Invalid Format", "Please enter a valid numeric Customer ID.");
            }
        });
        loginForm.getChildren().addAll(createFieldLabel("Customer ID"), txtCustId, createFieldLabel("Password"), txtCustPass, btnCustLogin);

        VBox regForm = new VBox(12);
        regForm.setPadding(new Insets(20, 5, 5, 5));
        TextField txtRegName = createStyledTextField("Full Name");
        TextField txtRegId = createStyledTextField("New Customer ID (Positive Integer)");
        PasswordField txtRegPass = createStyledPasswordField("Set Password");
        Button btnRegister = createPrimaryButton("Create Account", "#16a34a");
        btnRegister.setMaxWidth(Double.MAX_VALUE);

        btnRegister.setOnAction(e -> {
            try {
                String name = txtRegName.getText().trim();
                int id = Integer.parseInt(txtRegId.getText().trim());
                String pass = txtRegPass.getText();

                if (name.isEmpty() || pass.isEmpty()) {
                    showAlert(Alert.AlertType.WARNING, "Missing Information", "Full Name and Password are required.");
                    return;
                }
                if (id <= 0) {
                    showAlert(Alert.AlertType.WARNING, "Invalid ID", "Customer ID must be a positive number.");
                    return;
                }
                if (CreateCustomer.getCustomers().containsKey(id)) {
                    showAlert(Alert.AlertType.ERROR, "Registration Error", "This Customer ID is already taken.");
                    return;
                }

                customerCreator.create(name, id, pass);
                showAlert(Alert.AlertType.INFORMATION, "Registration Successful", "Customer profile created! You can now log in.");
                txtRegName.clear();
                txtRegId.clear();
                txtRegPass.clear();
                tabs.getSelectionModel().select(0);
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.WARNING, "Invalid Format", "Customer ID must consist of digits only.");
            }
        });
        regForm.getChildren().addAll(createFieldLabel("Full Name"), txtRegName, createFieldLabel("Customer ID"), txtRegId, createFieldLabel("Password"), txtRegPass, btnRegister);

        VBox adminForm = new VBox(14);
        adminForm.setPadding(new Insets(20, 5, 5, 5));
        TextField txtAdminUser = createStyledTextField("Admin Username");
        PasswordField txtAdminPass = createStyledPasswordField("Admin Password");
        Button btnAdminLogin = createPrimaryButton("Admin Login", "#7c3aed");
        btnAdminLogin.setMaxWidth(Double.MAX_VALUE);

        btnAdminLogin.setOnAction(e -> {
            authService.logout();
            if (authService.login(txtAdminUser.getText().trim(), txtAdminPass.getText())) {
                showAdminDashboard();
            } else {
                showAlert(Alert.AlertType.ERROR, "Access Denied", "Invalid admin username or password.");
            }
        });
        adminForm.getChildren().addAll(createFieldLabel("Admin Username"), txtAdminUser, createFieldLabel("Admin Password"), txtAdminPass, btnAdminLogin);

        tabs.getTabs().addAll(
                new Tab("Login", loginForm),
                new Tab("Register", regForm),
                new Tab("Admin", adminForm)
        );

        authCard.getChildren().addAll(headerBox, new Separator(), tabs);
        StackPane centerWrapper = new StackPane(authCard);
        centerWrapper.setPadding(new Insets(30));
        root.setCenter(centerWrapper);

        primaryStage.setScene(new Scene(root, 1360, 860));
    }

    private void showCustomerDashboard(Customer customer) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f3f6fb;");

        StackPane contentArea = new StackPane();
        contentArea.setPadding(new Insets(30, 34, 30, 34));

        HBox accountCardsContainer = new HBox(15);
        ComboBox<String> cmbOpAccount = createStyledComboBox(280);
        ComboBox<String> cmbHistAccount = createStyledComboBox(280);
        ComboBox<String> cmbRecipientAccount = createStyledComboBox(280);
        cmbRecipientAccount.setPromptText("No other accounts available");

        Runnable refreshRecipientList = () -> {
            String previousRecipient = cmbRecipientAccount.getValue();
            cmbRecipientAccount.getItems().clear();
            String selectedSource = cmbOpAccount.getValue();
            String sourceAccNo = selectedSource != null ? selectedSource.split(" ")[0] : "";

            List<Account> allAccounts = new ArrayList<>(CreateAccount.getAccounts().values());
            allAccounts.sort(Comparator.comparing(Account::getAccountNumber));

            for (Account acc : allAccounts) {
                if (!acc.getAccountNumber().equals(sourceAccNo)) {
                    cmbRecipientAccount.getItems().add(
                            acc.getAccountNumber() + " | " + acc.getAccountType() + " (" + acc.getCustomer().getName() + ")"
                    );
                }
            }
            selectMatchingAccount(cmbRecipientAccount, previousRecipient);
        };

        Runnable refreshDashboardData = () -> {
            accountCardsContainer.getChildren().clear();
            String prevOp = cmbOpAccount.getValue();
            String prevHist = cmbHistAccount.getValue();

            cmbOpAccount.getItems().clear();
            cmbHistAccount.getItems().clear();

            List<Account> myAccounts = getCustomerAccounts(customer);

            if (myAccounts.isEmpty()) {
                Label emptyLbl = new Label("You do not have any open accounts yet. Open a new account below.");
                emptyLbl.setTextFill(Color.web("#64748b"));
                accountCardsContainer.getChildren().add(emptyLbl);
            } else {
                for (Account acc : myAccounts) {
                    accountCardsContainer.getChildren().add(createAccountSummaryCard(acc));
                    String itemLabel = acc.getAccountNumber() + " | " + acc.getAccountType() + " (" + formatMoney(acc.getBalance()) + ")";
                    cmbOpAccount.getItems().add(itemLabel);
                    cmbHistAccount.getItems().add(itemLabel);
                }

                selectMatchingAccount(cmbOpAccount, prevOp);
                selectMatchingAccount(cmbHistAccount, prevHist);
            }
            refreshRecipientList.run();
        };
        refreshDashboardData.run();

        VBox pageAccounts = new VBox(20);
        VBox openAccCard = createWhiteCard("Open New Bank Account");
        HBox openAccRow = new HBox(12);
        openAccRow.setAlignment(Pos.CENTER_LEFT);

        ComboBox<String> cmbAccType = createStyledComboBox(240);
        cmbAccType.getItems().addAll("Checking Account", "Savings Account");
        cmbAccType.setValue("Checking Account");

        Label lblPolicyInfo = new Label("Bank Policy: $500.00 default overdraft limit (Managed by Admin)");
        lblPolicyInfo.setFont(Font.font("Segoe UI", 12));
        lblPolicyInfo.setTextFill(Color.web("#64748b"));

        cmbAccType.setOnAction(e -> {
            if (cmbAccType.getValue().startsWith("Checking")) {
                lblPolicyInfo.setText("Bank Policy: $500.00 default overdraft limit (Managed by Admin)");
            } else {
                lblPolicyInfo.setText("Bank Policy: 5.0% default annual interest rate (Managed by Admin)");
            }
        });

        Button btnCreateAcc = createPrimaryButton("Open Account", "#16a34a");

        btnCreateAcc.setOnAction(e -> {
            if (getCustomerAccounts(customer).size() >= CreateAccount.MAX_ACCOUNTS_PER_CUSTOMER) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Account Limit Reached",
                        "You can open a maximum of " + CreateAccount.MAX_ACCOUNTS_PER_CUSTOMER + " accounts."
                );
                log("ERROR: Account limit reached (max " + CreateAccount.MAX_ACCOUNTS_PER_CUSTOMER + ").");
                return;
            }

            if (cmbAccType.getValue().startsWith("Checking")) {
                double defaultOverdraft = 500.0;
                String out = captureSystemOut(() -> accountCreator.openCheckingAccount(customer, defaultOverdraft));
                log(out.isEmpty() ? "New Checking Account created with default $500.00 overdraft limit." : out);
            } else {
                double defaultInterest = 5.0;
                String out = captureSystemOut(() -> accountCreator.openSavingsAccount(customer, defaultInterest));
                log(out.isEmpty() ? "New Savings Account created with default 5.0% interest rate." : out);
            }
            DataManager.saveAll(bankService, cardService);
            refreshDashboardData.run();
        });

        openAccRow.getChildren().addAll(cmbAccType, btnCreateAcc, lblPolicyInfo);
        openAccCard.getChildren().add(openAccRow);
        pageAccounts.getChildren().addAll(createFieldLabel("Active Accounts"), accountCardsContainer, openAccCard);

        VBox pageOperations = new VBox(20);
        VBox opCard = createWhiteCard("Financial Operations (ATM & Digital Banking)");

        GridPane opGrid = new GridPane();
        opGrid.setHgap(15);
        opGrid.setVgap(14);

        TextField txtAmount = createStyledTextField("Amount ($)");
        txtAmount.setPrefWidth(320);

        ComboBox<model.Bill> cmbPendingBills = new ComboBox<>();
        cmbPendingBills.setPrefWidth(320);
        cmbPendingBills.setPrefHeight(43);

        Runnable refreshBills = () -> {
            cmbPendingBills.getItems().clear();
            for (model.Bill b : customer.getBills()) {
                if (!b.isPaid()) {
                    cmbPendingBills.getItems().add(b);
                }
            }
            if (!cmbPendingBills.getItems().isEmpty()) {
                cmbPendingBills.getSelectionModel().selectFirst();
            } else {
                cmbPendingBills.setPromptText("No pending bills!");
            }
        };
        refreshBills.run();

        HBox actionButtons = new HBox(10);
        Button btnDeposit = createPrimaryButton("Deposit", "#16a34a");
        Button btnWithdraw = createPrimaryButton("Withdraw", "#dc2626");
        Button btnTransfer = createPrimaryButton("Transfer", "#2563eb");
        Button btnPayBill = createPrimaryButton("Pay Bill", "#d97706");

        btnDeposit.setOnAction(e -> runAccountOperation(cmbOpAccount, txtAmount, (accNo, amt) -> {
            String out = captureSystemOut(() -> bankService.deposit(accNo, amt));
            log(out.isEmpty() ? "Deposited +" + amt + " to " + accNo : out);
            refreshDashboardData.run();
        }));

        btnWithdraw.setOnAction(e -> runAccountOperation(cmbOpAccount, txtAmount, (accNo, amt) -> {
            String out = captureSystemOut(() -> bankService.withdraw(accNo, amt));
            log(out.isEmpty() ? "Withdrew -" + amt + " from " + accNo : out);
            refreshDashboardData.run();
        }));

        btnTransfer.setOnAction(e -> runAccountOperation(cmbOpAccount, txtAmount, (accNo, amt) -> {
            String selectedRecipient = cmbRecipientAccount.getValue();
            if (selectedRecipient == null || selectedRecipient.isEmpty()) {
                log("ERROR: No recipient account available.");
                return;
            }
            String targetAccNo = selectedRecipient.split(" ")[0];
            String out = captureSystemOut(() -> bankService.transferMoney(accNo, targetAccNo, amt));
            log(out.isEmpty() ? "Transferred " + amt + " from " + accNo + " to " + targetAccNo : out);
            refreshDashboardData.run();
        }));

        btnPayBill.setOnAction(e -> {
            String selectedAcc = cmbOpAccount.getValue();
            model.Bill selectedBill = cmbPendingBills.getValue();

            if (selectedAcc == null || selectedBill == null) {
                log("ERROR: Please select an account and a pending bill.");
                return;
            }

            String accNo = selectedAcc.split(" ")[0];
            double billAmount = selectedBill.getAmount();

            String out = captureSystemOut(() -> bankService.payBills(accNo, selectedBill.getBillType(), billAmount));
            if (out.toLowerCase().contains("insufficient") || out.toLowerCase().contains("error")) {
                log(out);
            } else {
                selectedBill.markPaid();
                log(String.format("PAID: %s bill (₺%.2f) from %s.", selectedBill.getBillType(), billAmount, accNo));
                DataManager.saveAll(bankService, cardService);
                refreshBills.run();
                refreshDashboardData.run();
            }
        });

        cmbOpAccount.setOnAction(e -> refreshRecipientList.run());

        actionButtons.getChildren().addAll(btnDeposit, btnWithdraw, btnTransfer, btnPayBill);

        opGrid.add(createFieldLabel("Source Account:"), 0, 0);
        opGrid.add(createAccountPicker(cmbOpAccount), 1, 0);
        opGrid.add(createFieldLabel("Amount ($):"), 0, 1);
        opGrid.add(txtAmount, 1, 1);
        opGrid.add(createFieldLabel("Recipient Account:"), 0, 2);
        opGrid.add(createAccountPicker(cmbRecipientAccount), 1, 2);
        opGrid.add(createFieldLabel("Bill Type:"), 0, 3);
        opGrid.add(cmbPendingBills, 1, 3);
        opGrid.add(actionButtons, 1, 4);

        opCard.getChildren().add(opGrid);
        pageOperations.getChildren().add(opCard);

        VBox pageHistory = new VBox(15);
        VBox histCard = createWhiteCard("Singly Linked List Transaction History Visualization");

        HBox linkedListChainBox = new HBox(10);
        linkedListChainBox.setAlignment(Pos.CENTER_LEFT);
        linkedListChainBox.setPadding(new Insets(12));
        linkedListChainBox.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 8; -fx-border-color: #e2e8f0; -fx-border-radius: 8;");

        ScrollPane chainScroll = new ScrollPane(linkedListChainBox);
        chainScroll.setFitToHeight(true);
        chainScroll.setPrefHeight(135);
        chainScroll.setStyle("-fx-background-color: transparent; -fx-background: #f8fafc;");

        TableView<Transaction> txTable = new TableView<>();
        txTable.setPrefHeight(200);
        txTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        txTable.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 12px;");

        TableColumn<Transaction, String> colType = new TableColumn<>("Transaction Type");
        colType.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getType().toString()));

        TableColumn<Transaction, String> colAmount = new TableColumn<>("Amount");
        colAmount.setCellValueFactory(data -> new SimpleStringProperty(formatMoney(data.getValue().getAmount())));

        TableColumn<Transaction, String> colBalance = new TableColumn<>("Balance After");
        colBalance.setCellValueFactory(data -> new SimpleStringProperty(formatMoney(data.getValue().getBalanceAfter())));

        TableColumn<Transaction, String> colTime = new TableColumn<>("Date & Time");
        colTime.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTime().format(timeFormatter)));

        txTable.getColumns().addAll(colType, colAmount, colBalance, colTime);

        Runnable renderLinkedListVisual = () -> {
            linkedListChainBox.getChildren().clear();
            txTable.getItems().clear();

            String sel = cmbHistAccount.getValue();
            if (sel == null) {
                linkedListChainBox.getChildren().add(new Label("No account available to display."));
                return;
            }
            String accNo = sel.split(" ")[0];
            Account acc = CreateAccount.getAccounts().get(accNo);
            if (acc == null) return;

            TransactionHistory history = acc.getHistory();
            Node current = history.getHead();

            if (current == null) {
                Label emptyNode = new Label("HEAD ──▶ NULL (No transaction nodes yet)");
                emptyNode.setFont(Font.font("Consolas", FontWeight.BOLD, 13));
                emptyNode.setTextFill(Color.web("#64748b"));
                linkedListChainBox.getChildren().add(emptyNode);
                return;
            }

            int index = 0;
            while (current != null) {
                Transaction tx = current.getTransaction();
                txTable.getItems().add(tx);

                VBox nodeBox = createLinkedListNodeCard(tx, index == 0);
                linkedListChainBox.getChildren().add(nodeBox);

                Label arrow = new Label("──▶");
                arrow.setFont(Font.font("Consolas", FontWeight.BOLD, 16));
                arrow.setTextFill(Color.web("#475569"));
                linkedListChainBox.getChildren().add(arrow);

                current = current.getNext();
                index++;
            }

            Label nullBadge = new Label("NULL");
            nullBadge.setPadding(new Insets(8, 12, 8, 12));
            nullBadge.setStyle("-fx-background-color: #334155; -fx-text-fill: white; -fx-font-family: 'Consolas'; -fx-font-weight: bold; -fx-background-radius: 6;");
            linkedListChainBox.getChildren().add(nullBadge);
        };

        Button btnRefreshHistory = createPrimaryButton("Visualize Linked List", "#0284c7");
        btnRefreshHistory.setOnAction(e -> renderLinkedListVisual.run());
        cmbHistAccount.setOnAction(e -> renderLinkedListVisual.run());

        HBox histHeader = new HBox(12, createFieldLabel("Select Account:"), createAccountPicker(cmbHistAccount), btnRefreshHistory);
        histHeader.setAlignment(Pos.CENTER_LEFT);

        histCard.getChildren().addAll(
                histHeader,
                createFieldLabel("Memory Structure (Singly Linked List Nodes):"),
                chainScroll,
                createFieldLabel("Transaction Statement Table:"),
                txTable
        );
        pageHistory.getChildren().add(histCard);

        VBox pageSupport = new VBox(15);
        VBox chatCard = createWhiteCard("CoreBank Assistant (Chatbot & Priority Escalation)");

        TextArea chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setWrapText(true);
        chatArea.setPrefHeight(360);
        chatArea.setStyle("-fx-control-inner-background: #f8fafc; -fx-font-family: 'Segoe UI'; -fx-font-size: 13px; -fx-border-color: #cbd5e1; -fx-border-radius: 8;");
        chatArea.setText("Bot: Hello " + customer.getName() + "! Ask me about your balance, credit card debt, interest rate, or type 'stolen card' / 'agent' to escalate to Admin support.\n\n");

        TextField txtChatInput = createStyledTextField("Type your message (e.g., 'What is my balance?' or 'stolen card')...");
        HBox.setHgrow(txtChatInput, Priority.ALWAYS);

        Button btnSendChat = createPrimaryButton("Send", "#7c3aed");

        Runnable sendMessage = () -> {
            String msg = txtChatInput.getText().trim();
            if (msg.isEmpty()) return;

            chatArea.appendText("You: " + msg + "\n");
            ChatBotService.BotResponse res = chatbotService.processMessage(customer, msg, bankService, cardService);
            chatArea.appendText("Bot: " + res.getReply() + "\n\n");

            if (res.isEscalated()) {
                DataManager.saveAll(bankService, cardService);
                log("CHATBOT ESCALATION [" + res.getUrgency() + "]: " + msg);
            }
            txtChatInput.clear();
        };

        btnSendChat.setOnAction(e -> sendMessage.run());
        txtChatInput.setOnAction(e -> sendMessage.run());

        HBox chatInputRow = new HBox(10, txtChatInput, btnSendChat);
        chatInputRow.setAlignment(Pos.CENTER_LEFT);

        chatCard.getChildren().addAll(chatArea, chatInputRow);
        pageSupport.getChildren().add(chatCard);


        contentArea.getChildren().add(pageAccounts);

        VBox sidebar = new VBox(8);
        sidebar.setPrefWidth(258);
        sidebar.setPadding(new Insets(26, 16, 22, 16));
        sidebar.setStyle("-fx-background-color: linear-gradient(to bottom, #101b31, #172b49); -fx-border-color: #263b5c; -fx-border-width: 0 1 0 0;");

        Label sideBrand = new Label("COREBANK");
        sideBrand.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 21));
        sideBrand.setTextFill(Color.WHITE);
        sideBrand.setPadding(new Insets(2, 10, 18, 10));

        Label userBadge = new Label("👤  " + customer.getName() + "\nCUSTOMER ID  " + customer.getId());
        userBadge.setTextFill(Color.web("#e2e8f0"));
        userBadge.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        userBadge.setPadding(new Insets(14, 10, 18, 10));
        userBadge.setMaxWidth(Double.MAX_VALUE);
        userBadge.setStyle("-fx-background-color: #203653; -fx-background-radius: 12;");

        Button navAccounts = createSidebarButton("💳  My Accounts");
        Button navOperations = createSidebarButton("💸  Transactions");
        Button navHistory = createSidebarButton("🔗  History (LinkedList)");
        Button navSupport = createSidebarButton("🎧  Service Request");
        Button navCards = createSidebarButton("💳  My Cards");
        Button navMarket = createSidebarButton("📈  Market Rates");
        VBox pageMarket = createMarketPage();

        VBox pageCards = new VBox(18);
        VBox cardRequestPanel = createWhiteCard("Request a Bank Card");

        ComboBox<String> cmbCardAccount = createStyledComboBox(300);
        cmbCardAccount.setPromptText("Select an account");

        ComboBox<CardType> cmbCardType = new ComboBox<>();
        cmbCardType.getItems().addAll(CardType.DEBIT, CardType.CREDIT);
        cmbCardType.setValue(CardType.DEBIT);
        cmbCardType.setPrefHeight(43);

        Button btnRequestCard = createPrimaryButton("Request Bank Card", "#2563eb");

        VBox issuedCardsContainer = new VBox(12);
        VBox requestsContainer = new VBox(10);

        Runnable[] refreshCardsPageRef = new Runnable[1];

        Runnable refreshCardsPage = () -> {
            String previousCardAccount = cmbCardAccount.getValue();
            cmbCardAccount.getItems().clear();

            List<Account> customerCardAccounts = getCustomerAccounts(customer);
            for (Account acc : customerCardAccounts) {
                cmbCardAccount.getItems().add(
                        acc.getAccountNumber() + " | " + acc.getAccountType()
                );
            }

            selectMatchingAccount(cmbCardAccount, previousCardAccount);

            if (customerCardAccounts.isEmpty()) {
                cmbCardAccount.setPromptText("No bank accounts available");
                btnRequestCard.setDisable(true);
            } else {
                cmbCardAccount.setPromptText("Select an account");
                btnRequestCard.setDisable(false);
            }

            issuedCardsContainer.getChildren().clear();
            requestsContainer.getChildren().clear();

            List<BankCard> myCards = cardService.getCustomerCards();

            if (myCards.isEmpty()) {
                issuedCardsContainer.getChildren().add(
                        new Label("You do not have any issued cards yet.")
                );
            } else {
                for (BankCard bankCard : myCards) {
                    boolean isCredit = bankCard instanceof CreditCard;

                    String cardId = bankCard.getCardId();
                    String cardReferenceValue = cardId.substring(0, Math.min(8, cardId.length())).toUpperCase();
                    String cardNumberTail = cardId.replace("-", "").toUpperCase();
                    cardNumberTail = cardNumberTail.substring(Math.max(0, cardNumberTail.length() - 4));
                    String displayedCardNumber = "••••  ••••  ••••  " + cardNumberTail;
                    String holderName = customer.getName().toUpperCase(Locale.ROOT);
                    String memberSince = bankCard.getIssueDate().format(
                            DateTimeFormatter.ofPattern("MM/yy")
                    );

                    VBox cardView = new VBox(9);
                    cardView.setMaxWidth(760);

                    Label cardTitle = new Label(isCredit ? "COREBANK CREDIT CARD" : "COREBANK DEBIT CARD");
                    cardTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
                    cardTitle.setTextFill(Color.web("#475569"));

                    HBox cardFaces = new HBox(16);
                    cardFaces.setAlignment(Pos.CENTER_LEFT);

                    VBox frontFace = new VBox(13);
                    frontFace.setPadding(new Insets(18));
                    frontFace.setPrefSize(350, 215);
                    frontFace.setMinSize(350, 215);
                    frontFace.setMaxSize(350, 215);
                    frontFace.setStyle(
                            isCredit
                            ? "-fx-background-color: linear-gradient(to bottom right, #1f1037, #4c1d95 58%, #6d28d9);" +
                              "-fx-background-radius: 18;-fx-border-color: #c4b5fd;-fx-border-width: 1;-fx-border-radius: 18;"
                            : "-fx-background-color: linear-gradient(to bottom right, #0b1224, #173b72 58%, #2563a6);" +
                              "-fx-background-radius: 18;-fx-border-color: #6ea8df;-fx-border-width: 1;-fx-border-radius: 18;"
                    );
                    frontFace.setEffect(new DropShadow(14, Color.rgb(15, 23, 42, 0.24)));

                    HBox frontTop = new HBox();
                    frontTop.setAlignment(Pos.CENTER_LEFT);
                    VBox brand = new VBox(1);
                    Label brandName = new Label("COREBANK");
                    brandName.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 19));
                    brandName.setStyle("-fx-text-fill: white;");
                    Label brandSub = new Label("PREMIUM BANKING");
                    brandSub.setFont(Font.font("Segoe UI", FontWeight.BOLD, 8));
                    brandSub.setStyle("-fx-text-fill: #bfdbfe;");
                    brand.getChildren().addAll(brandName, brandSub);

                    Region topSpacer = new Region();
                    HBox.setHgrow(topSpacer, Priority.ALWAYS);
                    Label cardType = new Label(isCredit ? "CREDIT" : "DEBIT");
                    cardType.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
                    cardType.setTextFill(Color.web("#dbeafe"));
                    cardType.setPadding(new Insets(5, 9, 5, 9));
                    cardType.setStyle(
                            "-fx-border-color: #93c5fd;" +
                            "-fx-border-radius: 12;" +
                            "-fx-background-radius: 12;" +
                            "-fx-background-color: #ffffff18;" +
                            "-fx-text-fill: #dbeafe;"
                    );
                    frontTop.getChildren().addAll(brand, topSpacer, cardType);

                    HBox chipRow = new HBox(10);
                    chipRow.setAlignment(Pos.CENTER_LEFT);
                    Label chip = new Label("▦");
                    chip.setFont(Font.font("Segoe UI", FontWeight.BOLD, 25));
                    chip.setTextFill(Color.web("#3f3f46"));
                    chip.setAlignment(Pos.CENTER);
                    chip.setPrefSize(42, 31);
                    chip.setStyle(
                            "-fx-background-color: linear-gradient(to bottom right, #fef3c7, #c4a96a);" +
                            "-fx-background-radius: 6;" +
                            "-fx-border-color: #f8e7b0;" +
                            "-fx-border-radius: 6;"
                    );
                    Label contactless = new Label(")))");
                    contactless.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
                    contactless.setTextFill(Color.web("#dbeafe"));
                    chipRow.getChildren().addAll(chip, contactless);

                    Label cardNumber = new Label(displayedCardNumber);
                    cardNumber.setFont(Font.font("Consolas", FontWeight.BOLD, 18));
                    cardNumber.setStyle("-fx-text-fill: white;");

                    HBox cardBottom = new HBox();
                    cardBottom.setAlignment(Pos.BOTTOM_CENTER);
                    VBox holderBox = new VBox(3);
                    Label holderCaption = new Label("CARDHOLDER");
                    holderCaption.setFont(Font.font("Segoe UI", FontWeight.BOLD, 8));
                    holderCaption.setStyle("-fx-text-fill: #bfdbfe;");
                    Label holder = new Label(holderName);
                    holder.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
                    holder.setStyle("-fx-text-fill: white;");
                    holder.setMaxWidth(215);
                    holderBox.getChildren().addAll(holderCaption, holder);

                    Region bottomSpacer = new Region();
                    HBox.setHgrow(bottomSpacer, Priority.ALWAYS);
                    VBox sinceBox = new VBox(3);
                    sinceBox.setAlignment(Pos.CENTER_RIGHT);
                    Label sinceCaption = new Label("MEMBER SINCE");
                    sinceCaption.setFont(Font.font("Segoe UI", FontWeight.BOLD, 8));
                    sinceCaption.setStyle("-fx-text-fill: #bfdbfe;");
                    Label sinceDate = new Label(memberSince);
                    sinceDate.setFont(Font.font("Consolas", FontWeight.BOLD, 11));
                    sinceDate.setStyle("-fx-text-fill: white;");
                    sinceBox.getChildren().addAll(sinceCaption, sinceDate);
                    cardBottom.getChildren().addAll(holderBox, bottomSpacer, sinceBox);

                    frontFace.getChildren().addAll(frontTop, chipRow, cardNumber, cardBottom);

                    VBox backFace = new VBox(12);
                    backFace.setPadding(new Insets(18, 0, 14, 0));
                    backFace.setPrefSize(350, 215);
                    backFace.setMinSize(350, 215);
                    backFace.setMaxSize(350, 215);
                    backFace.setStyle(
                            "-fx-background-color: linear-gradient(to bottom right, #1e293b, #334155);" +
                            "-fx-background-radius: 18;" +
                            "-fx-border-color: #64748b;" +
                            "-fx-border-width: 1;" +
                            "-fx-border-radius: 18;"
                    );
                    backFace.setEffect(new DropShadow(14, Color.rgb(15, 23, 42, 0.24)));

                    Region magneticStrip = new Region();
                    magneticStrip.setPrefHeight(42);
                    magneticStrip.setMinHeight(42);
                    magneticStrip.setMaxWidth(Double.MAX_VALUE);
                    magneticStrip.setStyle("-fx-background-color: #080d18;");

                    HBox signatureRow = new HBox(8);
                    signatureRow.setAlignment(Pos.CENTER_LEFT);
                    signatureRow.setPadding(new Insets(0, 16, 0, 16));
                    VBox signatureBox = new VBox(3);
                    HBox.setHgrow(signatureBox, Priority.ALWAYS);
                    Label signatureCaption = new Label("AUTHORIZED SIGNATURE");
                    signatureCaption.setFont(Font.font("Segoe UI", FontWeight.BOLD, 8));
                    signatureCaption.setStyle("-fx-text-fill: #cbd5e1;");
                    Label signaturePanel = new Label(holderName);
                    signaturePanel.setMaxWidth(Double.MAX_VALUE);
                    signaturePanel.setPadding(new Insets(7, 9, 7, 9));
                    signaturePanel.setStyle(
                            "-fx-background-color: #e2e8f0;" +
                            "-fx-text-fill: #334155;" +
                            "-fx-font-family: 'Segoe UI';" +
                            "-fx-font-size: 9px;" +
                            "-fx-background-radius: 3;"
                    );
                    signatureBox.getChildren().addAll(signatureCaption, signaturePanel);

                    VBox securityBox = new VBox(3);
                    securityBox.setAlignment(Pos.CENTER);
                    Label securityCaption = new Label("REF");
                    securityCaption.setFont(Font.font("Segoe UI", FontWeight.BOLD, 8));
                    securityCaption.setStyle("-fx-text-fill: #cbd5e1;");
                    Label securityValue = new Label(cardReferenceValue);
                    securityValue.setFont(Font.font("Consolas", FontWeight.BOLD, 10));
                    securityValue.setStyle("-fx-text-fill: white;");
                    securityBox.getChildren().addAll(securityCaption, securityValue);
                    signatureRow.getChildren().addAll(signatureBox, securityBox);

                    Label backInfo = new Label(
                            "For assistance, contact COREBANK customer services.\n" +
                            "This is a simulated card for the BankingSystem project."
                    );
                    backInfo.setWrapText(true);
                    backInfo.setPadding(new Insets(0, 16, 0, 16));
                    backInfo.setFont(Font.font("Segoe UI", 9));
                    backInfo.setStyle("-fx-text-fill: #cbd5e1;");

                    Label backBrand = new Label("COREBANK  •  " + (bankCard.isActive() ? "ACTIVE" : "INACTIVE"));
                    backBrand.setPadding(new Insets(0, 16, 0, 16));
                    backBrand.setFont(Font.font("Segoe UI", FontWeight.BOLD, 9));
                    backBrand.setStyle("-fx-text-fill: #93c5fd;");

                    backFace.getChildren().addAll(magneticStrip, signatureRow, backInfo, backBrand);
                    cardFaces.getChildren().addAll(frontFace, backFace);

                    Label linkedAccount = new Label(
                            "Linked account: " + bankCard.getAccountNumber() +
                            "    |    Card reference: " + cardReferenceValue
                    );
                    linkedAccount.setFont(Font.font("Segoe UI", 10));
                    linkedAccount.setTextFill(Color.web("#64748b"));

                    cardView.getChildren().addAll(cardTitle, cardFaces, linkedAccount);

                    if (isCredit) {
                        CreditCard cc = (CreditCard) bankCard;

                        Label creditInfo = new Label(
                                "Limit: " + formatMoney(cc.getCreditLimit()) +
                                "   |   Debt: " + formatMoney(cc.getCurrentDebt()) +
                                "   |   Available: " + formatMoney(cc.getAvailableLimit())
                        );
                        creditInfo.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
                        creditInfo.setTextFill(Color.web("#0f172a"));

                        TextField txtCardAmount = createStyledTextField("Amount (TRY)");
                        txtCardAmount.setPrefWidth(140);

                        Button btnSpend = createPrimaryButton("Spend", "#d97706");
                        Button btnPayDebt = createPrimaryButton("Pay Debt", "#16a34a");

                        btnSpend.setOnAction(ev -> {
                            try {
                                double amt = Double.parseDouble(txtCardAmount.getText().trim());
                                if (cardService.spendWithCreditCard(cc.getCardId(), amt)) {
                                    DataManager.saveAll(bankService, cardService);
                                    log("Spent " + formatMoney(amt) + " using Credit Card " + cardReferenceValue + ".");
                                    refreshCardsPageRef[0].run();
                                } else {
                                    log("ERROR: Insufficient available credit limit or invalid amount.");
                                }
                            } catch (NumberFormatException ex) {
                                log("ERROR: Enter a valid numeric amount.");
                            }
                        });

                        btnPayDebt.setOnAction(ev -> {
                            try {
                                double amt = Double.parseDouble(txtCardAmount.getText().trim());
                                if (cardService.payCreditCardDebt(cc.getCardId(), cc.getAccountNumber(), amt)) {
                                    DataManager.saveAll(bankService, cardService);
                                    log("Paid " + formatMoney(amt) + " towards Credit Card " + cardReferenceValue + " debt.");
                                    refreshDashboardData.run();
                                    refreshCardsPageRef[0].run();
                                } else {
                                    log("ERROR: Payment failed (check debt and account balance).");
                                }
                            } catch (NumberFormatException ex) {
                                log("ERROR: Enter a valid numeric amount.");
                            }
                        });

                        HBox creditControls = new HBox(10, txtCardAmount, btnSpend, btnPayDebt);
                        creditControls.setAlignment(Pos.CENTER_LEFT);

                        cardView.getChildren().addAll(creditInfo, creditControls);
                    }

                    issuedCardsContainer.getChildren().add(cardView);
                }
            }

            List<CardRequest> myRequests = cardService.getCustomerRequests();

            if (myRequests.isEmpty()) {
                requestsContainer.getChildren().add(
                        new Label("You have no card requests.")
                );
            } else {
                for (CardRequest request : myRequests) {
                    String statusText;
                    switch (request.getStatus()) {
                        case PENDING:
                            statusText = "PENDING";
                            break;
                        case APPROVED:
                            statusText = "APPROVED";
                            break;
                        case REJECTED:
                            statusText = "REJECTED";
                            break;
                        default:
                            statusText = "UNKNOWN";
                    }

                    Label requestInfo = new Label(
                            "Account: " + request.getAccountNumber() +
                            " | Type: " + request.getCardType() +
                            " | Status: " + statusText +
                            " | Date: " +
                            request.getRequestDate().format(
                                    DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
                            )
                    );

                    requestInfo.setWrapText(true);
                    requestInfo.setPadding(new Insets(10));
                    requestInfo.setStyle(
                            "-fx-background-color: #f1f5f9;" +
                            "-fx-background-radius: 7;"
                    );

                    requestsContainer.getChildren().add(requestInfo);
                }
            }
        };
        refreshCardsPageRef[0] = refreshCardsPage;

        btnRequestCard.setOnAction(e -> {
            String selectedAccount = cmbCardAccount.getValue();

            if (selectedAccount == null) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Account Required",
                        "Please select an account first."
                );
                return;
            }

            String accountNumber = selectedAccount.split(" ")[0];
            CardType selectedType = cmbCardType.getValue();

            CardRequest request = cardService.submitRequest(accountNumber, selectedType);

            if (request == null) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Request Not Created",
                        "You may already have a pending request or an active " + selectedType + " card for this account."
                );
                return;
            }

            DataManager.saveAll(bankService, cardService);
            log(selectedType + " card request submitted: " + request.getRequestId());
            refreshCardsPage.run();

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Request Submitted",
                    "Your " + selectedType + " card request has been submitted successfully."
            );
        });

        cardRequestPanel.getChildren().addAll(
                createFieldLabel("Select Account:"),
                cmbCardAccount,
                createFieldLabel("Card Type:"),
                cmbCardType,
                btnRequestCard
        );

        VBox issuedCardsPanel = createWhiteCard("My Bank Cards");
        issuedCardsPanel.getChildren().add(issuedCardsContainer);

        VBox requestsPanel = createWhiteCard("My Card Requests");
        requestsPanel.getChildren().add(requestsContainer);

        pageCards.getChildren().addAll(
                cardRequestPanel,
                issuedCardsPanel,
                requestsPanel
        );

        refreshCardsPage.run();

        ScrollPane cardsScrollPane = new ScrollPane(pageCards);
        cardsScrollPane.setFitToWidth(true);
        cardsScrollPane.setStyle("-fx-background-color: transparent; -fx-background: #f3f6fb;");
        cardsScrollPane.setPannable(true);

        navAccounts.setOnAction(e -> { refreshDashboardData.run(); contentArea.getChildren().setAll(pageAccounts); });
        navOperations.setOnAction(e -> { refreshDashboardData.run(); contentArea.getChildren().setAll(pageOperations); });
        navHistory.setOnAction(e -> { refreshDashboardData.run(); renderLinkedListVisual.run(); contentArea.getChildren().setAll(pageHistory); });
        navSupport.setOnAction(e -> contentArea.getChildren().setAll(pageSupport));
        navCards.setOnAction(e -> {refreshCardsPage.run(); contentArea.getChildren().setAll(cardsScrollPane);});
        navMarket.setOnAction(e -> contentArea.getChildren().setAll(pageMarket));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button btnLogout = createPrimaryButton("Log Out", "#ef4444");
        btnLogout.setMaxWidth(Double.MAX_VALUE);
        btnLogout.setOnAction(e -> { authService.logout(); showAuthScreen(); });

        sidebar.getChildren().addAll(sideBrand, userBadge, new Separator(), navAccounts, navOperations, navHistory, navSupport, navCards, navMarket, spacer, btnLogout);

        root.setTop(createTopBar("CUSTOMER DASHBOARD", "Your personal banking overview", customer.getName(), () -> { refreshDashboardData.run(); renderLinkedListVisual.run(); refreshCardsPage.run(); }));
        root.setLeft(sidebar);
        root.setCenter(contentArea);
        root.setBottom(createConsolePane());

        primaryStage.setScene(new Scene(root, 1360, 860));
    }

    private VBox createMarketPage() {
        stopMarketRefreshTimer();

        VBox page = new VBox(15);
        page.setPadding(new Insets(5));
        page.setFillWidth(true);

        VBox card = createWhiteCard("Bank Market Rates");

        ComboBox<String> bankFilter = createStyledComboBox(240);
        bankFilter.setPromptText("Select bank");
        bankFilter.getItems().add("All Banks");
        bankFilter.setValue("All Banks");

        ComboBox<String> assetFilter = createStyledComboBox(180);
        assetFilter.setPromptText("Select product");
        assetFilter.getItems().addAll(
                "All Products", "USD", "EUR", "GBP", "XAU", "CEYREK"
        );
        assetFilter.setValue("All Products");

        Button refreshButton = createPrimaryButton("Refresh Rates", "#2563eb");
        Label statusLabel = new Label("Market data has not been loaded yet.");
        statusLabel.setTextFill(Color.web("#64748b"));
        Label sourceLabel = new Label("Source: Piyasadöviz | Prices are indicative bank buy/sell rates.");
        sourceLabel.setTextFill(Color.web("#64748b"));
        sourceLabel.setStyle("-fx-font-size: 11px;");

        TableView<MarketQuote> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 12px;");
        table.setPlaceholder(new Label("No market data available."));
        table.setPrefHeight(470);

        TableColumn<MarketQuote, String> bankColumn = new TableColumn<>("Bank");
        bankColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getBankName()));

        TableColumn<MarketQuote, String> assetColumn = new TableColumn<>("Product");
        assetColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getAssetCode() + " - " + data.getValue().getAssetName()));

        TableColumn<MarketQuote, String> buyColumn = new TableColumn<>("Bank Buy");
        buyColumn.setCellValueFactory(data ->
                new SimpleStringProperty(formatMarketPrice(data.getValue().getBuyPrice())));

        TableColumn<MarketQuote, String> sellColumn = new TableColumn<>("Bank Sell");
        sellColumn.setCellValueFactory(data ->
                new SimpleStringProperty(formatMarketPrice(data.getValue().getSellPrice())));

        TableColumn<MarketQuote, String> unitColumn = new TableColumn<>("Unit");
        unitColumn.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getUnit())));

        TableColumn<MarketQuote, String> updatedColumn = new TableColumn<>("Last Updated");
        updatedColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getUpdatedAt().format(
                                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss XXX"))));

        table.getColumns().addAll(
                bankColumn, assetColumn, buyColumn, sellColumn, unitColumn, updatedColumn
        );

        ObservableList<MarketQuote> allQuotes = FXCollections.observableArrayList();
        ObservableList<MarketQuote> visibleQuotes = FXCollections.observableArrayList();
        table.setItems(visibleQuotes);

        Runnable applyFilters = () -> {
            String selectedBank = bankFilter.getValue();
            String selectedAsset = assetFilter.getValue();
            visibleQuotes.clear();
            for (MarketQuote quote : allQuotes) {
                boolean matchesBank = selectedBank == null
                        || selectedBank.equals("All Banks")
                        || quote.getBankName().equals(selectedBank);
                boolean matchesAsset = selectedAsset == null
                        || selectedAsset.equals("All Products")
                        || quote.getAssetCode().equals(selectedAsset);
                if (matchesBank && matchesAsset) {
                    visibleQuotes.add(quote);
                }
            }
        };

        bankFilter.setOnAction(event -> applyFilters.run());
        assetFilter.setOnAction(event -> applyFilters.run());

        Runnable loadQuotes = () -> {
            refreshButton.setDisable(true);
            statusLabel.setText("Loading current bank rates...");

            Task<List<MarketQuote>> task = new Task<>() {
                @Override
                protected List<MarketQuote> call() throws Exception {
                    return new MarketDataService().fetchMarketQuotes();
                }
            };

            task.setOnSucceeded(event -> {
                allQuotes.setAll(task.getValue());

                String previousBank = bankFilter.getValue();
                TreeSet<String> banks = new TreeSet<>();
                for (MarketQuote quote : allQuotes) {
                    banks.add(quote.getBankName());
                }
                bankFilter.getItems().setAll("All Banks");
                bankFilter.getItems().addAll(banks);
                if (previousBank != null && bankFilter.getItems().contains(previousBank)) {
                    bankFilter.setValue(previousBank);
                } else {
                    bankFilter.setValue("All Banks");
                }

                applyFilters.run();
                statusLabel.setText(
                        "Loaded " + allQuotes.size() + " quotes | Updated: "
                                + OffsetDateTime.now().format(
                                        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss XXX"))
                );
                refreshButton.setDisable(false);
            });

            task.setOnFailed(event -> {
                Throwable error = task.getException();
                String message = error == null ? "Unknown error" : error.getMessage();
                statusLabel.setText("Could not load market rates: " + message);
                refreshButton.setDisable(false);
                log("MARKET API ERROR: " + message);
            });

            Thread worker = new Thread(task, "market-data-loader");
            worker.setDaemon(true);
            worker.start();
        };

        refreshButton.setOnAction(event -> loadQuotes.run());

        HBox filters = new HBox(10,
                createFieldLabel("Bank:"), bankFilter,
                createFieldLabel("Product:"), assetFilter,
                refreshButton
        );
        filters.setAlignment(Pos.CENTER_LEFT);

        Customer currentCustomer = AuthService.getCurrentCustomer();
        if (currentCustomer != null && !AuthService.isAdmin()) {
            ComboBox<String> cmbTradeAccount = createStyledComboBox(240);
            cmbTradeAccount.setPromptText("Select TRY account");
            for (Account acc : getCustomerAccounts(currentCustomer)) {
                cmbTradeAccount.getItems().add(acc.getAccountNumber() + " | " + acc.getAccountType());
            }
            if (!cmbTradeAccount.getItems().isEmpty()) {
                cmbTradeAccount.getSelectionModel().selectFirst();
            }

            TextField txtTradeAmount = createStyledTextField("Unit Amount");
            txtTradeAmount.setPrefWidth(120);

            Button btnBuy = createPrimaryButton("Buy Selected", "#16a34a");
            Button btnSell = createPrimaryButton("Sell Selected", "#dc2626");

            Label lblHoldings = new Label();
            lblHoldings.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
            lblHoldings.setTextFill(Color.web("#0f172a"));

            Runnable refreshHoldings = () -> {
                if (currentCustomer.getHoldings().isEmpty()) {
                    lblHoldings.setText("My Portfolio: Empty");
                } else {
                    StringBuilder sb = new StringBuilder("My Portfolio: ");
                    currentCustomer.getHoldings().forEach((code, amt) ->
                            sb.append(String.format(Locale.US, "%s: %.2f   |   ", code, amt)));
                    lblHoldings.setText(sb.toString());
                }
            };
            refreshHoldings.run();

            btnBuy.setOnAction(ev -> {
                MarketQuote selectedQuote = table.getSelectionModel().getSelectedItem();
                String selectedAcc = cmbTradeAccount.getValue();
                if (selectedQuote == null || selectedAcc == null) {
                    log("ERROR: Select a rate row from the table and an account first.");
                    return;
                }
                try {
                    double amt = Double.parseDouble(txtTradeAmount.getText().trim());
                    String accNo = selectedAcc.split(" ")[0];
                    if (bankService.buyAsset(currentCustomer, accNo, selectedQuote, amt)) {
                        DataManager.saveAll(bankService, cardService);
                        refreshHoldings.run();
                        log("BOUGHT " + amt + " " + selectedQuote.getAssetCode() + " from " + selectedQuote.getBankName() + ".");
                        txtTradeAmount.clear();
                    } else {
                        log("ERROR: Insufficient TRY balance or invalid amount.");
                    }
                } catch (NumberFormatException ex) {
                    log("ERROR: Enter a valid numeric amount.");
                }
            });

            btnSell.setOnAction(ev -> {
                MarketQuote selectedQuote = table.getSelectionModel().getSelectedItem();
                String selectedAcc = cmbTradeAccount.getValue();
                if (selectedQuote == null || selectedAcc == null) {
                    log("ERROR: Select a rate row from the table and an account first.");
                    return;
                }
                try {
                    double amt = Double.parseDouble(txtTradeAmount.getText().trim());
                    String accNo = selectedAcc.split(" ")[0];
                    if (bankService.sellAsset(currentCustomer, accNo, selectedQuote, amt)) {
                        DataManager.saveAll(bankService, cardService);
                        refreshHoldings.run();
                        log("SOLD " + amt + " " + selectedQuote.getAssetCode() + " to " + selectedQuote.getBankName() + ".");
                        txtTradeAmount.clear();
                    } else {
                        log("ERROR: Insufficient " + selectedQuote.getAssetCode() + " balance or invalid amount.");
                    }
                } catch (NumberFormatException ex) {
                    log("ERROR: Enter a valid numeric amount.");
                }
            });

            HBox tradeRow = new HBox(10, createFieldLabel("Account:"), cmbTradeAccount, txtTradeAmount, btnBuy, btnSell);
            tradeRow.setAlignment(Pos.CENTER_LEFT);
            VBox tradePanel = new VBox(8, lblHoldings, tradeRow);
            tradePanel.setPadding(new Insets(10, 0, 0, 0));
            card.getChildren().add(tradePanel);
        }

        card.getChildren().addAll(filters, table, statusLabel, sourceLabel);
        page.getChildren().add(card);
        VBox.setVgrow(card, Priority.ALWAYS);

        marketRefreshTimer = new Timeline(
                new KeyFrame(Duration.minutes(5), event -> loadQuotes.run())
        );
        marketRefreshTimer.setCycleCount(Timeline.INDEFINITE);
        marketRefreshTimer.play();

        loadQuotes.run();
        return page;
    }

    private String formatMarketPrice(BigDecimal price) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.forLanguageTag("tr-TR"));
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(4);
        return format.format(price) + " TRY";
    }

    private void stopMarketRefreshTimer() {
        if (marketRefreshTimer != null) {
            marketRefreshTimer.stop();
            marketRefreshTimer = null;
        }
    }

    private void showAdminDashboard() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f3f6fb;");

        StackPane adminContent = new StackPane();
        adminContent.setPadding(new Insets(28));

        ComboBox<String> cmbAllAccounts = createStyledComboBox(300);
        ComboBox<String> cmbAllCustomers = createStyledComboBox(340);

        TableView<Account> accTable = new TableView<>();
        accTable.setPrefHeight(260);
        accTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        accTable.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 12px;");

        TableColumn<Account, String> colAccNo = new TableColumn<>("Account No");
        colAccNo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAccountNumber()));

        TableColumn<Account, String> colAccType = new TableColumn<>("Type");
        colAccType.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAccountType()));

        TableColumn<Account, String> colAccOwner = new TableColumn<>("Owner");
        colAccOwner.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCustomer().getName() + " (ID: " + d.getValue().getCustomer().getId() + ")"));

        TableColumn<Account, String> colAccBal = new TableColumn<>("Balance");
        colAccBal.setCellValueFactory(d -> new SimpleStringProperty(formatMoney(d.getValue().getBalance())));

        TableColumn<Account, String> colAccExtra = new TableColumn<>("Limit / Rate");
        colAccExtra.setCellValueFactory(d -> {
            Account a = d.getValue();
            if (a instanceof CheckingAccount) {
                return new SimpleStringProperty("Overdraft: " + formatMoney(((CheckingAccount) a).getOverdraftLimit()));
            } else if (a instanceof SavingsAccount) {
                return new SimpleStringProperty("Interest: " + ((SavingsAccount) a).getInterestRate() + "%");
            }
            return new SimpleStringProperty("-");
        });
        accTable.getColumns().addAll(colAccNo, colAccType, colAccOwner, colAccBal, colAccExtra);

        TableView<Customer> custTable = new TableView<>();
        custTable.setPrefHeight(260);
        custTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        custTable.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 12px;");

        TableColumn<Customer, String> colCustId = new TableColumn<>("Customer ID");
        colCustId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));

        TableColumn<Customer, String> colCustName = new TableColumn<>("Full Name");
        colCustName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));

        TableColumn<Customer, String> colCustAccCount = new TableColumn<>("Open Accounts");
        colCustAccCount.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(getCustomerAccounts(d.getValue()).size())));

        custTable.getColumns().addAll(colCustId, colCustName, colCustAccCount);

        Runnable refreshAdminData = () -> {
            String previousAccount = cmbAllAccounts.getValue();
            cmbAllAccounts.getItems().clear();
            accTable.getItems().clear();
            List<Account> allAccounts = new ArrayList<>(CreateAccount.getAccounts().values());
            allAccounts.sort(Comparator.comparing(Account::getAccountNumber));
            for (Account acc : allAccounts) {
                accTable.getItems().add(acc);
                cmbAllAccounts.getItems().add(
                        acc.getAccountNumber() + " | " + acc.getAccountType() + " | " + acc.getCustomer().getName() + " (" + formatMoney(acc.getBalance()) + ")"
                );
            }
            selectMatchingAccount(cmbAllAccounts, previousAccount);

            cmbAllCustomers.getItems().clear();
            custTable.getItems().clear();
            List<Customer> allCustomers = new ArrayList<>(CreateCustomer.getCustomers().values());
            allCustomers.sort(Comparator.comparingInt(Customer::getId));
            for (Customer c : allCustomers) {
                custTable.getItems().add(c);
                cmbAllCustomers.getItems().add(c.getId() + " | " + c.getName());
            }
            if (!cmbAllCustomers.getItems().isEmpty()) {
                cmbAllCustomers.getSelectionModel().selectFirst();
            }
        };
        refreshAdminData.run();

        VBox pageQueue = new VBox(15);
        VBox queueCard = createWhiteCard("Live Priority Queue (Service Requests)");
        VBox queueListContainer = new VBox(8);
        queueListContainer.setPadding(new Insets(5));

        ScrollPane queueScroll = new ScrollPane(queueListContainer);
        queueScroll.setFitToWidth(true);
        queueScroll.setPrefHeight(280);
        queueScroll.setStyle("-fx-background-color: transparent;");

        Runnable refreshQueueVisual = () -> {
            queueListContainer.getChildren().clear();
            List<ServiceRequest> requests = bankService.getPendingRequests();
            if (requests.isEmpty()) {
                Label emptyLbl = new Label("Queue is currently empty (No pending service requests).");
                emptyLbl.setTextFill(Color.web("#64748b"));
                queueListContainer.getChildren().add(emptyLbl);
                return;
            }
            for (int i = 0; i < requests.size(); i++) {
                queueListContainer.getChildren().add(createPriorityQueueItemCard(requests.get(i), i == 0));
            }
        };
        refreshQueueVisual.run();

        HBox queueButtons = new HBox(12);
        Button btnProcessQueue = createPrimaryButton("Process Next Request (Pop Queue)", "#ea580c");
        Button btnRefreshQueue = createPrimaryButton("Refresh Queue", "#475569");

        btnProcessQueue.setOnAction(e -> {
            log(captureSystemOut(() -> adminService.adminProcessNextServiceRequest(bankService)));
            refreshQueueVisual.run();
        });
        btnRefreshQueue.setOnAction(e -> refreshQueueVisual.run());

        queueButtons.getChildren().addAll(btnProcessQueue, btnRefreshQueue);
        queueCard.getChildren().addAll(queueButtons, queueScroll);
        pageQueue.getChildren().add(queueCard);

        VBox pageManage = new VBox(15);
        VBox manageCard = createWhiteCard("Account & Customer Controls");
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);

        TextField txtAmountOrLimit = createStyledTextField("Amount, Overdraft Limit, or Interest Rate (%)");
        txtAmountOrLimit.setPrefWidth(360);

        HBox accBtns = new HBox(10);
        Button btnAddMoney = createPrimaryButton("Add Funds", "#16a34a");
        Button btnRemoveMoney = createPrimaryButton("Remove Funds", "#dc2626");
        Button btnSetLimit = createPrimaryButton("Set Overdraft", "#7c3aed");
        Button btnSetInterest = createPrimaryButton("Set Interest Rate", "#0d9488");
        Button btnApplyInterest = createPrimaryButton("Apply Interest", "#0284c7");
        Button btnDelAcc = createPrimaryButton("Delete Account", "#475569");

        btnAddMoney.setOnAction(e -> {
            String selected = cmbAllAccounts.getValue();
            if (selected == null) { log("ERROR: No account selected."); return; }
            try {
                String acc = selected.split(" ")[0];
                double val = Double.parseDouble(txtAmountOrLimit.getText().trim());
                log(captureSystemOut(() -> {
                    if (adminService.adminAddMoney(acc, val)) System.out.println("Added +" + val + " to " + acc);
                }));
                txtAmountOrLimit.clear();
                refreshAdminData.run();
            } catch (NumberFormatException ex) { log("ERROR: Please enter a valid amount."); }
        });

        btnRemoveMoney.setOnAction(e -> {
            String selected = cmbAllAccounts.getValue();
            if (selected == null) { log("ERROR: No account selected."); return; }
            try {
                String acc = selected.split(" ")[0];
                double val = Double.parseDouble(txtAmountOrLimit.getText().trim());
                log(captureSystemOut(() -> {
                    if (adminService.adminRemoveMoney(acc, val)) System.out.println("Removed -" + val + " from " + acc);
                }));
                txtAmountOrLimit.clear();
                refreshAdminData.run();
            } catch (NumberFormatException ex) { log("ERROR: Please enter a valid amount."); }
        });

        btnSetLimit.setOnAction(e -> {
            String selected = cmbAllAccounts.getValue();
            if (selected == null) { log("ERROR: No account selected."); return; }
            try {
                String acc = selected.split(" ")[0];
                double val = Double.parseDouble(txtAmountOrLimit.getText().trim());
                if (val < 0 || val > 10000.0) {
                    log("ERROR: Bank policy restricts overdraft limit between $0 and $10,000.");
                    return;
                }
                log(captureSystemOut(() -> {
                    if (adminService.adminSetOverdraftLimit(acc, val)) {
                        System.out.println("Updated overdraft limit for " + acc + " to $" + val);
                    }
                }));
                txtAmountOrLimit.clear();
                refreshAdminData.run();
            } catch (NumberFormatException ex) { log("ERROR: Please enter a valid limit."); }
        });

        btnSetInterest.setOnAction(e -> {
            String selected = cmbAllAccounts.getValue();
            if (selected == null) { log("ERROR: No account selected."); return; }
            try {
                String accNo = selected.split(" ")[0];
                double rate = Double.parseDouble(txtAmountOrLimit.getText().trim());
                if (rate <= 0 || rate > 25.0) {
                    log("ERROR: Bank policy restricts interest rate between 0.1% and 25.0%.");
                    return;
                }
                Account account = CreateAccount.getAccounts().get(accNo);
                if (!(account instanceof SavingsAccount)) {
                    log("ERROR: Interest rate can only be changed for Savings Accounts.");
                    return;
                }
                ((SavingsAccount) account).setInterestRate(rate);
                log("Updated interest rate for " + accNo + " to " + rate + "%");
                txtAmountOrLimit.clear();
                refreshAdminData.run();
            } catch (NumberFormatException ex) { log("ERROR: Please enter a valid interest rate."); }
        });

        btnApplyInterest.setOnAction(e -> {
            int count = 0;
            for (Account acc : CreateAccount.getAccounts().values()) {
                if (acc instanceof SavingsAccount) {
                    ((SavingsAccount) acc).addInterest();
                    count++;
                }
            }
            log(count > 0 ? "Applied interest to " + count + " Savings Account(s)." : "No Savings Accounts found.");
            refreshAdminData.run();
        });

        btnDelAcc.setOnAction(e -> {
            String selected = cmbAllAccounts.getValue();
            if (selected == null) { log("ERROR: No account selected."); return; }
            String acc = selected.split(" ")[0];
            if (confirmAction("Delete Account", "Are you sure you want to permanently delete account " + acc + "?")) {
                log(captureSystemOut(() -> {
                    if (adminService.adminDeleteAccount(acc)) System.out.println("Deleted account " + acc);
                }));
                refreshAdminData.run();
            }
        });
        accBtns.getChildren().addAll(btnAddMoney, btnRemoveMoney, btnSetLimit, btnSetInterest, btnApplyInterest, btnDelAcc);

        Button btnDelCust = createPrimaryButton("Delete Customer", "#b91c1c");
        btnDelCust.setOnAction(e -> {
            String selected = cmbAllCustomers.getValue();
            if (selected == null) { log("ERROR: No customer selected."); return; }
            int id = Integer.parseInt(selected.split(" ")[0]);
            if (confirmAction("Delete Customer", "Are you sure you want to delete customer " + selected + "?")) {
                log(captureSystemOut(() -> {
                    if (adminService.adminDeleteCustomer(id)) System.out.println("Deleted customer ID: " + id);
                }));
                refreshAdminData.run();
            }
        });

        grid.add(createFieldLabel("Select Account:"), 0, 0);
        grid.add(createAccountPicker(cmbAllAccounts), 1, 0);
        grid.add(createFieldLabel("Amount / Limit:"), 0, 1);
        grid.add(txtAmountOrLimit, 1, 1);
        grid.add(accBtns, 1, 2);
        grid.add(createFieldLabel("Select Customer:"), 0, 3);
        grid.add(new HBox(10, cmbAllCustomers, btnDelCust), 1, 3);

        manageCard.getChildren().add(grid);
        pageManage.getChildren().add(manageCard);

        VBox pageTables = new VBox(15);
        VBox tablesCard = createWhiteCard("System Records (Customers & Accounts)");
        TabPane recordTabs = new TabPane();
        recordTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        recordTabs.getTabs().addAll(
                new Tab("All Accounts", accTable),
                new Tab("All Customers", custTable)
        );
        tablesCard.getChildren().add(recordTabs);
        pageTables.getChildren().add(tablesCard);

        VBox pageCardRequests = new VBox(15);
        VBox cardRequestsCard = createWhiteCard("Bank Card Applications");

        TableView<CardRequest> cardRequestTable = new TableView<>();
        cardRequestTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        cardRequestTable.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 12px;");
        cardRequestTable.setPrefHeight(420);
        cardRequestTable.setPlaceholder(new Label("There are no pending card applications."));

        TableColumn<CardRequest, String> requestCustomerColumn = new TableColumn<>("Customer");
        requestCustomerColumn.setCellValueFactory(data -> {
            Customer requestCustomer = CreateCustomer.getCustomers()
                    .get(data.getValue().getCustomerId());
            String customerName = requestCustomer == null
                    ? "Unknown customer"
                    : requestCustomer.getName();
            return new SimpleStringProperty(
                    customerName + " (ID: " + data.getValue().getCustomerId() + ")");
        });

        TableColumn<CardRequest, String> requestAccountColumn = new TableColumn<>("Account Number");
        requestAccountColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getAccountNumber()));

        TableColumn<CardRequest, String> requestTypeColumn = new TableColumn<>("Card Type");
        requestTypeColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getCardType().toString()));

        TableColumn<CardRequest, String> requestDateColumn = new TableColumn<>("Request Date");
        requestDateColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getRequestDate() == null
                        ? "-"
                        : data.getValue().getRequestDate().format(
                                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))));

        TableColumn<CardRequest, String> requestStatusColumn = new TableColumn<>("Status");
        requestStatusColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getStatus().toString()));

        cardRequestTable.getColumns().addAll(
                requestCustomerColumn,
                requestAccountColumn,
                requestTypeColumn,
                requestDateColumn,
                requestStatusColumn
        );

        Label cardRequestCount = new Label();
        cardRequestCount.setTextFill(Color.web("#64748b"));

        Runnable refreshCardRequests = () -> {
            List<CardRequest> pendingCardRequests = cardService.getPendingRequests();
            pendingCardRequests.sort(Comparator.comparing(
                    CardRequest::getRequestDate,
                    Comparator.nullsLast(Comparator.naturalOrder())
            ));
            cardRequestTable.getItems().setAll(pendingCardRequests);
            cardRequestCount.setText(
                    "Pending applications: " + pendingCardRequests.size());
        };

        Button btnApproveCard = createPrimaryButton("Approve Selected", "#16a34a");
        Button btnRejectCard = createPrimaryButton("Reject Selected", "#dc2626");
        Button btnRefreshCardRequests = createPrimaryButton("Refresh", "#475569");

        btnApproveCard.setOnAction(e -> {
            CardRequest selectedRequest = cardRequestTable.getSelectionModel().getSelectedItem();
            if (selectedRequest == null) {
                showAlert(Alert.AlertType.WARNING, "No Application Selected",
                        "Select a card application first.");
                return;
            }

            if (cardService.approveRequest(selectedRequest.getRequestId())) {
                DataManager.saveAll(bankService, cardService);
                refreshCardRequests.run();
                showAlert(Alert.AlertType.INFORMATION, "Application Approved",
                        "The " + selectedRequest.getCardType() + " card has been issued successfully.");
            } else {
                refreshCardRequests.run();
                showAlert(Alert.AlertType.ERROR, "Approval Failed",
                        "The application could not be approved. The account may no longer be valid or may already have an active card of this type.");
            }
        });

        btnRejectCard.setOnAction(e -> {
            CardRequest selectedRequest = cardRequestTable.getSelectionModel().getSelectedItem();
            if (selectedRequest == null) {
                showAlert(Alert.AlertType.WARNING, "No Application Selected",
                        "Select a card application first.");
                return;
            }

            if (!confirmAction("Reject Card Application",
                    "Are you sure you want to reject this card application?")) {
                return;
            }

            if (cardService.rejectRequest(selectedRequest.getRequestId())) {
                DataManager.saveAll(bankService, cardService);
                refreshCardRequests.run();
                showAlert(Alert.AlertType.INFORMATION, "Application Rejected",
                        "The card application has been rejected.");
            } else {
                refreshCardRequests.run();
                showAlert(Alert.AlertType.ERROR, "Rejection Failed",
                        "The application could not be rejected. It may no longer be pending.");
            }
        });

        btnRefreshCardRequests.setOnAction(e -> refreshCardRequests.run());

        HBox cardRequestActions = new HBox(10,
                btnApproveCard, btnRejectCard, btnRefreshCardRequests);
        cardRequestActions.setAlignment(Pos.CENTER_LEFT);

        cardRequestsCard.getChildren().addAll(
                cardRequestCount, cardRequestTable, cardRequestActions);
        pageCardRequests.getChildren().add(cardRequestsCard);
        refreshCardRequests.run();

        adminContent.getChildren().add(pageQueue);

        VBox adminSidebar = new VBox(8);
        adminSidebar.setPrefWidth(258);
        adminSidebar.setPadding(new Insets(26, 16, 22, 16));
        adminSidebar.setStyle("-fx-background-color: linear-gradient(to bottom, #101b31, #172b49); -fx-border-color: #263b5c; -fx-border-width: 0 1 0 0;");

        Label sideBrand = new Label("COREBANK");
        sideBrand.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 21));
        sideBrand.setTextFill(Color.WHITE);
        sideBrand.setPadding(new Insets(2, 10, 18, 10));

        Label adminBadge = new Label("🛡️  ADMINISTRATOR\nSYSTEM CONTROL");
        adminBadge.setTextFill(Color.web("#e2e8f0"));
        adminBadge.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        adminBadge.setPadding(new Insets(14, 10, 18, 10));
        adminBadge.setMaxWidth(Double.MAX_VALUE);
        adminBadge.setStyle("-fx-background-color: #203653; -fx-background-radius: 12;");

        Button navQueue = createSidebarButton("🚨  Priority Queue");
        Button navCardRequests = createSidebarButton("💳  Card Applications");
        Button navManage = createSidebarButton("⚙️  Account Controls");
        Button navRecords = createSidebarButton("📊  System Records");
        Button navMarket = createSidebarButton("📈  Market Rates");
        VBox pageMarket = createMarketPage();

        navQueue.setOnAction(e -> { refreshQueueVisual.run(); adminContent.getChildren().setAll(pageQueue); });
        navCardRequests.setOnAction(e -> {
            refreshCardRequests.run();
            adminContent.getChildren().setAll(pageCardRequests);
        });
        navManage.setOnAction(e -> { refreshAdminData.run(); adminContent.getChildren().setAll(pageManage); });
        navRecords.setOnAction(e -> { refreshAdminData.run(); adminContent.getChildren().setAll(pageTables); });
        navMarket.setOnAction(e -> adminContent.getChildren().setAll(pageMarket));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button btnLogout = createPrimaryButton("Log Out", "#ef4444");
        btnLogout.setMaxWidth(Double.MAX_VALUE);
        btnLogout.setOnAction(e -> { authService.logout(); showAuthScreen(); });

        adminSidebar.getChildren().addAll(
                sideBrand, adminBadge, new Separator(),
                navQueue, navCardRequests, navManage, navRecords, navMarket,
                spacer, btnLogout
        );

        root.setTop(createTopBar("ADMIN CONTROL CENTER", "Manage customers, accounts and banking services", "SYSTEM ADMIN", refreshAdminData));
        root.setLeft(adminSidebar);
        root.setCenter(adminContent);
        root.setBottom(createConsolePane());

        primaryStage.setScene(new Scene(root, 1360, 860));
    }

    private HBox createTopBar(String titleText, String subtitleText, String userText, Runnable refreshDisplayedValues) {
        HBox bar = new HBox(14);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(18, 34, 18, 34));
        bar.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e6ebf2; -fx-border-width: 0 0 1 0;");

        VBox titles = new VBox(4);
        Label title = new Label(titleText);
        title.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 18));
        title.setTextFill(Color.web("#14243d"));
        Label subtitle = new Label(subtitleText);
        subtitle.setFont(Font.font("Segoe UI", 12));
        subtitle.setTextFill(Color.web("#8290a5"));
        titles.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label currencyLabel = new Label("DISPLAY CURRENCY");
        currencyLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 9));
        currencyLabel.setTextFill(Color.web("#64748b"));

        ComboBox<String> currencyPicker = new ComboBox<>();
        currencyPicker.getItems().addAll("TRY", "USD");
        currencyPicker.setValue(displayCurrency);
        currencyPicker.setPrefWidth(92);
        currencyPicker.setTooltip(new Tooltip("Changes display only. Account operations remain in TRY."));
        currencyPicker.setOnAction(event -> {
            String selected = currencyPicker.getValue();
            if ("USD".equals(selected) && usdTryRate == null) {
                currencyPicker.setValue("TRY");
                showAlert(Alert.AlertType.INFORMATION, "Exchange Rate Not Ready",
                        "The USD exchange rate is not available yet. Please try again in a moment.");
                return;
            }
            displayCurrency = selected;
            refreshDisplayedValues.run();
        });

        VBox currencyBox = new VBox(4, currencyLabel, currencyPicker);
        currencyBox.setAlignment(Pos.CENTER_LEFT);

        Label secure = new Label("●  SECURE SESSION");
        secure.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
        secure.setTextFill(Color.web("#0f9f79"));
        secure.setPadding(new Insets(9, 12, 9, 12));
        secure.setStyle("-fx-background-color: #e8f8f2; -fx-background-radius: 18;");

        Label brand = new Label(userText);
        brand.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        brand.setTextFill(Color.web("#263b59"));
        brand.setPadding(new Insets(10, 15, 10, 15));
        brand.setStyle("-fx-background-color: #f0f4fa; -fx-background-radius: 18; -fx-border-color: #e2e9f3; -fx-border-radius: 18;");

        bar.getChildren().addAll(titles, spacer, currencyBox, secure, brand);
        return bar;
    }

    private String formatMoney(double amountInTry) {
        if ("USD".equals(displayCurrency)) {
            if (usdTryRate == null || usdTryRate.compareTo(BigDecimal.ZERO) <= 0) {
                return "USD rate unavailable";
            }
            double usdAmount = BigDecimal.valueOf(amountInTry)
                    .divide(usdTryRate, 2, java.math.RoundingMode.HALF_UP)
                    .doubleValue();
            return String.format(Locale.US, "$%,.2f", usdAmount);
        }
        return String.format(Locale.US, "₺%,.2f", amountInTry);
    }

    private void loadUsdTryRateInBackground() {
        Task<BigDecimal> task = new Task<>() {
            @Override
            protected BigDecimal call() throws Exception {
                List<MarketQuote> quotes = new MarketDataService().fetchMarketQuotes();
                List<BigDecimal> usdRates = new ArrayList<>();
                for (MarketQuote quote : quotes) {
                    if ("USD".equalsIgnoreCase(quote.getAssetCode())) {
                        BigDecimal mid = quote.getBuyPrice().add(quote.getSellPrice())
                                .divide(BigDecimal.valueOf(2), 6, java.math.RoundingMode.HALF_UP);
                        if (mid.compareTo(BigDecimal.ZERO) > 0) {
                            usdRates.add(mid);
                        }
                    }
                }
                if (usdRates.isEmpty()) {
                    throw new IllegalStateException("No USD exchange-rate quote was returned.");
                }
                BigDecimal total = usdRates.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                return total.divide(BigDecimal.valueOf(usdRates.size()), 6, java.math.RoundingMode.HALF_UP);
            }
        };
        task.setOnSucceeded(event -> {
            usdTryRate = task.getValue();
            System.out.println("USD display rate loaded: " + usdTryRate + " TRY");
        });
        task.setOnFailed(event -> {
            System.err.println("Could not load USD display rate: " + task.getException().getMessage());
        });
        Thread thread = new Thread(task, "usd-rate-loader");
        thread.setDaemon(true);
        thread.start();
    }

    private void selectMatchingAccount(ComboBox<String> cmb, String previousSelection) {
        if (cmb.getItems().isEmpty()) return;
        if (previousSelection != null) {
            String prevAccNo = previousSelection.split(" ")[0];
            for (String item : cmb.getItems()) {
                if (item.startsWith(prevAccNo + " ")) {
                    cmb.setValue(item);
                    return;
                }
            }
        }
        cmb.getSelectionModel().selectFirst();
    }

    private HBox createAccountPicker(ComboBox<String> accountSelector) {
        Button searchButton = new Button();
        searchButton.setGraphic(createSearchIcon());
        searchButton.setTooltip(new Tooltip("Search account"));
        searchButton.setMinSize(36, 36);
        searchButton.setPrefSize(36, 36);
        searchButton.setMaxSize(36, 36);
        searchButton.setStyle("-fx-background-color: #e8eef7; -fx-background-radius: 10; -fx-border-color: #dce5f0; -fx-border-radius: 10; -fx-cursor: hand;");
        searchButton.setOnAction(event -> showAccountSearchDialog(accountSelector));

        HBox picker = new HBox(6, accountSelector, searchButton);
        picker.setAlignment(Pos.CENTER_LEFT);
        return picker;
    }

    private StackPane createSearchIcon() {
        javafx.scene.shape.Circle lens = new javafx.scene.shape.Circle(5);
        lens.setFill(Color.TRANSPARENT);
        lens.setStroke(Color.web("#334155"));
        lens.setStrokeWidth(1.8);

        javafx.scene.shape.Line handle = new javafx.scene.shape.Line(4, 4, 9, 9);
        handle.setStroke(Color.web("#334155"));
        handle.setStrokeWidth(1.8);

        StackPane icon = new StackPane(lens, handle);
        icon.setPrefSize(18, 18);
        return icon;
    }

    private void showAccountSearchDialog(ComboBox<String> accountSelector) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Find Account");
        dialog.setHeaderText("Type an account number, type, or owner name");
        dialog.initOwner(primaryStage);

        ButtonType selectButtonType = new ButtonType("Select", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(selectButtonType, ButtonType.CANCEL);

        TextField searchField = createStyledTextField("Start typing to see matching accounts");
        ListView<String> suggestions = new ListView<>();
        suggestions.setPlaceholder(new Label("Type to search available accounts."));
        suggestions.setPrefHeight(280);

        List<String> availableAccounts = new ArrayList<>(accountSelector.getItems());
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            String query = newValue.trim().toLowerCase(Locale.ROOT);
            if (query.isEmpty()) {
                suggestions.getItems().clear();
                return;
            }
            suggestions.setItems(FXCollections.observableArrayList(
                    availableAccounts.stream()
                            .filter(item -> item.toLowerCase(Locale.ROOT).contains(query))
                            .toList()
            ));
        });

        VBox content = new VBox(10, searchField, suggestions);
        content.setPrefWidth(420);
        dialog.getDialogPane().setContent(content);

        Button selectButton = (Button) dialog.getDialogPane().lookupButton(selectButtonType);
        selectButton.setDisable(true);
        suggestions.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> selectButton.setDisable(newValue == null)
        );
        suggestions.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && suggestions.getSelectionModel().getSelectedItem() != null) {
                selectButton.fire();
            }
        });

        dialog.setResultConverter(buttonType -> buttonType == selectButtonType
                ? suggestions.getSelectionModel().getSelectedItem()
                : null);

        dialog.showAndWait().ifPresent(selected -> {
            String accountNumber = selected.split(" ")[0];
            Account account = searchService.findAccount(accountNumber);
            if (account == null) {
                showAlert(Alert.AlertType.WARNING, "Account Not Found", "The selected account is no longer available.");
                return;
            }
            selectMatchingAccount(accountSelector, account.getAccountNumber() + " ");
        });
    }

    private VBox createLinkedListNodeCard(Transaction tx, boolean isHead) {
        VBox box = new VBox(4);
        box.setMinWidth(165);
        box.setPadding(new Insets(10));

        boolean isPositive = tx.getType() == TransactionType.DEPOSIT || tx.getType() == TransactionType.INTEREST;
        String borderColor = isPositive ? "#16a34a" : "#dc2626";

        box.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-border-color: " + borderColor + "; -fx-border-width: 2;");
        box.setEffect(new DropShadow(5, Color.rgb(0, 0, 0, 0.08)));

        Label lblPointer = new Label(isHead ? "HEAD NODE" : "NODE");
        lblPointer.setFont(Font.font("Consolas", FontWeight.BOLD, 10));
        lblPointer.setTextFill(Color.WHITE);
        lblPointer.setPadding(new Insets(2, 6, 2, 6));
        lblPointer.setStyle("-fx-background-color: " + (isHead ? "#2563eb" : "#64748b") + "; -fx-background-radius: 4;");

        Label lblType = new Label(tx.getType().toString());
        lblType.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        lblType.setTextFill(Color.web("#0f172a"));

        Label lblAmt = new Label((isPositive ? "+" : "-") + formatMoney(tx.getAmount()));
        lblAmt.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 13));
        lblAmt.setTextFill(Color.web(borderColor));

        Label lblBal = new Label("Balance: " + formatMoney(tx.getBalanceAfter()));
        lblBal.setFont(Font.font("Segoe UI", 10));
        lblBal.setTextFill(Color.web("#64748b"));

        box.getChildren().addAll(lblPointer, lblType, lblAmt, lblBal);
        return box;
    }

    private HBox createPriorityQueueItemCard(ServiceRequest req, boolean isNextToPop) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 14, 10, 14));
        row.setStyle("-fx-background-color: " + (isNextToPop ? "#fff7ed" : "#f8fafc") + "; -fx-background-radius: 8; -fx-border-color: " + (isNextToPop ? "#f97316" : "#cbd5e1") + "; -fx-border-radius: 8;");

        String badgeColor;
        switch (req.getUrgency()) {
            case HIGH: badgeColor = "#dc2626"; break;
            case MEDIUM: badgeColor = "#d97706"; break;
            default: badgeColor = "#16a34a"; break;
        }

        Label lblUrgency = new Label(req.getUrgency().toString());
        lblUrgency.setMinWidth(75);
        lblUrgency.setAlignment(Pos.CENTER);
        lblUrgency.setPadding(new Insets(4, 8, 4, 8));
        lblUrgency.setStyle("-fx-background-color: " + badgeColor + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11px; -fx-background-radius: 5;");

        Label lblInfo = new Label("Customer: " + req.getCustomer().getName() + " (ID: " + req.getCustomer().getId() + ")  |  Request: " + req.getDescription());
        lblInfo.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13));
        lblInfo.setTextFill(Color.web("#1e293b"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        row.getChildren().addAll(lblUrgency, lblInfo, spacer);

        if (isNextToPop) {
            Label nextTag = new Label("NEXT (HEAD)");
            nextTag.setStyle("-fx-background-color: #ea580c; -fx-text-fill: white; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 7; -fx-background-radius: 4;");
            row.getChildren().add(nextTag);
        }
        return row;
    }

    private VBox createAccountSummaryCard(Account acc) {
        VBox card = new VBox(9);
        card.setPrefWidth(275);
        card.setMinWidth(245);
        card.setPadding(new Insets(21));
        boolean isChecking = acc instanceof CheckingAccount;
        String accent = isChecking ? "#5b8def" : "#18b88a";
        String dark = isChecking ? "#142b50" : "#123c39";

        card.setStyle("-fx-background-color: linear-gradient(to bottom right, " + dark + ", " + (isChecking ? "#244d83" : "#17665a") + "); -fx-background-radius: 18; -fx-border-color: " + accent + "; -fx-border-width: 1; -fx-border-radius: 18;");
        card.setEffect(new DropShadow(15, Color.rgb(20, 39, 68, 0.16)));

        Label lblType = new Label(acc.getAccountType().toUpperCase(Locale.ROOT));
        lblType.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
        lblType.setTextFill(Color.web("#c9dcf7"));

        Label lblAccNo = new Label("ACCOUNT  •  " + acc.getAccountNumber());
        lblAccNo.setFont(Font.font("Consolas", FontWeight.BOLD, 12));
        lblAccNo.setTextFill(Color.web("#e3edf9"));

        Label balanceCaption = new Label("AVAILABLE BALANCE");
        balanceCaption.setFont(Font.font("Segoe UI", FontWeight.BOLD, 9));
        balanceCaption.setTextFill(Color.web("#b8cbe2"));
        Label lblBalance = new Label(formatMoney(acc.getBalance()));
        lblBalance.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 25));
        lblBalance.setTextFill(Color.WHITE);

        Region line = new Region();
        line.setPrefHeight(1);
        line.setStyle("-fx-background-color: #ffffff30;");

        Label extra = new Label();
        extra.setFont(Font.font("Segoe UI", 10));
        extra.setTextFill(Color.web("#d2e0ef"));
        if (isChecking) {
            extra.setText("Overdraft limit  •  " + formatMoney(((CheckingAccount) acc).getOverdraftLimit()));
        } else if (acc instanceof SavingsAccount) {
            extra.setText("Annual interest  •  " + ((SavingsAccount) acc).getInterestRate() + "%");
        }
        card.getChildren().addAll(lblType, lblAccNo, balanceCaption, lblBalance, line, extra);
        return card;
    }

    private VBox createWhiteCard(String titleText) {
        VBox card = new VBox(15);
        card.setPadding(new Insets(24));
        card.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 18; -fx-border-color: #e7edf5; -fx-border-radius: 18;");
        card.setEffect(new DropShadow(13, Color.rgb(31, 55, 90, 0.055)));

        Label title = new Label(titleText);
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        title.setTextFill(Color.web("#1a2b45"));
        Separator separator = new Separator();
        separator.setStyle("-fx-opacity: 0.55;");
        card.getChildren().addAll(title, separator);
        return card;
    }

    private ComboBox<String> createStyledComboBox(double width) {
        ComboBox<String> cmb = new ComboBox<>();
        cmb.setPrefWidth(width);
        cmb.setPrefHeight(43);
        cmb.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px; -fx-background-color: #f7f9fc; -fx-border-color: #dce5f0; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 2 7;");
        return cmb;
    }

    private TextField createStyledTextField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setPrefHeight(43);
        tf.setStyle("-fx-font-family: 'Segoe UI'; -fx-background-color: #f7f9fc; -fx-border-color: #dce5f0; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 0 14; -fx-font-size: 13px; -fx-text-fill: #172b46; -fx-prompt-text-fill: #98a5b7;");
        return tf;
    }

    private PasswordField createStyledPasswordField(String prompt) {
        PasswordField pf = new PasswordField();
        pf.setPromptText(prompt);
        pf.setPrefHeight(43);
        pf.setStyle("-fx-font-family: 'Segoe UI'; -fx-background-color: #f7f9fc; -fx-border-color: #dce5f0; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 0 14; -fx-font-size: 13px; -fx-text-fill: #172b46; -fx-prompt-text-fill: #98a5b7;");
        return pf;
    }

    private Label createFieldLabel(String text) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        lbl.setTextFill(Color.web("#62728a"));
        return lbl;
    }

    private Button createPrimaryButton(String text, String hexColor) {
        Button btn = new Button(text);
        btn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        btn.setTextFill(Color.WHITE);
        btn.setPadding(new Insets(11, 18, 11, 18));
        btn.setStyle("-fx-background-color: " + hexColor + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px; -fx-background-radius: 10; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(15,23,42,0.13), 8, 0, 0, 2);");
        btn.setOnMouseEntered(e -> btn.setOpacity(0.88));
        btn.setOnMouseExited(e -> btn.setOpacity(1.0));
        return btn;
    }

    private Button createSidebarButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setMinHeight(45);
        btn.setAlignment(Pos.CENTER_LEFT);
        String normal = "-fx-background-color: transparent; -fx-text-fill: #aebed2; -fx-font-family: 'Segoe UI'; -fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 12 15; -fx-background-radius: 10; -fx-cursor: hand;";
        String hover = "-fx-background-color: #263f60; -fx-text-fill: white; -fx-font-family: 'Segoe UI'; -fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 12 15; -fx-background-radius: 10; -fx-cursor: hand; -fx-border-color: #3c5d83; -fx-border-radius: 10;";
        btn.setStyle(normal);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(normal));
        return btn;
    }

    private VBox createConsolePane() {
        VBox box = new VBox(5);
        box.setPadding(new Insets(10, 22, 12, 22));
        box.setStyle("-fx-background-color: #101b2d; -fx-border-color: #253750; -fx-border-width: 1 0 0 0;");

        Label lbl = new Label("SYSTEM ACTIVITY  /  LIVE LOGS");
        lbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 9));
        lbl.setTextFill(Color.web("#8ea3bd"));

        consoleOutput = new TextArea();
        consoleOutput.setEditable(false);
        consoleOutput.setPrefHeight(72);
        consoleOutput.setStyle("-fx-control-inner-background: #0b1422; -fx-text-fill: #b9cbe2; -fx-font-family: 'Consolas'; -fx-font-size: 10px; -fx-background-color: #0b1422; -fx-background-radius: 8;");

        box.getChildren().addAll(lbl, consoleOutput);
        return box;
    }

    @FunctionalInterface
    interface AccountOperation {
        void execute(String accountNumber, double amount);
    }

    private void runAccountOperation(ComboBox<String> cmb, TextField txtAmount, AccountOperation op) {
        String selected = cmb.getValue();
        if (selected == null) {
            log("ERROR: Please select an account first.");
            return;
        }
        try {
            String accNo = selected.split(" ")[0];
            double amount = Double.parseDouble(txtAmount.getText().trim());
            op.execute(accNo, amount);
            txtAmount.clear();
        } catch (NumberFormatException ex) {
            log("ERROR: Please enter a valid numeric amount.");
        }
    }

    private List<Account> getCustomerAccounts(Customer customer) {
        List<Account> accounts = new ArrayList<>();
        for (Account account : CreateAccount.getAccounts().values()) {
            if (account.getCustomer() != null
                    && account.getCustomer().getId() == customer.getId()) {
                accounts.add(account);
            }
        }
        accounts.sort(Comparator.comparing(Account::getAccountNumber));
        return accounts;
    }

    private String captureSystemOut(Runnable task) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));
        try {
            task.run();
        } finally {
            System.setOut(originalOut);
        }
        return baos.toString().trim();
    }

    private void log(String message) {
        if (consoleOutput != null && message != null && !message.isEmpty()) {
            consoleOutput.appendText(message + "\n--------------------------------------------------\n");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private boolean confirmAction(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    public static void main(String[] args) {
        launch(args);
    }
}