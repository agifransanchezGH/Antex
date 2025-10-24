package com.example.antex2;

import android.app.Application;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase de aplicación personalizada que inicializa el estado global.
 * Se encarga de:
 * - Cargar los gastos desde el almacenamiento
 * - Aplicar filtros por fecha según configuración
 * - Inicializar el repositorio de gastos
 *
 * Esta clase se ejecuta una sola vez al inicio de la aplicación, antes que cualquier
 * Activity, y es el punto de entrada ideal para inicializar componentes globales.
 *
 * @author Antex2
 * @version 1.0
 * @see ExpenseRepository
 * @see FileHelper
 */
public class MyApp extends Application {

    /**
     * Inicializa la aplicación cargando y filtrando los gastos según la configuración.
     * 
     * Flujo de inicialización:
     * 1. Carga todos los gastos almacenados desde el archivo
     * 2. Obtiene el límite de días configurado en SharedPreferences
     * 3. Filtra los gastos según el límite de días (si está configurado)
     * 4. Actualiza el repositorio en memoria con los gastos filtrados
     * 
     * Este método se ejecuta automáticamente cuando la aplicación arranca,
     * garantizando que el repositorio esté listo antes de mostrar cualquier UI.
     */
    @Override
    public void onCreate() {
        super.onCreate();

        List<Expense> allExpenses = FileHelper.uploadExpenses(this);
        int daysLimit = getDaysLimitFromPrefs();

        List<Expense> filteredExpenses = filterExpensesByDaysLimit(allExpenses, daysLimit);
        updateRepository(filteredExpenses);
    }

    /**
     * Obtiene el límite de días configurado desde SharedPreferences.
     * 
     * @return El número de días límite si está configurado, -1 si no existe configuración.
     *         Un valor de -1 indica que no hay filtro temporal activo.
     */
    private int getDaysLimitFromPrefs() {
        SharedPreferences prefs = getSharedPreferences("config", MODE_PRIVATE);
        return prefs.getInt("days_limit", -1);
    }

    /**
     * Filtra una lista de gastos manteniendo solo aquellos dentro del límite de días especificado.
     * 
     * @param expenses Lista completa de gastos a filtrar
     * @param daysLimit Número de días hacia atrás desde hoy. Si es <= 0, no se aplica filtro.
     * @return Lista filtrada con gastos cuyo timestamp sea mayor o igual al límite calculado.
     *         Si daysLimit <= 0, retorna la lista original sin cambios.
     * 
     * Ejemplo: Si daysLimit es 30, solo se mantienen gastos de los últimos 30 días.
     */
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

    /**
     * Actualiza el repositorio en memoria con una nueva lista de gastos.
     * 
     * @param expenses Lista de gastos a cargar en el repositorio
     * 
     * Proceso:
     * 1. Limpia completamente el repositorio existente
     * 2. Añade cada gasto de la lista al repositorio
     * 
     * Este método garantiza que el repositorio tenga exactamente los gastos
     * proporcionados, sin duplicados ni datos antiguos.
     */
    private void updateRepository(List<Expense> expenses) {
        ExpenseRepository.clearExpenses();
        for (Expense e : expenses) {
            ExpenseRepository.addExpense(e);
        }
    }
}