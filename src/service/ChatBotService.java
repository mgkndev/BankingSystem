package service;

import java.util.List;
import java.util.Locale;

import model.Account;
import model.BankCard;
import model.CreditCard;
import model.Customer;
import model.SavingsAccount;
import model.Urgency;

public class ChatBotService {

    public static class BotResponse {
        private final String reply;
        private final boolean escalated;
        private final Urgency urgency;

        public BotResponse(String reply, boolean escalated, Urgency urgency) {
            this.reply = reply;
            this.escalated = escalated;
            this.urgency = urgency;
        }

        public String getReply() {
            return reply;
        }

        public boolean isEscalated() {
            return escalated;
        }

        public Urgency getUrgency() {
            return urgency;
        }
    }

    public BotResponse processMessage(Customer customer, String message,
                                      BankService bankService, CardService cardService) {
        if (message == null || message.trim().isEmpty()) {
            return new BotResponse("Please type a question so I can help you.", false, null);
        }

        String text = message.trim().toLowerCase(Locale.ROOT);

        if (containsAny(text, "stolen", "fraud", "scam", "lost card", "hacked", "çalıntı", "kayıp kart", "dolandır")) {
            bankService.addServiceRequest(customer, "[CHATBOT ESCALATION] " + message.trim(), Urgency.HIGH);
            return new BotResponse(
                    "I have flagged this as URGENT and escalated your request to Admin support (Priority: HIGH). Our team will review it immediately.",
                    true, Urgency.HIGH
            );
        }

        if (containsAny(text, "agent", "human", "support", "problem", "error", "help", "canlı destek", "sorun", "hata")) {
            bankService.addServiceRequest(customer, "[CHATBOT ESCALATION] " + message.trim(), Urgency.MEDIUM);
            return new BotResponse(
                    "I have forwarded your message to our support queue (Priority: MEDIUM). An administrator will respond shortly.",
                    true, Urgency.MEDIUM
            );
        }

        if (containsAny(text, "feedback", "suggestion", "address", "öneri", "adres", "güncelle")) {
            bankService.addServiceRequest(customer, "[CHATBOT - LOW] " + message.trim(), Urgency.LOW);
            return new BotResponse(
                    "Thank you! I have logged your note/request for our team (Priority: LOW). We will review it soon.",
                    true, Urgency.LOW
            );
        }

        if (containsAny(text, "hello", "hi", "hey", "merhaba", "selam")) {
            return new BotResponse(
                    "Hello " + customer.getName() + "! I am the CoreBank Assistant. You can ask me about your balance, cards, credit debt, interest rates, or report an urgent issue.",
                    false, null
            );
        }

        if (containsAny(text, "balance", "money", "account", "bakiye", "hesap")) {
            StringBuilder sb = new StringBuilder("Here are your active accounts:\n");
            int count = 0;
            for (Account acc : CreateAccount.getAccounts().values()) {
                if (acc.getCustomer() != null && acc.getCustomer().getId() == customer.getId()) {
                    sb.append(String.format("- %s (%s): ₺%,.2f\n",
                            acc.getAccountNumber(), acc.getAccountType(), acc.getBalance()));
                    count++;
                }
            }
            if (count == 0) {
                return new BotResponse("You do not have any open accounts yet. You can open one from the 'My Accounts' menu.", false, null);
            }
            return new BotResponse(sb.toString().trim(), false, null);
        }

        if (containsAny(text, "debt", "credit", "limit", "borç", "kredi")) {
            List<BankCard> myCards = cardService.getCustomerCards();
            StringBuilder sb = new StringBuilder("Your Credit Card summary:\n");
            int count = 0;
            for (BankCard card : myCards) {
                if (card instanceof CreditCard) {
                    CreditCard cc = (CreditCard) card;
                    sb.append(String.format("- Card linked to %s | Limit: ₺%,.2f | Debt: ₺%,.2f | Available: ₺%,.2f\n",
                            cc.getAccountNumber(), cc.getCreditLimit(), cc.getCurrentDebt(), cc.getAvailableLimit()));
                    count++;
                }
            }
            if (count == 0) {
                return new BotResponse("You do not have an active Credit Card yet. You can request one from 'My Cards'.", false, null);
            }
            return new BotResponse(sb.toString().trim(), false, null);
        }

        if (containsAny(text, "card", "debit", "kart")) {
            List<BankCard> myCards = cardService.getCustomerCards();
            if (myCards.isEmpty()) {
                return new BotResponse("You do not have any active cards yet. You can apply in the 'My Cards' tab.", false, null);
            }
            return new BotResponse("You currently have " + myCards.size() + " active card(s). Manage them from the 'My Cards' tab.", false, null);
        }

        if (containsAny(text, "interest", "rate", "savings", "faiz")) {
            for (Account acc : CreateAccount.getAccounts().values()) {
                if (acc.getCustomer() != null && acc.getCustomer().getId() == customer.getId()
                        && acc instanceof SavingsAccount) {
                    double rate = ((SavingsAccount) acc).getInterestRate();
                    return new BotResponse("Your Savings Account (" + acc.getAccountNumber() + ") currently has an annual interest rate of " + rate + "%.", false, null);
                }
            }
            return new BotResponse("CoreBank's default annual interest rate for new Savings Accounts is 5.0%.", false, null);
        }


        if (containsAny(text, "exchange", "usd", "dollar", "döviz", "dolar", "kur")) {
            return new BotResponse("You can check live bank buy/sell rates for USD, EUR, GBP, and Gold in the 'Market Rates' tab.", false, null);
        }

        if (containsAny(text, "appreciate", "thank", "thanks", "teşekkürler", "eyvallah")) {
            return new BotResponse("Not a problem 👍", false, null);
        }

        return new BotResponse(
                "I'm sorry to hear that 😔 \n(Jokes aside I'm not sure how to answer that yet. Try asking about 'balance', 'credit debt', 'cards', 'interest', or type 'agent' to escalate your question to Admin support.)",
                false, null
        );
    }

    private boolean containsAny(String input, String... keywords) {
        for (String keyword : keywords) {
            if (input.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}