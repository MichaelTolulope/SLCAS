package model;

public class Book extends LibraryItem {

    public Book(String id, String title, String author, int year, boolean isBorrowed) {
        super(id, title, author, year, isBorrowed);
    }

    public Book(String id, String title, String author, int year) {
        super(id, title, author, year, false);
    }

    @Override
    public String getItemType() {
        return "Book";
    }
}
