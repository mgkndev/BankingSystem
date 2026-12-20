package service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import model.Account;
import model.BankCard;
import model.CardRequest;
import model.CardStatus;
import model.CardType;
import model.CreditCard;
import model.Customer;
import model.Transaction;
import model.TransactionType;

public class CardService {

    private HashMap<String, CardRequest> requests = new HashMap<>();
    private HashMap<String, BankCard> cards = new HashMap<>();

    public CardRequest submitRequest(String accountNumber) {
        return submitRequest(accountNumber, CardType.DEBIT);
    }

    public CardRequest submitRequest(String accountNumber, CardType cardType) {
        Customer customer = AuthService.getCurrentCustomer();

        if (customer == null || AuthService.isAdmin()) {
            return null;
        }

        CardType requestedType = (cardType == null) ? CardType.DEBIT : cardType;

        Account account = CreateAccount.getAccounts().get(accountNumber);

        if (account == null || account.getCustomer().getId() != customer.getId()) {
            return null;
        }

        for (CardRequest request : requests.values()) {
            if (request.getAccountNumber().equals(accountNumber)
                    && request.getStatus() == CardStatus.PENDING
                    && request.getCardType() == requestedType) {
                return null;
            }
        }

        for (BankCard card : cards.values()) {
            if (card.getAccountNumber().equals(accountNumber) && card.isActive()) {
                boolean isCredit = card instanceof CreditCard;
                if ((requestedType == CardType.CREDIT && isCredit)
                        || (requestedType == CardType.DEBIT && !isCredit)) {
                    return null;
                }
            }
        }

        String requestId = UUID.randomUUID().toString();

        CardRequest newRequest = new CardRequest(
                customer.getId(),
                accountNumber,
                CardStatus.PENDING,
                requestId,
                requestedType
        );

        requests.put(requestId, newRequest);

        return newRequest;
    }

    public List<CardRequest> getCustomerRequests() {
        Customer customer = AuthService.getCurrentCustomer();

        if (customer == null || AuthService.isAdmin()) {
            return List.of();
        }

        List<CardRequest> result = new ArrayList<>();

        for (CardRequest request : requests.values()) {
            if (request.getCustomerId() == customer.getId()) {
                result.add(request);
            }
        }

        return result;
    }

    public List<CardRequest> getPendingRequests() {
        if (!AuthService.isAdmin()) {
            return List.of();
        }

        List<CardRequest> result = new ArrayList<>();

        for (CardRequest request : requests.values()) {
            if (request.getStatus() == CardStatus.PENDING) {
                result.add(request);
            }
        }

        return result;
    }

    public boolean approveRequest(String requestId) {
        if (!AuthService.isAdmin()) {
            return false;
        }

        CardRequest request = requests.get(requestId);

        if (request == null || request.getStatus() != CardStatus.PENDING) {
            return false;
        }

        Account account = CreateAccount.getAccounts().get(request.getAccountNumber());

        if (account == null || account.getCustomer().getId() != request.getCustomerId()) {
            return false;
        }

        CardType requestedType = request.getCardType();

        for (BankCard card : cards.values()) {
            if (card.getAccountNumber().equals(request.getAccountNumber()) && card.isActive()) {
                boolean isCredit = card instanceof CreditCard;
                if ((requestedType == CardType.CREDIT && isCredit)
                        || (requestedType == CardType.DEBIT && !isCredit)) {
                    return false;
                }
            }
        }

        String cardId = UUID.randomUUID().toString();
        BankCard newCard;

        if (requestedType == CardType.CREDIT) {
            newCard = new CreditCard(
                    cardId,
                    request.getCustomerId(),
                    request.getAccountNumber()
            );
        } else {
            newCard = new BankCard(
                    cardId,
                    request.getCustomerId(),
                    request.getAccountNumber()
            );
        }

        cards.put(cardId, newCard);
        request.setStatus(CardStatus.APPROVED);

        return true;
    }

    public boolean rejectRequest(String requestId) {
        if (!AuthService.isAdmin()) {
            return false;
        }

        CardRequest request = requests.get(requestId);

        if (request == null || request.getStatus() != CardStatus.PENDING) {
            return false;
        }

        request.setStatus(CardStatus.REJECTED);

        return true;
    }

    public boolean spendWithCreditCard(String cardId, double amount) {
        Customer customer = AuthService.getCurrentCustomer();
        if (customer == null || AuthService.isAdmin()) {
            return false;
        }

        BankCard card = cards.get(cardId);
        if (!(card instanceof CreditCard) || card.getCustomerId() != customer.getId()) {
            return false;
        }

        return ((CreditCard) card).spend(amount);
    }

    public boolean payCreditCardDebt(String cardId, String sourceAccountNumber, double amount) {
        Customer customer = AuthService.getCurrentCustomer();
        if (customer == null || AuthService.isAdmin() || amount <= 0) {
            return false;
        }

        BankCard card = cards.get(cardId);
        if (!(card instanceof CreditCard) || card.getCustomerId() != customer.getId()) {
            return false;
        }

        Account sourceAccount = CreateAccount.getAccounts().get(sourceAccountNumber);
        if (sourceAccount == null || sourceAccount.getCustomer().getId() != customer.getId()) {
            return false;
        }

        CreditCard creditCard = (CreditCard) card;
        if (creditCard.getCurrentDebt() <= 0) {
            return false;
        }

        double payableAmount = Math.min(amount, creditCard.getCurrentDebt());
        if (sourceAccount.getBalance() < payableAmount) {
            return false;
        }

        sourceAccount.setBalance(sourceAccount.getBalance() - payableAmount);
        sourceAccount.getHistory().addTransaction(
                new Transaction(TransactionType.WITHDRAW, payableAmount, sourceAccount.getBalance())
        );

        return creditCard.payDebt(payableAmount);
    }

    public List<BankCard> getCustomerCards() {
        Customer customer = AuthService.getCurrentCustomer();

        if (customer == null || AuthService.isAdmin()) {
            return List.of();
        }

        List<BankCard> result = new ArrayList<>();

        for (BankCard card : cards.values()) {
            if (card.getCustomerId() == customer.getId()) {
                result.add(card);
            }
        }

        return result;
    }

    public List<CardRequest> getAllRequestsForPersistence() {
        return new ArrayList<>(requests.values());
    }

    public List<BankCard> getAllCardsForPersistence() {
        return new ArrayList<>(cards.values());
    }

    public void loadRequest(CardRequest request) {
        requests.put(request.getRequestId(), request);
    }

    public void loadCard(BankCard card) {
        cards.put(card.getCardId(), card);
    }
}