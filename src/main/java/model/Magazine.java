package model;

public class Magazine extends LibraryItem{
    public Magazine(String id, String title, String author, int year, boolean isBorrowed) {
        super(id, title, author, year, isBorrowed);
    }

    public Magazine(String id, String title, String author, int year) {
        super(id, title, author, year, false);
    }

    @Override
    public String getItemType() {
        return "Magazine";
    }
}
