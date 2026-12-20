package model;

import java.time.LocalDateTime;

public class CardRequest {
    private String requestId;
    private int customerId;
    private String accountNumber;
    private CardStatus status;
    private LocalDateTime requestDate;
    private CardType cardType;

    public CardRequest(int customerId, String accountNumber,
                       CardStatus status, String requestId) {
        this(customerId, accountNumber, status, requestId, LocalDateTime.now(), CardType.DEBIT);
    }

    public CardRequest(int customerId, String accountNumber,
                       CardStatus status, String requestId,
                       LocalDateTime requestDate) {
        this(customerId, accountNumber, status, requestId, requestDate, CardType.DEBIT);
    }

    public CardRequest(int customerId, String accountNumber,
                       CardStatus status, String requestId,
                       CardType cardType) {
        this(customerId, accountNumber, status, requestId, LocalDateTime.now(), cardType);
    }

    public CardRequest(int customerId, String accountNumber,
                       CardStatus status, String requestId,
                       LocalDateTime requestDate, CardType cardType) {
        this.requestId = requestId;
        this.customerId = customerId;
        this.accountNumber = accountNumber;
        this.status = status;
        this.requestDate = requestDate;
        this.cardType = (cardType == null) ? CardType.DEBIT : cardType;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setStatus(CardStatus status) {
        this.status = status;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public CardStatus getStatus() {
        return status;
    }

    public LocalDateTime getRequestDate() {
        return requestDate;
    }

    public CardType getCardType() {
        return cardType;
    }
}