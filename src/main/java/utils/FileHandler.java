package utils;

import model.Book;
import model.Journal;
import model.LibraryItem;
import model.Magazine;
import java.io.*;
import java.util.ArrayList;

public class FileHandler {
    private static final String FILE_PATH = "library_database.txt";
    private static final String DELIMITER = ",";

    /**
     * Saves the current application catalog state directly to a flat-text database.
     */
    public static void saveDatabase(ArrayList<LibraryItem> items) {
        File file = new File(FILE_PATH);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (LibraryItem item : items) {
                String line = item.getItemType() + DELIMITER +
                        item.getId() + DELIMITER +
                        item.getTitle() + DELIMITER +
                        item.getAuthor() + DELIMITER +
                        item.getYear() + DELIMITER +
                        item.isBorrowed();
                writer.write(line);
                writer.newLine();
            }

            // CRITICAL: Force the stream to write everything out immediately
            writer.flush();

            // This will print the EXACT absolute path to your console panel
            System.out.println("====== DATA PERSISTENCE SUCCESS ======");
            System.out.println("Saved " + items.size() + " items successfully.");
            System.out.println("File absolute location: " + file.getAbsolutePath());
            System.out.println("======================================");

        } catch (IOException e) {
            System.err.println("Persistence Error: Failed to write system files: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Loads saved records into memory from text files upon runtime initializations.
     */
    public static ArrayList<LibraryItem> loadDatabase() {
        ArrayList<LibraryItem> loadedItems = new ArrayList<>();
        File file = new File(FILE_PATH);

        System.out.println("Attempting to load data from: " + file.getAbsolutePath());

        if (!file.exists()) {
            System.out.println("Notice: No database file found at location. Starting with a blank canvas.");
            return loadedItems;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] tokens = line.split(DELIMITER);
                if (tokens.length < 6) continue;

                String type = tokens[0];
                String id = tokens[1];
                String title = tokens[2];
                String author = tokens[3];
                int year = Integer.parseInt(tokens[4]);
                boolean isBorrowed = Boolean.parseBoolean(tokens[5]);

                LibraryItem item;
                switch (type.toUpperCase()) {
                    case "BOOK":     item = new Book(id, title, author, year); break;
                    case "MAGAZINE": item = new Magazine(id, title, author, year); break;
                    case "JOURNAL":  item = new Journal(id, title, author, year); break;
                    default:         continue;
                }
                item.setBorrowed(isBorrowed);
                loadedItems.add(item);
            }
            System.out.println("Successfully restored " + loadedItems.size() + " items into memory.");
        } catch (IOException | NumberFormatException e) {
            System.err.println("File Engine Recovery Fault: Data could not be mapped: " + e.getMessage());
            e.printStackTrace();
        }
        return loadedItems;
    }
}