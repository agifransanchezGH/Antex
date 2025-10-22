package com.example.antex2;


public class Expense {
    private String category;
    private double amount;
    private String description;
    private long timestamp;

    // No-arg constructor required for Gson
    public Expense() {
    }

    public Expense (String category, double amount, String description){
        this.category = category;
        this.amount = amount;
        this.description = description;
        this.timestamp = System.currentTimeMillis();
    }



    public void setAmount(double amount) {
            this.amount = amount;
    }
    public double getAmount() {
        return amount;
    }

    public void setCategory(String category) {
            this.category = category;
    }
    public String getCategory() {
        return category;
    }

    public void setDescription(String description) {
            this.description = description;
    }
    public String getDescription() {
        return description;
    }

    public void setTimestamp(long timestamp) {
            this.timestamp = timestamp;
    }
    public long getTimestamp() {
        return timestamp;
    }


}
