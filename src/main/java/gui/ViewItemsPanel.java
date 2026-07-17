package gui;

import controller.LibraryManager;
import model.LibraryItem;
import utils.FileHandler;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class ViewItemsPanel extends JPanel {
    private final JTable itemTable;
    private final DefaultTableModel tableModel;
    private final JComboBox<String> filterTypeCombo;
    private final LibraryManager manager = LibraryManager.getInstance();

    public ViewItemsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Control Panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        topPanel.add(new JLabel("Filter Asset Type:"));
        filterTypeCombo = new JComboBox<>(new String[]{"All", "Book", "Magazine", "Journal"});
        topPanel.add(filterTypeCombo);

        JButton btnRefresh = new JButton("Refresh View");
        JButton btnLoadFromFile = new JButton("Load from Disk");

        // Style the load button slightly differently to make it stand out as an I/O action
        btnLoadFromFile.setBackground(new Color(230, 242, 255));

        topPanel.add(btnRefresh);
        topPanel.add(btnLoadFromFile);
        add(topPanel, BorderLayout.NORTH);

        // Table Setup
        String[] columns = {"Item ID", "Title", "Author/Publisher", "Year", "Type", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Keep the catalog table read-only
            }
        };

        itemTable = new JTable(tableModel);
        add(new JScrollPane(itemTable), BorderLayout.CENTER);

        // --- Event Listeners ---

        // Filter changes update the view immediately
        filterTypeCombo.addActionListener(e -> populateTableData());

        // Regular refresh button simply re-reads what's currently in memory
        btnRefresh.addActionListener(e -> populateTableData());

        // CRITICAL FIX: Load from file directly into memory, then rebuild the table rows
        btnLoadFromFile.addActionListener(e -> {
            try {
                // 1. Read the text file records
                ArrayList<LibraryItem> loadedItems = FileHandler.loadDatabase();

                // 2. Clear out the manager's old memory collection and add the fresh items
                manager.getMasterCatalog().clear();
                manager.getMasterCatalog().addAll(loadedItems);

                // 3. Re-render the visual JTable UI rows
                populateTableData();

                JOptionPane.showMessageDialog(this,
                        "Catalog fully synchronized with storage!\nLoaded " + loadedItems.size() + " items safely.",
                        "Sync Success",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Failed to read catalog file: " + ex.getMessage(),
                        "I/O Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        // Initial load layout upon panel startup
        populateTableData();
    }

    /**
     * Loops through the LibraryManager master list and renders matching types into the JTable UI.
     */
    public void populateTableData() {
        tableModel.setRowCount(0); // Clear current rows
        String filter = (String) filterTypeCombo.getSelectedItem();
        ArrayList<LibraryItem> catalog = manager.getMasterCatalog();

        for (LibraryItem item : catalog) {
            if (filter.equals("All") || item.getItemType().equalsIgnoreCase(filter)) {
                tableModel.addRow(new Object[]{
                        item.getId(),
                        item.getTitle(),
                        item.getAuthor(),
                        item.getYear(),
                        item.getItemType(),
                        item.isBorrowed() ? "Borrowed" : "Available"
                });
            }
        }
    }
}