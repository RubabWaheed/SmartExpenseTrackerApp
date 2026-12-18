package com.student.smartexpense.logic;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Rule-based category guess from the expense title. */
public final class CategorySuggester {
    public static final String[] CATEGORIES = {
            "Food", "Transport", "Shopping", "Bills", "Health",
            "Education", "Entertainment", "Other"};

    private static final Map<String, List<String>> KEYWORDS = new LinkedHashMap<>();

    static {
        put("Food", "food", "lunch", "dinner", "breakfast", "biryani", "pizza", "burger",
                "tea", "chai", "coffee", "grocery", "groceries", "restaurant", "canteen");
        put("Transport", "bus", "taxi", "uber", "careem", "indrive", "fuel", "petrol",
                "rickshaw", "metro", "train", "parking", "fare");
        put("Shopping", "clothes", "shoes", "shirt", "mall", "daraz", "shopping");
        put("Bills", "bill", "electricity", "gas", "water", "internet", "wifi", "rent",
                "recharge", "easyload");
        put("Health", "doctor", "medicine", "pharmacy", "hospital", "clinic", "gym");
        put("Education", "book", "books", "fee", "fees", "course", "tuition", "stationery",
                "photocopy", "university");
        put("Entertainment", "movie", "cinema", "game", "netflix", "spotify", "party");
    }

    private CategorySuggester() { }

    private static void put(String category, String... words) {
        KEYWORDS.put(category, Arrays.asList(words));
    }

    /** Returns null when no keyword matches. */
    public static String suggest(String title) {
        if (title == null) return null;
        for (String word : title.toLowerCase(Locale.ROOT).split("[^a-z]+")) {
            for (Map.Entry<String, List<String>> entry : KEYWORDS.entrySet()) {
                if (entry.getValue().contains(word)) return entry.getKey();
            }
        }
        return null;
    }
}
