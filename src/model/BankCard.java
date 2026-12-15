
package model;

import java.time.LocalDateTime;

public class BankCard {

    private String cardId;
    private int customerId;
    private String accountNumber;
    private LocalDateTime issueDate;
    private boolean active;

public BankCard(String cardId, int customerId, String accountNumber) {
    this(cardId, customerId, accountNumber, LocalDateTime.now(), true);
}

public BankCard(String cardId, int customerId, String accountNumber,
                LocalDateTime issueDate, boolean active) {
    this.cardId = cardId;
    this.customerId = customerId;
    this.accountNumber = accountNumber;
    this.issueDate = issueDate;
    this.active = active;
}

    public String getCardId() {
        return cardId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public LocalDateTime getIssueDate() {
        return issueDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
