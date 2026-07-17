package controller;


import model.LibraryItem;
import java.util.ArrayList;
import java.util.Comparator;

public class SortingEngine {

    // Custom Implementation of Selection Sort
    public static void selectionSort(ArrayList<LibraryItem> list, Comparator<LibraryItem> comp) {
        int n = list.size();
        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < n; j++) {
                if (comp.compare(list.get(j), list.get(minIdx)) < 0) {
                    minIdx = j;
                }
            }
            LibraryItem temp = list.get(minIdx);
            list.set(minIdx, list.get(i));
            list.set(i, temp);
        }
    }

    // Custom Implementation of Merge Sort
    public static void mergeSort(ArrayList<LibraryItem> list, Comparator<LibraryItem> comp) {
        if (list.size() < 2) return;
        int mid = list.size() / 2;

        ArrayList<LibraryItem> left = new ArrayList<>(list.subList(0, mid));
        ArrayList<LibraryItem> right = new ArrayList<>(list.subList(mid, list.size()));

        mergeSort(left, comp);
        mergeSort(right, comp);
        merge(list, left, right, comp);
    }

    private static void merge(ArrayList<LibraryItem> list, ArrayList<LibraryItem> left,
                              ArrayList<LibraryItem> right, Comparator<LibraryItem> comp) {
        int i = 0, j = 0, k = 0;
        while (i < left.size() && j < right.size()) {
            if (comp.compare(left.get(i), right.get(j)) <= 0) {
                list.set(k++, left.get(i++));
            } else {
                list.set(k++, right.get(j++));
            }
        }
        while (i < left.size()) list.set(k++, left.get(i++));
        while (j < right.size()) list.set(k++, right.get(j++));
    }
}
