package com.example.antex2;

import android.content.Context;

import com.google.gson.reflect.TypeToken;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class FileHelper {

    public static List<Expense> uploadExpenses(Context context) {
        List<Expense> Expenses = new ArrayList<Expense>();
        Gson gson;
        gson = new Gson();

        try (FileInputStream fis = context.openFileInput("expenses.json");
                InputStreamReader isr = new InputStreamReader(fis);
                BufferedReader reader = new BufferedReader(isr)) {

            Type tipoLista = new TypeToken<List<Expense>>() {}.getType();
            Expenses = gson.fromJson(reader, tipoLista);
            if (Expenses == null) {
                Expenses = new ArrayList<>();
            }

        } catch (IOException e) {
            e.printStackTrace(); // si el archivo no existe, devuelve lista vacía
        }

        return Expenses;
    }

    public static void saveExpenses(Context context, List<Expense> expenses) {
        Gson gson = new Gson();
        String json = gson.toJson(expenses);
        try (FileOutputStream fos = context.openFileOutput("expenses.json", Context.MODE_PRIVATE)) {
            fos.write(json.getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}