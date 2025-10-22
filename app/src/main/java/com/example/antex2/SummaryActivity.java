package com.example.antex2;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Insets;
import android.os.Bundle;
import android.util.Log;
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

public class SummaryActivity extends AppCompatActivity {

    private TextView tvTotal, tvCantidad, tvCategoria, tvPorcentaje, tvTotalCategoria;
    private RecyclerView rvRecientes, rvDesglose;
    private Button btnRegister;
    private ImageButton btnSettings;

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

    private void configurarPantallaCompleta() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(true);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
    }

    private void aplicarInsets() {
        View root = findViewById(R.id.summary);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars()).toPlatformInsets();
            v.setPadding(systemInsets.left, systemInsets.top, systemInsets.right, systemInsets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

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

    private void configurarBotones() {
        btnRegister.setOnClickListener(v -> goToRegister());
        btnSettings.setOnClickListener(v -> goToSettings());
    }

    private void cargarGastosDesdeArchivo() {
        ExpenseRepository.clearExpenses();
        List<Expense> expenses = FileHelper.uploadExpenses(this);
        for (Expense e : expenses) {
            ExpenseRepository.addExpense(e);
        }
    }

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
        tvCantidad.setText(gastos.size() + " gastos registrados");
    }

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

    private void mostrarGastosRecientes() {
        List<Expense> gastos = ExpenseRepository.getExpenses();
        gastos.sort((g1, g2) -> Long.compare(g2.getTimestamp(), g1.getTimestamp()));

        List<Expense> recientes = gastos.size() > 5 ? gastos.subList(0, 5) : gastos;
        rvRecientes.setLayoutManager(new LinearLayoutManager(this));
        rvRecientes.setAdapter(new ExpenseAdapter(recientes, false));
    }

    private void mostrarCategoriaPrincipal(List<Expense> gastos) {
        if (gastos.isEmpty()) {
            tvCategoria.setText("Sin datos");
            tvPorcentaje.setText("0%");
            tvTotalCategoria.setText("$0.00");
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

    private void goToRegister() {
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(0, 0);
        finish();
    }

    private void goToSettings() {
        startActivity(new Intent(this, SettingsActivity.class));
        overridePendingTransition(0, 0);
        finish();
    }


}