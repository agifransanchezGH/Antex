package com.example.antex2;

public class CategorySummary {

    private String category;
    private double total;

    public CategorySummary(String category, double total){
        this.category = category;
        this.total = total;
    }

    public String getCategory() {
        return this.category;
    }

    public double getTotal() {
        return this.total;
    }
}
