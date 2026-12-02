package com.example.cardvault;

/**
 * Lightweight model representing a card category and the number of saved cards in it.
 * Displayed inside the Categories tab ListView via CategoryAdapter.
 */
public class CategorySummary {
    private final String categoryName;
    private final int cardCount;

    public CategorySummary(String categoryName, int cardCount) {
        this.categoryName = categoryName;
        this.cardCount = cardCount;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public int getCardCount() {
        return cardCount;
    }
}
