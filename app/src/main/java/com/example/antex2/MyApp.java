package com.example.antex2;

import android.app.Application;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

public class MyApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Cargar gastos desde archivo
        List<Expense> expenses = FileHelper.uploadExpenses(this);

        // Leer límite de días desde SharedPreferences
        SharedPreferences prefs = getSharedPreferences("config", MODE_PRIVATE);
        int daysLimit = prefs.getInt("days_limit", -1); // -1 si no está definido

        List<Expense> filtrados = new ArrayList<>();
        if (daysLimit > 0) {
            long cutoff = System.currentTimeMillis() - (daysLimit * 24 * 60 * 60 * 1000L);
            for (Expense e : expenses) {
                if (e.getTimestamp() >= cutoff) {
                    filtrados.add(e);
                }
            }
        } else {
            filtrados = expenses; // sin filtro
        }

        // Guardar en el repositorio
        ExpenseRepository.clearExpenses();
        for (Expense e : filtrados) {
            ExpenseRepository.addExpense(e);
        }
    }
}
