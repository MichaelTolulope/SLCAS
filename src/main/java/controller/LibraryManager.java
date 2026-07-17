package controller;

import model.LibraryItem;
import model.UserAccount;
import utils.UndoAction;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Stack;

public class LibraryManager {
    private static LibraryManager instance;

    // Core data structures required by spec
    private final ArrayList<LibraryItem> masterCatalog = new ArrayList<>();
    private final Stack<UndoAction> adminUndoStack = new Stack<>();
    private final Map<String, Queue<UserAccount>> reservationQueues = new HashMap<>();
    private final LibraryItem[] mostFrequentlyAccessedCache = new LibraryItem[5];
    private int cacheCount = 0;

    private LibraryManager() {}

    public static synchronized LibraryManager getInstance() {
        if (instance == null) {
            instance = new LibraryManager();
        }
        return instance;
    }

    public ArrayList<LibraryItem> getMasterCatalog() {
        return masterCatalog;
    }

    // --- Admin Operations & Stack Management ---
    public void registerNewItem(LibraryItem item) {
        masterCatalog.add(item);
        // Push onto undo stack
        adminUndoStack.push(new UndoAction(UndoAction.ActionType.ADD, item));
    }

    public void deleteItem(LibraryItem item) {
        if (masterCatalog.remove(item)) {
            adminUndoStack.push(new UndoAction(UndoAction.ActionType.DELETE, item));
        }
    }

    public boolean executeUndo() {
        if (adminUndoStack.isEmpty()) return false;

        UndoAction lastAction = adminUndoStack.pop();
        if (lastAction.getType() == UndoAction.ActionType.ADD) {
            masterCatalog.remove(lastAction.getItem());
        } else if (lastAction.getType() == UndoAction.ActionType.DELETE) {
            masterCatalog.add(lastAction.getItem());
        }
        return true;
    }

    // --- Fixed-Size Cache Management (Array) ---
    public void trackAccessInCache(LibraryItem item) {
        // Simple MRU shifting implementation within fixed-size array boundaries
        for (int i = 0; i < cacheCount; i++) {
            if (mostFrequentlyAccessedCache[i].getId().equals(item.getId())) {
                // Shift elements forward to move current item to index 0
                for (int j = i; j > 0; j--) {
                    mostFrequentlyAccessedCache[j] = mostFrequentlyAccessedCache[j - 1];
                }
                mostFrequentlyAccessedCache[0] = item;
                return;
            }
        }

        // Element not found in cache; insert at head
        int insertionLimit = Math.min(mostFrequentlyAccessedCache.length - 1, cacheCount);
        for (int i = insertionLimit; i > 0; i--) {
            mostFrequentlyAccessedCache[i] = mostFrequentlyAccessedCache[i - 1];
        }
        mostFrequentlyAccessedCache[0] = item;
        if (cacheCount < mostFrequentlyAccessedCache.length) cacheCount++;
    }

    // --- Reservation Queue Accessors ---
    public Queue<UserAccount> getReservationQueue(String itemId) {
        return reservationQueues.computeIfAbsent(itemId, k -> new LinkedList<>());
    }

    // --- Mandated Recursive Feature: Count resource types recursively ---
    public int countItemsByCategoryRecursive(int index, String targetType) {
        if (index >= masterCatalog.size()) return 0;
        int match = masterCatalog.get(index).getItemType().equalsIgnoreCase(targetType) ? 1 : 0;
        return match + countItemsByCategoryRecursive(index + 1, targetType);
    }
}