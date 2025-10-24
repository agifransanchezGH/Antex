package com.example.antex2;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositorio singleton que maneja la colección de gastos en memoria.
 * Provee métodos para agregar, obtener y limpiar la lista de gastos.
 * Este repositorio mantiene los gastos en memoria durante la ejecución de la app.
 * La persistencia a largo plazo se maneja a través de {@link FileHelper}.
 *
 * @author Antex2
 * @version 1.0
 * @see Expense
 * @see FileHelper
 */
public class ExpenseRepository {
    /** Lista estática que almacena todos los gastos en memoria */
    private static final List<Expense> expenseList = new ArrayList<>();

    public static void addExpense(Expense expense) {
        expenseList.add(expense);
    }

    public static List<Expense> getExpenses() {
        return new ArrayList<>(expenseList); // protección contra modificación externa
    }

    public static void clearExpenses() {
        expenseList.clear();
    }

    public static String getTopCategory() {
        if (expenseList.isEmpty()) return "Sin datos";

        Map<String, Double> totalsByCategory = calculateTotalsByCategory();
        return findCategoryWithMaxTotal(totalsByCategory);
    }

    private static Map<String, Double> calculateTotalsByCategory() {
        Map<String, Double> totals = new HashMap<>();
        for (Expense expense : expenseList) {
            String category = expense.getCategory();
            double updatedTotal = totals.getOrDefault(category, 0.0) + expense.getAmount();
            totals.put(category, updatedTotal);
        }
        return totals;
    }

    private static String findCategoryWithMaxTotal(Map<String, Double> totals) {
        String topCategory = "Sin datos";
        double maxTotal = 0.0;

        for (Map.Entry<String, Double> entry : totals.entrySet()) {
            if (entry.getValue() > maxTotal) {
                maxTotal = entry.getValue();
                topCategory = entry.getKey();
            }
        }
        return topCategory;
    }
}