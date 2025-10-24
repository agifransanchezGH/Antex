package com.example.antex2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity para gestionar la configuración de la aplicación.
 * Permite:
 * - Establecer un límite de días para filtrar gastos antiguos
 * - Eliminar todos los gastos almacenados
 * - Volver a la pantalla principal
 *
 * @author Antex2
 * @version 1.0
 * @see ExpenseRepository
 * @see FileHelper
 */
public class SettingsActivity extends AppCompatActivity {

    /** Selector para el límite de días */
    private Spinner spDaysLimit;
    /** Botones para aplicar límite y limpiar datos */
    private Button btnApplyLimit, btnClearAll;
    /** Botón para volver a la pantalla principal */
    private ImageButton btnBack;

    /**
     * Inicializa la actividad de configuración.
     * Establece el layout, inicializa las vistas y configura los componentes.
     *
     * @param savedInstanceState Estado guardado de la instancia anterior, si existe
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        inicializarVistas();
        configurarSpinner();
        configurarBotones();
    }

    /**
     * Vincula las vistas del layout con las variables de la clase.
     * Busca y asigna referencias a los componentes UI mediante findViewById.
     */
    private void inicializarVistas() {
        spDaysLimit = findViewById(R.id.sp_days_limit);
        btnApplyLimit = findViewById(R.id.btn_apply_limit);
        btnClearAll = findViewById(R.id.btn_clear_all);
        btnBack = findViewById(R.id.return_button);
    }

    /**
     * Configura el adaptador del Spinner con las opciones de días disponibles.
     * Carga las opciones desde el recurso de array y aplica los layouts personalizados
     * para el item del spinner y el dropdown.
     */
    private void configurarSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.days_options,
                R.layout.spinner_item
        );
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spDaysLimit.setAdapter(adapter);
    }

    /**
     * Configura los listeners de los botones de la interfaz.
     * Asigna las acciones correspondientes a cada botón:
     * - Aplicar filtro por días
     * - Confirmar eliminación total
     * - Volver a MainActivity
     */
    private void configurarBotones() {
        btnApplyLimit.setOnClickListener(v -> aplicarFiltroPorDias());
        btnClearAll.setOnClickListener(v -> confirmarEliminacionTotal());
        btnBack.setOnClickListener(v -> irAMainActivity());
    }

    /**
     * Aplica un filtro temporal a los gastos basado en el límite de días seleccionado.
     * 
     * Proceso:
     * 1. Obtiene el número de días seleccionado del Spinner
     * 2. Calcula el timestamp de corte (fecha límite)
     * 3. Filtra los gastos manteniendo solo aquellos posteriores al corte
     * 4. Actualiza el repositorio con los gastos filtrados
     * 5. Guarda la preferencia del límite de días
     * 6. Persiste los cambios en el archivo
     * 7. Muestra un mensaje de confirmación
     */
    private void aplicarFiltroPorDias() {
        String selected = spDaysLimit.getSelectedItem().toString();
        String numericPart = selected.split(" ")[0]; // toma solo el número
        int days = Integer.parseInt(numericPart);

        long cutOff = System.currentTimeMillis() - (days * 24L * 60 * 60 * 1000);

        List<Expense> actuales = ExpenseRepository.getExpenses();
        List<Expense> filtrados = new ArrayList<>();

        for (Expense e : actuales) {
            if (e.getTimestamp() > cutOff) {
                filtrados.add(e);
            }
        }

        ExpenseRepository.clearExpenses();
        for (Expense e : filtrados) {
            ExpenseRepository.addExpense(e);
        }

        SharedPreferences prefs = getSharedPreferences("config", MODE_PRIVATE);
        prefs.edit().putInt("days_limit", days).apply();
        FileHelper.saveExpenses(this, filtrados);

        Toast.makeText(this, "Gastos antiguos eliminados", Toast.LENGTH_SHORT).show();
    }

    /**
     * Muestra un diálogo de confirmación antes de eliminar todos los gastos.
     * El usuario debe confirmar explícitamente la acción mediante el botón "Sí".
     * Si se cancela, no se realiza ninguna acción.
     */
    private void confirmarEliminacionTotal() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_elimination)
                .setMessage(R.string.confirm_elimination_message)
                .setPositiveButton(R.string.confirm, (dialog, which) -> eliminarTodosLosGastos())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /**
     * Elimina todos los gastos del sistema.
     * 
     * Proceso:
     * 1. Limpia el repositorio en memoria
     * 2. Guarda un archivo vacío para persistir los cambios
     * 3. Muestra un mensaje de confirmación
     * 4. Navega de vuelta a MainActivity
     */
    private void eliminarTodosLosGastos() {
        ExpenseRepository.clearExpenses();
        FileHelper.saveExpenses(this, new ArrayList<>());
        Toast.makeText(this, R.string.data_cleared, Toast.LENGTH_SHORT).show();
        irAMainActivity();
    }

    /**
     * Navega de vuelta a la actividad principal (MainActivity).
     * Utiliza una transición sin animación y finaliza la actividad actual
     * para evitar acumulación en el stack de navegación.
     */
    private void irAMainActivity() {
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(0, 0);
        finish();
    }
}