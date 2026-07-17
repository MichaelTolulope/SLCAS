package gui;

import controller.LibraryManager;
import controller.SearchEngine;
import controller.SortingEngine;
import model.LibraryItem;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;

public class SearchSortPanel extends JPanel {
    private final JTextField txtSearch;
    private final JComboBox<String> sortSelector, algoSelector;
    private final JTextArea txtResults;
    private final LibraryManager manager = LibraryManager.getInstance();

    public SearchSortPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.setBorder(BorderFactory.createTitledBorder("Algorithmic Lookups"));
        txtSearch = new JTextField(15);
        JButton btnSearch = new JButton("Run Recursive Match");
        searchBar.add(new JLabel("Title Query:"));
        searchBar.add(txtSearch);
        searchBar.add(btnSearch);
        add(searchBar);

        JPanel sortBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sortBar.setBorder(BorderFactory.createTitledBorder("Sequence Transformation Sorting"));
        sortSelector = new JComboBox<>(new String[]{"Title", "Year"});
        algoSelector = new JComboBox<>(new String[]{"Selection Sort", "Merge Sort"});
        JButton btnSort = new JButton("Rearrange Array Data");
        sortBar.add(new JLabel("Target Attribute:"));
        sortBar.add(sortSelector);
        sortBar.add(new JLabel("Engine Routine:"));
        sortBar.add(algoSelector);
        sortBar.add(btnSort);
        add(sortBar);

        txtResults = new JTextArea(12, 40);
        txtResults.setEditable(false);
        add(new JScrollPane(txtResults));

        // Connect Interactive Action Handlers
        btnSearch.addActionListener(e -> executeLookupRoutine());
        btnSort.addActionListener(e -> executeSortRoutine());
    }

    private void executeLookupRoutine() {
        String query = txtSearch.getText().trim();
        ArrayList<LibraryItem> data = manager.getMasterCatalog();

        // Sorting sequence before running binary search routines
        SortingEngine.mergeSort(data, Comparator.comparing(LibraryItem::getTitle, String.CASE_INSENSITIVE_ORDER));

        LibraryItem matchedItem = SearchEngine.binarySearchByTitle(data, query);
        if (matchedItem != null) {
            txtResults.setText("Match Found!\nID: " + matchedItem.getId() + "\nTitle: " + matchedItem.getTitle());
        } else {
            txtResults.setText("No item matching that description was found in the database catalog.");
        }
    }

    private void executeSortRoutine() {
        ArrayList<LibraryItem> data = manager.getMasterCatalog();
        String criterion = (String) sortSelector.getSelectedItem();
        String engineType = (String) algoSelector.getSelectedItem();

        Comparator<LibraryItem> comp = criterion.equals("Title") ?
                Comparator.comparing(LibraryItem::getTitle, String.CASE_INSENSITIVE_ORDER) :
                Comparator.comparingInt(LibraryItem::getYear);

        if (engineType.equals("Selection Sort")) {
            SortingEngine.selectionSort(data, comp);
        } else {
            SortingEngine.mergeSort(data, comp);
        }

        StringBuilder outputLog = new StringBuilder("Collection rearranged via " + engineType + " by " + criterion + ":\n");
        for (LibraryItem item : data) {
            outputLog.append(item.getId()).append(" - ").append(item.getTitle()).append(" (").append(item.getYear()).append(")\n");
        }
        txtResults.setText(outputLog.toString());
    }
}