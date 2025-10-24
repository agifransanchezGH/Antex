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

/**
 * Utilidad para manejar la persistencia de datos de gastos.
 * Esta clase proporciona métodos para guardar y cargar gastos desde el almacenamiento interno
 * usando serialización JSON con la biblioteca Gson.
 *
 * Los datos se guardan en un archivo 'expenses.json' en el almacenamiento interno de la app.
 * Si el archivo no existe al cargar, se devuelve una lista vacía.
 *
 * @author Antex2
 * @version 1.0
 * @see Expense
 * @see ExpenseRepository
 */
public class FileHelper {

    /**
     * Carga la lista de gastos desde el archivo expenses.json.
     * Si el archivo no existe o está vacío, devuelve una lista vacía.
     * Usa Gson para deserializar el JSON a objetos Expense.
     *
     * @param context El contexto de Android para acceder al almacenamiento
     * @return Lista de gastos cargados del archivo, o lista vacía si no hay datos
     */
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

    /**
     * Guarda la lista de gastos en el archivo expenses.json.
     * Serializa los objetos Expense a JSON usando Gson y los guarda en el almacenamiento interno.
     * Si el archivo ya existe, lo sobrescribe.
     *
     * @param context El contexto de Android para acceder al almacenamiento
     * @param expenses Lista de gastos a guardar
     */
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