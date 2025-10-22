package com.example.antex2;




import static android.provider.Settings.System.getString;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExpenseRepository {

    private static List<Expense> expenseList = new ArrayList<Expense>();

    public static void  addExpense(Expense expense) {
        expenseList.add(expense);
    }

    public static List<Expense> getExpenses(){
        return expenseList;
    }

    public static void clearExpenses(){
        expenseList.clear();
    }

    public static String getTopCategory(){
        Map<String, Double>  accumulated = new HashMap<String, Double>();

        for (Expense expense : expenseList) {
            String category = expense.getCategory();
            double amount = accumulated.getOrDefault(category, 0.0);
            accumulated.put(category, amount + expense.getAmount());
        }

        String topCategory = "Sin datos";
        Double max = 0.0;

        for (Map.Entry<String, Double> entry : accumulated.entrySet()) {
            if (entry.getValue() > max) {
                max = entry.getValue();
                topCategory = entry.getKey();
            }
        }
        return topCategory;
    }

}