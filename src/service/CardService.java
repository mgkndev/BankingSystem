
package service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import model.Account;
import model.BankCard;
import model.CardRequest;
import model.CardStatus;
import model.Customer;

public class CardService {

    private HashMap<String, CardRequest> requests = new HashMap<>();
    private HashMap<String, BankCard> cards = new HashMap<>();

    
    public CardRequest submitRequest(String accountNumber) {

        Customer customer = AuthService.getCurrentCustomer();

        if (customer == null || AuthService.isAdmin()) {
            return null;
        }

        Account account = CreateAccount.getAccounts().get(accountNumber);

        if (account == null) {
            return null;
        }

        if (account.getCustomer().getId() != customer.getId()) {
            return null;
        }

        for (CardRequest request : requests.values()) {
            if (request.getAccountNumber().equals(accountNumber)
                    && request.getStatus() == CardStatus.PENDING) {
                return null;
            }
        }

        
        for (BankCard card : cards.values()) {
            if (card.getAccountNumber().equals(accountNumber)
                    && card.isActive()) {
                return null;
            }
        }

        String requestId = UUID.randomUUID().toString();

        CardRequest newRequest = new CardRequest(
                customer.getId(),
                accountNumber,
                CardStatus.PENDING,
                requestId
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

        if (request == null ||
                request.getStatus() != CardStatus.PENDING) {
            return false;
        }

        Account account = CreateAccount.getAccounts()
                .get(request.getAccountNumber());

        if (account == null ||
                account.getCustomer().getId() != request.getCustomerId()) {
            return false;
        }

      
        for (BankCard card : cards.values()) {
            if (card.getAccountNumber().equals(request.getAccountNumber())
                    && card.isActive()) {
                return false;
            }
        }

        String cardId = UUID.randomUUID().toString();

        BankCard newCard = new BankCard(
                cardId,
                request.getCustomerId(),
                request.getAccountNumber()
        );

        cards.put(cardId, newCard);

        request.setStatus(CardStatus.APPROVED);

        return true;
    }

  
    public boolean rejectRequest(String requestId) {

        if (!AuthService.isAdmin()) {
            return false;
        }

        CardRequest request = requests.get(requestId);

        if (request == null ||
                request.getStatus() != CardStatus.PENDING) {
            return false;
        }

        request.setStatus(CardStatus.REJECTED);

        return true;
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
