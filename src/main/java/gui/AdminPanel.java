package gui;

import controller.LibraryManager;
import model.*;
import utils.FileHandler;
import utils.IDGenerator;
import javax.swing.*;
import java.awt.*;
import java.io.File;

public class AdminPanel extends JPanel {
    private final JTextField txtTitle, txtAuthor, txtYear;
    private final JComboBox<String> typeCombo;
    private final LibraryManager manager = LibraryManager.getInstance();

    public AdminPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formGrid = new JPanel(new GridLayout(5, 2, 5, 5));
        formGrid.setBorder(BorderFactory.createTitledBorder("Catalog Registry Matrix"));

        formGrid.add(new JLabel("Asset Category:"));
        typeCombo = new JComboBox<>(new String[]{"Book", "Magazine", "Journal"});
        formGrid.add(typeCombo);

        formGrid.add(new JLabel("Title:"));
        txtTitle = new JTextField();
        formGrid.add(txtTitle);

        formGrid.add(new JLabel("Author/Issuer:"));
        txtAuthor = new JTextField();
        formGrid.add(txtAuthor);

        formGrid.add(new JLabel("Publication Year:"));
        txtYear = new JTextField();
        formGrid.add(txtYear);

        JButton btnAdd = new JButton("Register Asset");
        JButton btnUndo = new JButton("Undo Operation (Stack)");
        formGrid.add(btnAdd);
        formGrid.add(btnUndo);
        add(formGrid, BorderLayout.NORTH);

        JPanel ioPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSave = new JButton("Commit Data to Disk");
        JButton btnLoad = new JButton("Reload From File");
        ioPanel.add(btnLoad);
        ioPanel.add(btnSave);
        add(ioPanel, BorderLayout.SOUTH);

        // --- Core Interactions with Visual Verification Dialogs ---

        btnAdd.addActionListener(e -> createItemRecord());

        btnUndo.addActionListener(e -> {
            if (manager.executeUndo()) {
                JOptionPane.showMessageDialog(this, "Last action undone successfully.", "State Restored", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Undo history is empty.", "History Empty", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnSave.addActionListener(e -> {
            try {
                FileHandler.saveDatabase(manager.getMasterCatalog());
                File pathCheck = new File("library_database.txt");

                // Show a dialog with the exact file location so you can confirm it wrote
                JOptionPane.showMessageDialog(this,
                        "Database Saved!\nTotal Items: " + manager.getMasterCatalog().size() +
                                "\n\nLook for the file exactly here:\n" + pathCheck.getAbsolutePath(),
                        "Persistence Verification",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Save Failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnLoad.addActionListener(e -> {
            try {
                java.util.ArrayList<LibraryItem> loaded = FileHandler.loadDatabase();
                manager.getMasterCatalog().clear();
                manager.getMasterCatalog().addAll(loaded);

                JOptionPane.showMessageDialog(this,
                        "Database Restored!\nLoaded " + loaded.size() + " items into memory.\n" +
                                "Go to the 'Catalog' tab and click 'Refresh Table' to view them.",
                        "Load Verification",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Load Failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void createItemRecord() {
        String title = txtTitle.getText().trim();
        String author = txtAuthor.getText().trim();
        String selectedType = (String) typeCombo.getSelectedItem();
        int year;

        if (title.isEmpty() || author.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Metadata inputs cannot be empty.", "Validation Alert", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            year = Integer.parseInt(txtYear.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Year must be a numeric integer.", "Format Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String targetId = IDGenerator.generateItemID(selectedType);
        LibraryItem newItem;

        switch (selectedType) {
            case "Magazine": newItem = new Magazine(targetId, title, author, year); break;
            case "Journal":  newItem = new Journal(targetId, title, author, year); break;
            default:         newItem = new Book(targetId, title, author, year);
        }

        manager.registerNewItem(newItem);

        // Clear text fields so you know it went through
        txtTitle.setText("");
        txtAuthor.setText("");
        txtYear.setText("");

        JOptionPane.showMessageDialog(this, "Added to internal memory!\nID: " + targetId + "\nRemember to click 'Commit Data to Disk' to save permanently.");
    }
}