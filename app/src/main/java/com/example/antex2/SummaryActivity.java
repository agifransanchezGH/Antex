package com.example.antex2;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Insets;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Activity que muestra el resumen de gastos del usuario.
 * Presenta información como:
 * - Total gastado
 * - Número de gastos registrados
 * - Categoría principal de gastos
 * - Porcentaje del gasto en la categoría principal
 * - Lista de gastos recientes
 * - Desglose por categorías
 *
 * Los datos se cargan desde el archivo al iniciar y se mantienen en memoria
 * a través del ExpenseRepository.
 *
 * @author Antex2
 * @version 1.0
 * @see Expense
 * @see ExpenseRepository
 * @see FileHelper
 */
public class SummaryActivity extends AppCompatActivity {

    /** Views para mostrar información de totales y categoría principal */
    private TextView tvTotal, tvCantidad, tvCategoria, tvPorcentaje, tvTotalCategoria;

    /** RecyclerViews para listas de gastos y desglose */
    private RecyclerView rvRecientes, rvDesglose;

    /** Botones de navegación */
    private Button btnRegister;
    private ImageButton btnSettings;

    /**
     * Inicializa la actividad y configura la interfaz de usuario.
     * Sigue una secuencia específica de inicialización:
     * 1. Configura la pantalla completa y ajustes visuales
     * 2. Inicializa las vistas y botones
     * 3. Carga los datos desde el archivo
     * 4. Muestra toda la información en pantalla
     *
     * @param savedInstanceState Estado guardado de la actividad
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurarPantallaCompleta();
        setContentView(R.layout.activity_summary);
        aplicarInsets();

        inicializarVistas();
        configurarBotones();

        cargarGastosDesdeArchivo();
        mostrarResumen();
        mostrarDesglosePorCategoria();
        mostrarGastosRecientes();
    }

    /**
     * Configura la pantalla en modo inmersivo.
     * - Hace transparente la barra de estado y navegación
     * - Ajusta los colores para mejor legibilidad
     * - Utiliza el espacio completo de la pantalla
     */
    private void configurarPantallaCompleta() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(true);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
    }

    /**
     * Aplica márgenes de seguridad para evitar que el contenido
     * se superponga con las barras del sistema.
     * Ajusta el padding del contenedor principal según los insets del sistema.
     */
    private void aplicarInsets() {
        View root = findViewById(R.id.summary);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars()).toPlatformInsets();
            v.setPadding(systemInsets.left, systemInsets.top, systemInsets.right, systemInsets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    /**
     * Inicializa todas las referencias a las vistas de la UI.
     * Vincula las variables miembro con sus correspondientes
     * elementos en el layout mediante sus IDs.
     */
    private void inicializarVistas() {
        tvTotal = findViewById(R.id.tv_total_amount);
        tvCantidad = findViewById(R.id.tv_expense_count);
        tvCategoria = findViewById(R.id.tv_top_category);
        tvPorcentaje = findViewById(R.id.tv_top_category_percentage);
        tvTotalCategoria = findViewById(R.id.tv_top_category_amount);
        rvRecientes = findViewById(R.id.rv_recent_expenses);
        rvDesglose = findViewById(R.id.rv_category_breakdown);
        btnRegister = findViewById(R.id.btn_register);
        btnSettings = findViewById(R.id.ib_settings);
    }

    /**
     * Configura los listeners de los botones de navegación.
     * Establece las acciones para ir a la pantalla de registro
     * y a la pantalla de configuración.
     */
    private void configurarBotones() {
        btnRegister.setOnClickListener(v -> goToRegister());
        btnSettings.setOnClickListener(v -> goToSettings());
    }

    /**
     * Carga los gastos desde el archivo de almacenamiento.
     * Limpia el repositorio actual y lo actualiza con los datos
     * del archivo usando FileHelper. Los gastos se mantienen
     * en memoria a través de ExpenseRepository.
     */
    private void cargarGastosDesdeArchivo() {
        ExpenseRepository.clearExpenses();
        List<Expense> expenses = FileHelper.uploadExpenses(this);
        for (Expense e : expenses) {
            ExpenseRepository.addExpense(e);
        }
    }

    /**
     * Muestra el resumen general de gastos.
     * Calcula y presenta:
     * - El total gastado en todas las categorías
     * - La cantidad total de gastos registrados
     * - La categoría principal y sus estadísticas
     */
    private void mostrarResumen() {
        List<Expense> gastos = ExpenseRepository.getExpenses();
        mostrarCategoriaPrincipal(gastos);

        double totalSpent = 0;
        Map<String, Integer> frecuencia = new HashMap<>();

        for (Expense g : gastos) {
            totalSpent += g.getAmount();
            String cat = g.getCategory();
            frecuencia.put(cat, frecuencia.getOrDefault(cat, 0) + 1);
        }
        tvTotal.setText(String.format("$ %.2f", totalSpent));
        tvCantidad.setText(gastos.size() + R.string.expenses_registered);
    }

    /**
     * Prepara y muestra el desglose de gastos por categoría.
     * Calcula el total acumulado por cada categoría y lo presenta
     * en un RecyclerView usando CategoryAdapter.
     * Los totales se muestran ordenados por categoría.
     */
    private void mostrarDesglosePorCategoria() {
        List<Expense> gastos = ExpenseRepository.getExpenses();
        Map<String, Double> resumen = new HashMap<>();

        for (Expense g : gastos) {
            String cat = g.getCategory();
            resumen.put(cat, resumen.getOrDefault(cat, 0.0) + g.getAmount());
        }

        List<CategorySummary> desglose = new ArrayList<>();
        for (Map.Entry<String, Double> entry : resumen.entrySet()) {
            desglose.add(new CategorySummary(entry.getKey(), entry.getValue()));
        }

        rvDesglose.setLayoutManager(new LinearLayoutManager(this));
        rvDesglose.setAdapter(new CategoryAdapter.CategorySummaryAdapter(desglose));
    }

    /**
     * Muestra los 5 gastos más recientes en un RecyclerView.
     * Los gastos se ordenan por fecha (timestamp) descendente.
     * Si hay menos de 5 gastos, muestra todos los disponibles.
     */
    private void mostrarGastosRecientes() {
        List<Expense> gastos = ExpenseRepository.getExpenses();
        gastos.sort((g1, g2) -> Long.compare(g2.getTimestamp(), g1.getTimestamp()));

        List<Expense> recientes = gastos.size() > 5 ? gastos.subList(0, 5) : gastos;
        rvRecientes.setLayoutManager(new LinearLayoutManager(this));
        rvRecientes.setAdapter(new ExpenseAdapter(recientes, true));
    }

    /**
     * Calcula y muestra la categoría principal de gastos.
     * La categoría principal es aquella que acumula el mayor monto total.
     * También calcula el porcentaje que representa respecto al total gastado.
     * Si no hay gastos, muestra "Sin datos" y valores en cero.
     *
     * @param gastos Lista de gastos a analizar
     */
    private void mostrarCategoriaPrincipal(List<Expense> gastos) {
        if (gastos.isEmpty()) {
            tvCategoria.setText(R.string.expenses_registered);
            tvPorcentaje.setText(R.string.porcent);
            tvTotalCategoria.setText("$" + R.string.amount_hint);
            return;
        }

        Map<String, Double> acumulado = new HashMap<>();
        double totalSpent = 0;

        for (Expense g : gastos) {
            String cat = g.getCategory();
            double amount = g.getAmount();
            totalSpent += amount;
            acumulado.put(cat, acumulado.getOrDefault(cat, 0.0) + amount);
        }

        String principalCategory = null;
        double maxAmount = 0;

        for (Map.Entry<String, Double> entry : acumulado.entrySet()) {
            if (entry.getValue() > maxAmount) {
                maxAmount = entry.getValue();
                principalCategory = entry.getKey();
            }
        }

        double percentage = totalSpent > 0 ? (maxAmount / totalSpent) * 100 : 0;

        tvCategoria.setText(principalCategory);
        tvPorcentaje.setText(String.format("%.0f%%", percentage));
        tvTotalCategoria.setText(String.format("$ %.2f", maxAmount));
    }

    /**
     * Navega a la pantalla de registro de gastos.
     * La transición se realiza sin animación y se finaliza
     * la actividad actual para liberar recursos.
     */
    private void goToRegister() {
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(0, 0);
        finish();
    }

    /**
     * Navega a la pantalla de configuración.
     * La transición se realiza sin animación y se finaliza
     * la actividad actual para liberar recursos.
     */
    private void goToSettings() {
        startActivity(new Intent(this, SettingsActivity.class));
        overridePendingTransition(0, 0);
        finish();
    }


}