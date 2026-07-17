package model;

import java.util.ArrayList;

public class UserAccount {
    private String userId;
    private String accountName;
    private String email;
    private double outstandingFine;
    private final ArrayList<LibraryItem> borrowedItemsHistory;

    public UserAccount(String userId, String accountName, String email) {
        this.userId = userId;
        this.accountName = accountName;
        this.email = email;
        this.outstandingFine = 0.0;
        this.borrowedItemsHistory = new ArrayList<>();
    }

    // --- Core Business Log Methods ---

    /**
     * Records a newly borrowed library item into the user's active history tracker.
     */
    public void addBorrowLog(LibraryItem item) {
        if (!borrowedItemsHistory.contains(item)) {
            this.borrowedItemsHistory.add(item);
        }
    }

    /**
     * Removes an item from the user's active history collection upon successful return.
     */
    public void removeBorrowLog(LibraryItem item) {
        this.borrowedItemsHistory.remove(item);
    }

    /**
     * Applies an administrative fine directly to the user's registry balance.
     */
    public void applyPenaltyFine(double fineAmount) {
        if (fineAmount > 0) {
            this.outstandingFine += fineAmount;
        }
    }

    /**
     * Deducts a clear payment configuration from the user's account fine metrics.
     */
    public void payFine(double paymentAmount) {
        if (paymentAmount > 0) {
            this.outstandingFine = Math.max(0.0, this.outstandingFine - paymentAmount);
        }
    }

    // --- Standard Getters & Setters ---

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public double getOutstandingFine() {
        return outstandingFine;
    }

    public ArrayList<LibraryItem> getBorrowedItemsHistory() {
        return borrowedItemsHistory;
    }

    @Override
    public String toString() {
        return "UserAccount{" +
                "ID='" + userId + '\'' +
                ", Name='" + accountName + '\'' +
                ", Active Loans=" + borrowedItemsHistory.size() +
                ", Outstanding Fine=$" + outstandingFine +
                '}';
    }
}
