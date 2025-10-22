package com.example.antex2;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class MainActivity extends AppCompatActivity {

    private EditText etAmount, etDescription;
    private Spinner spinnerCategory;
    private Button btnSave, btnSummary, btnHistory;
    private ImageButton btnSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurarPantallaCompleta();
        setContentView(R.layout.activity_main);
        aplicarInsets();

        inicializarVistas();
        configurarSpinner();
        configurarBotones();
    }

    private void configurarPantallaCompleta() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(true);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
    }

    private void aplicarInsets() {
        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemInsets.left, systemInsets.top, systemInsets.right, systemInsets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    private void inicializarVistas() {
        etAmount = findViewById(R.id.et_amount);
        etDescription = findViewById(R.id.et_description);
        spinnerCategory = findViewById(R.id.spinner_category);
        btnSave = findViewById(R.id.btn_save_expense);
        btnSummary = findViewById(R.id.btn_summary);
        btnSettings = findViewById(R.id.ib_settings);
        btnHistory = findViewById(R.id.expenses_history);
    }

    private void configurarSpinner() {
        String[] categories = getResources().getStringArray(R.array.category_expense);

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, R.layout.spinner_item, categories) {
            @Override
            public boolean isEnabled(int position) {
                return position != 0; // Desactiva el primer ítem
            }

            @SuppressLint("ResourceAsColor")
            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) view;
                if (position == 0) {
                    tv.setTextColor(Color.GRAY); // Visualmente desactivado
                } else {
                    tv.setTextColor(getResources().getColor(R.color.primary_dark));
                }
                return view;
            }
        };

        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

    }

    private void configurarBotones() {
        btnSummary.setOnClickListener(v -> irASummary());
        btnSettings.setOnClickListener(v -> irAConfiguracion());
        btnSave.setOnClickListener(v -> guardarGasto());
        btnHistory.setOnClickListener(v -> irAlHistorial());
    }



    private void guardarGasto() {
        String textAmount = etAmount.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();


        if (textAmount.isEmpty() || description.isEmpty() || category.equals("Seleccione una categoría")
            || textAmountComprobation(textAmount)) {
            Toast.makeText(this, getString(R.string.error_amount_empty), Toast.LENGTH_SHORT).show();
        }else {

        double amount;
        try {
            amount = Double.parseDouble(textAmount);
        } catch (NumberFormatException e) {
            Toast.makeText(this, getString(R.string.error_amount_invalid), Toast.LENGTH_SHORT).show();
            return;
        }

        Expense nuevoGasto = new Expense(category, amount, description);
        ExpenseRepository.addExpense(nuevoGasto);
        FileHelper.saveExpenses(this, ExpenseRepository.getExpenses());

        String topCategory = ExpenseRepository.getTopCategory(); // categoría con mayor costo
        SharedPreferences prefs = getSharedPreferences("config", MODE_PRIVATE);
        prefs.edit().putString("tv_top_category", topCategory).apply();

        Toast.makeText(this, getString(R.string.expense_saved), Toast.LENGTH_SHORT).show();
        limpiarFormulario();}
    }

    private void limpiarFormulario() {
        etAmount.setText("");
        etDescription.setText("");
        spinnerCategory.setSelection(0);
    }

    private void irASummary() {
        startActivity(new Intent(this, SummaryActivity.class));
        overridePendingTransition(0, 0);
        finish();
    }

    private void irAConfiguracion() {
        startActivity(new Intent(this, SettingsActivity.class));
        overridePendingTransition(0, 0);
        finish();
    }

    private void irAlHistorial() {
        startActivity(new Intent(this, HistoryActivity.class));
        overridePendingTransition(0, 0);
        finish();
    }

    private boolean textAmountComprobation(String textAmoubt){
        return  textAmoubt.isEmpty() ||
                textAmoubt.equals("0") ||
                textAmoubt.equals("0.0") ||
                textAmoubt.equals("0.00");
    }

}