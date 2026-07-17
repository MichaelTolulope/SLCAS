package controller;


import model.LibraryItem;
import model.UserAccount;
import java.util.Queue;

public class BorrowController {
    private final LibraryManager manager = LibraryManager.getInstance();

    public String processBorrow(UserAccount user, String itemId) {
        LibraryItem targetItem = null;
        for (LibraryItem item : manager.getMasterCatalog()) {
            if (item.getId().equals(itemId)) {
                targetItem = item;
                break;
            }
        }

        if (targetItem == null) return "Transaction Refused: Invalid Item ID.";

        if (!targetItem.isBorrowed()) {
            targetItem.setBorrowed(true);
            user.addBorrowLog(targetItem);
            manager.trackAccessInCache(targetItem);
            return "Success: " + targetItem.getTitle() + " has been checked out by " + user.getAccountName() + ".";
        } else {
            // Book is currently unavailable; place user inside the queue waitlist mapping
            Queue<UserAccount> queue = manager.getReservationQueue(itemId);
            if (!queue.contains(user)) {
                queue.add(user);
                return "Item unavailable. " + user.getAccountName() + " added to the reservation waitlist (Position: " + queue.size() + ").";
            }
            return "Notice: User is already inside the waitlist structure for this item.";
        }
    }

    public String processReturn(UserAccount user, String itemId, int daysHeld) {
        LibraryItem targetItem = null;
        for (LibraryItem item : manager.getMasterCatalog()) {
            if (item.getId().equals(itemId)) {
                targetItem = item;
                break;
            }
        }

        if (targetItem == null) return "Transaction Error: Verification Target Missing.";
        if (!targetItem.isBorrowed()) return "Item wasn't borrowed";
        targetItem.setBorrowed(false);

        // Calculate structural penalty assessment values recursively if overdue
        double fine = 0.0;
        if (daysHeld > 14) { // Assuming a standard 14-day loan threshold policy
            fine = calculateOverdueChargeRecursive(daysHeld - 14);
            user.applyPenaltyFine(fine);
        }

        StringBuilder receipt = new StringBuilder("Item returned smoothly.");
        if (fine > 0) receipt.append(" Overdue balance logged: $").append(fine);

        // Process reservation logic queues immediately
        Queue<UserAccount> waitlist = manager.getReservationQueue(itemId);
        if (!waitlist.isEmpty()) {
            UserAccount nextUser = waitlist.poll();
            targetItem.setBorrowed(true);
            nextUser.addBorrowLog(targetItem);
            receipt.append("\nItem immediately transferred to next reserved individual: ").append(nextUser.getAccountName());
        }

        return receipt.toString();
    }

    // --- Mandated Recursive Component: Overdue Charge Computation ---
    public double calculateOverdueChargeRecursive(int overdueDays) {
        if (overdueDays <= 0) return 0.0;
        double flatRatePerDay = 1.50; // Configuration fine value
        return flatRatePerDay + calculateOverdueChargeRecursive(overdueDays - 1);
    }
}
