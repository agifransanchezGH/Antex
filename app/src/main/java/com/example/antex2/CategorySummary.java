package com.example.antex2;

public class CategorySummary {

    private final String category;
    private final double total;

    public CategorySummary(String category, double total) {
        this.category = category;
        this.total = total;
    }

    public String getCategory() {
        return category;
    }

    public double getTotal() {
        return total;
    }

    public String getFormattedTotal() {
        return String.format("$ %.2f", total);
    }
}