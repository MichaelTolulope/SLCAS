package model;

public class Journal extends LibraryItem{
    public Journal(String id, String title, String author, int year, boolean isBorrowed) {
        super(id, title, author, year, isBorrowed);
    }

    public Journal(String id, String title, String author, int year) {
        super(id, title, author, year, false);
    }

    @Override
    public String getItemType() {
        return "Journal";
    }
}
