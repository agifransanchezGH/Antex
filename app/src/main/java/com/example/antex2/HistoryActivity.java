package com.example.antex2;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import kotlin.reflect.KFunction;

/**
 * Activity que muestra el historial completo de gastos.
 * Presenta todos los gastos en una lista desplazable,
 * mostrando los detalles completos de cada gasto.
 *
 * Esta actividad utiliza un RecyclerView con LinearLayoutManager
 * para mostrar eficientemente listas largas de gastos.
 *
 * @author Antex2
 * @version 1.0
 * @see ExpenseAdapter
 * @see ExpenseRepository
 * @see Expense
 */
public class HistoryActivity extends AppCompatActivity {
    /** RecyclerView para mostrar la lista de gastos de forma eficiente y desplazable */
    private RecyclerView recyclerView;
    /** Botón para volver a la pantalla principal de registro */
    private ImageButton goBack;
    /** Adaptador personalizado que gestiona la visualización de gastos en el RecyclerView */
    private ExpenseAdapter adapter;

    /**
     * Inicializa la actividad de historial y configura la lista de gastos.
     * 
     * Proceso de inicialización:
     * 1. Establece el layout de la actividad
     * 2. Vincula el RecyclerView y configura su LayoutManager lineal vertical
     * 3. Crea el adaptador con todos los gastos del repositorio
     * 4. Configura el modo del adaptador (false = sin funcionalidad de eliminación)
     * 5. Asigna el adaptador al RecyclerView
     * 6. Configura el botón de retorno a MainActivity
     *
     * @param savedInstanceState Estado guardado de la instancia anterior, si existe
     */
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        recyclerView = findViewById(R.id.rv_expense_history);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ExpenseAdapter(ExpenseRepository.getExpenses(), false);
        recyclerView.setAdapter(adapter);

        goBack = findViewById(R.id.return_button);
        goBack.setOnClickListener(v -> goToRegister());
    }

    /**
     * Navega de vuelta a la actividad principal de registro de gastos (MainActivity).
     * 
     * Finaliza la actividad actual después de iniciar MainActivity para:
     * - Liberar recursos de memoria
     * - Evitar acumulación de actividades en el stack de navegación
     * - Permitir que el botón "atrás" del dispositivo salga de la aplicación
     */
    private void goToRegister() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}