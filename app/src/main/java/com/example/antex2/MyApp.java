package com.example.antex2;

import android.app.Application;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

public class MyApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        List<Expense> allExpenses = FileHelper.uploadExpenses(this);
        int daysLimit = getDaysLimitFromPrefs();

        List<Expense> filteredExpenses = filterExpensesByDaysLimit(allExpenses, daysLimit);
        updateRepository(filteredExpenses);
    }

    private int getDaysLimitFromPrefs() {
        SharedPreferences prefs = getSharedPreferences("config", MODE_PRIVATE);
        return prefs.getInt("days_limit", -1);
    }

    private List<Expense> filterExpensesByDaysLimit(List<Expense> expenses, int daysLimit) {
        if (daysLimit <= 0) return expenses;

        long cutoff = System.currentTimeMillis() - (daysLimit * 24L * 60 * 60 * 1000);
        List<Expense> filtered = new ArrayList<>();
        for (Expense e : expenses) {
            if (e.getTimestamp() >= cutoff) {
                filtered.add(e);
            }
        }
        return filtered;
    }

    private void updateRepository(List<Expense> expenses) {
        ExpenseRepository.clearExpenses();
        for (Expense e : expenses) {
            ExpenseRepository.addExpense(e);
        }
    }
}