package utils;

import model.LibraryItem;

public class CustomCache {
    private final LibraryItem[] cacheArray;
    private int activeSize;

    public CustomCache(int capacity) {
        this.cacheArray = new LibraryItem[capacity];
        this.activeSize = 0;
    }

    /**
     * Places an accessed element at index 0, shifting other records backward.
     */
    public void cacheAccess(LibraryItem item) {
        if (item == null) return;

        int existingIndex = -1;
        for (int i = 0; i < activeSize; i++) {
            if (cacheArray[i].getId().equals(item.getId())) {
                existingIndex = i;
                break;
            }
        }

        // If found, shift elements forward up to the item's old position
        if (existingIndex != -1) {
            for (int j = existingIndex; j > 0; j--) {
                cacheArray[j] = cacheArray[j - 1];
            }
        } else {
            // New item scenario: shift everything to make room at index 0
            int shiftLimit = Math.min(cacheArray.length - 1, activeSize);
            for (int j = shiftLimit; j > 0; j--) {
                cacheArray[j] = cacheArray[j - 1];
            }
            if (activeSize < cacheArray.length) {
                activeSize++;
            }
        }
        cacheArray[0] = item;
    }

    public LibraryItem[] getCachedItems() {
        LibraryItem[] currentCache = new LibraryItem[activeSize];
        System.arraycopy(cacheArray, 0, currentCache, 0, activeSize);
        return currentCache;
    }
}
