package utils;

import java.util.UUID;

public class IDGenerator {

    /**
     * Generates a unique tracking token prefixed by the type of library asset.
     * E.g., BOOK-8f2b, MAG-4a1c
     */
    public static String generateItemID(String type) {
        String prefix;
        switch (type.toUpperCase()) {
            case "BOOK": prefix = "BOK"; break;
            case "MAGAZINE": prefix = "MAG"; break;
            case "JOURNAL": prefix = "JNL"; break;
            default: prefix = "ITM";
        }
        String shortId = UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        return prefix + "-" + shortId;
    }

    /**
     * Generates a unique tracking token for student/faculty accounts.
     */
    public static String generateUserID() {
        String shortId = UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        return "USR-" + shortId;
    }
}