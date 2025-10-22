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

public class SettingsActivity extends AppCompatActivity {

    private Spinner spDaysLimit;
    private Button btnApplyLimit, btnClearAll;

    private ImageButton btnBack;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        inicializarVistas();
        configurarSpinner();
        configurarBotones();
    }

    private void inicializarVistas() {
        spDaysLimit = findViewById(R.id.sp_days_limit);
        btnApplyLimit = findViewById(R.id.btn_apply_limit);
        btnClearAll = findViewById(R.id.btn_clear_all);
        btnBack = findViewById(R.id.return_button);
    }

    private void configurarSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.days_options,
                R.layout.spinner_item
        );
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spDaysLimit.setAdapter(adapter);
    }

    private void configurarBotones() {
        btnApplyLimit.setOnClickListener(v -> aplicarFiltroPorDias());
        btnClearAll.setOnClickListener(v -> confirmarEliminacionTotal());
        btnBack.setOnClickListener(v -> irAMainActivity());
    }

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

    private void confirmarEliminacionTotal() {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar eliminación")
                .setMessage("¿Estás seguro de que deseas eliminar todos los gastos?")
                .setPositiveButton("Sí", (dialog, which) -> eliminarTodosLosGastos())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarTodosLosGastos() {
        ExpenseRepository.clearExpenses();
        FileHelper.saveExpenses(this, new ArrayList<>());
        Toast.makeText(this, "Gastos eliminados", Toast.LENGTH_SHORT).show();
        irAMainActivity();
    }

    private void irAMainActivity() {
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(0, 0);
        finish();
    }


}