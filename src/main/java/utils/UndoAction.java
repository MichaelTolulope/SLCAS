package utils;

import model.LibraryItem;

public class UndoAction {
    public enum ActionType { DELETE, ADD }
    private ActionType type;
    private LibraryItem item;

    public UndoAction(ActionType type, LibraryItem item) {
        this.type = type;
        this.item = item;
    }

    public ActionType getType() {
        return type;
    }

    public void setType(ActionType type) {
        this.type = type;
    }

    public LibraryItem getItem() {
        return item;
    }

    public void setItem(LibraryItem item) {
        this.item = item;
    }
}
// In LibraryManager: Stack<UndoAction> adminUndoStack = new Stack<>();