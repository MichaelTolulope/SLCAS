package controller;

import model.LibraryItem;
import java.util.ArrayList;

public class SearchEngine {

    // 1. Linear Search (Unsorted Fallback strategy)
    public static LibraryItem linearSearchByTitle(ArrayList<LibraryItem> items, String targetTitle) {
        for (LibraryItem item : items) {
            if (item.getTitle().equalsIgnoreCase(targetTitle)) {
                LibraryManager.getInstance().trackAccessInCache(item);
                return item;
            }
        }
        return null;
    }

    // 2. Recursive Binary Search Wrapper (Assumes lists are already sorted via Sorting engine)
    public static LibraryItem binarySearchByTitle(ArrayList<LibraryItem> sortedItems, String targetTitle) {
        int index = recursiveBinarySearch(sortedItems, targetTitle, 0, sortedItems.size() - 1);
        if (index != -1) {
            LibraryItem item = sortedItems.get(index);
            LibraryManager.getInstance().trackAccessInCache(item);
            return item;
        }
        return null;
    }

    private static int recursiveBinarySearch(ArrayList<LibraryItem> list, String key, int low, int high) {
        if (low > high) return -1;

        int mid = low + (high - low) / 2;
        int comparison = key.compareToIgnoreCase(list.get(mid).getTitle());

        if (comparison == 0) return mid;
        if (comparison < 0) return recursiveBinarySearch(list, key, low, mid - 1);
        return recursiveBinarySearch(list, key, mid + 1, high);
    }
}