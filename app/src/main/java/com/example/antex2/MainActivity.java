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

/**
 * Actividad principal de la aplicación de gestión de gastos.
 * 
 * Funcionalidades principales:
 * - Registro de nuevos gastos con categoría, monto y descripción
 * - Navegación a resumen, historial y configuración
 * - Validación de datos ingresados
 * - Persistencia de gastos y actualización de estadísticas
 * - Interfaz en pantalla completa con barras del sistema transparentes
 *
 * @author Antex2
 * @version 1.0
 * @see Expense
 * @see ExpenseRepository
 * @see FileHelper
 */
public class MainActivity extends AppCompatActivity {

    /** Campo de texto para ingresar el monto del gasto */
    private EditText etAmount, etDescription;
    /** Selector desplegable para elegir la categoría del gasto */
    private Spinner spinnerCategory;
    /** Botones de acción para guardar y navegar */
    private Button btnSave, btnSummary, btnHistory;
    /** Botón para acceder a la configuración */
    private ImageButton btnSettings;

    /**
     * Inicializa la actividad principal y configura todos sus componentes.
     * 
     * Proceso de inicialización:
     * 1. Configura la pantalla completa con barras del sistema transparentes
     * 2. Establece el layout de la actividad
     * 3. Aplica los insets para ajustar el padding según las barras del sistema
     * 4. Inicializa las vistas del formulario
     * 5. Configura el spinner de categorías con validación
     * 6. Asigna listeners a los botones
     *
     * @param savedInstanceState Estado guardado de la instancia anterior, si existe
     */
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

    /**
     * Configura la interfaz para usar pantalla completa con barras del sistema transparentes.
     * 
     * Acciones realizadas:
     * - Permite que el contenido se dibuje detrás de las barras del sistema
     * - Establece iconos de la barra de estado en modo claro (dark icons)
     * - Define barras de estado y navegación transparentes para efecto inmersivo
     */
    private void configurarPantallaCompleta() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(true);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
    }

    /**
     * Aplica insets de ventana para ajustar el padding del contenido.
     * 
     * Garantiza que el contenido no quede oculto detrás de las barras del sistema
     * (status bar, navigation bar) añadiendo padding dinámico según el dispositivo.
     */
    private void aplicarInsets() {
        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemInsets.left, systemInsets.top, systemInsets.right, systemInsets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    /**
     * Vincula las vistas del layout con las variables de instancia.
     * Busca y asigna referencias a todos los componentes del formulario
     * y botones de navegación mediante findViewById.
     */
    private void inicializarVistas() {
        etAmount = findViewById(R.id.et_amount);
        etDescription = findViewById(R.id.et_description);
        spinnerCategory = findViewById(R.id.spinner_category);
        btnSave = findViewById(R.id.btn_save_expense);
        btnSummary = findViewById(R.id.btn_summary);
        btnSettings = findViewById(R.id.ib_settings);
        btnHistory = findViewById(R.id.expenses_history);
    }

    /**
     * Configura el spinner de categorías con validación personalizada.
     * 
     * Características implementadas:
     * - Carga las categorías desde recursos (R.array.category_expense)
     * - Desactiva el primer ítem como placeholder ("Seleccione una categoría")
     * - Aplica estilo visual diferenciado: gris para placeholder, color primario para opciones válidas
     * - Utiliza layouts personalizados para el spinner y el dropdown
     */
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

    /**
     * Configura los listeners de todos los botones de la actividad.
     * Asigna las acciones de navegación y guardado a cada botón correspondiente.
     */
    private void configurarBotones() {
        btnSummary.setOnClickListener(v -> irASummary());
        btnSettings.setOnClickListener(v -> irAConfiguracion());
        btnSave.setOnClickListener(v -> guardarGasto());
        btnHistory.setOnClickListener(v -> irAlHistorial());
    }

    /**
     * Guarda un nuevo gasto después de validar los datos ingresados.
     * 
     * Proceso completo:
     * 1. Obtiene y limpia los datos del formulario (monto, descripción, categoría)
     * 2. Valida que todos los campos sean válidos:
     *    - Campos no vacíos
     *    - Categoría seleccionada (no el placeholder)
     *    - Monto mayor que 0
     * 3. Convierte el monto a double con manejo de excepciones
     * 4. Crea el objeto Expense y lo añade al repositorio
     * 5. Persiste los cambios en el archivo
     * 6. Calcula y guarda la categoría con mayor gasto total
     * 7. Muestra confirmación y limpia el formulario
     * 
     * Muestra mensajes de error específicos si la validación falla.
     */
    private void guardarGasto() {
        String textAmount = etAmount.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        if (textAmount.isEmpty() || description.isEmpty() || category.equals("Seleccione una categoría")
            || textAmountComprobation(textAmount)) {
            Toast.makeText(this, getString(R.string.error_amount_empty), Toast.LENGTH_SHORT).show();
        } else {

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
            limpiarFormulario();
        }
    }

    /**
     * Limpia todos los campos del formulario de registro de gastos.
     * Restablece los valores por defecto:
     * - Campos de texto vacíos
     * - Spinner en la primera posición (placeholder)
     */
    private void limpiarFormulario() {
        etAmount.setText("");
        etDescription.setText("");
        spinnerCategory.setSelection(0);
    }

    /**
     * Navega a la actividad de resumen de gastos (SummaryActivity).
     * Aplica transición sin animación y finaliza la actividad actual.
     */
    private void irASummary() {
        startActivity(new Intent(this, SummaryActivity.class));
        overridePendingTransition(0, 0);
        finish();
    }

    /**
     * Navega a la actividad de configuración (SettingsActivity).
     * Aplica transición sin animación y finaliza la actividad actual.
     */
    private void irAConfiguracion() {
        startActivity(new Intent(this, SettingsActivity.class));
        overridePendingTransition(0, 0);
        finish();
    }

    /**
     * Navega a la actividad de historial de gastos (HistoryActivity).
     * Aplica transición sin animación y finaliza la actividad actual.
     */
    private void irAlHistorial() {
        startActivity(new Intent(this, HistoryActivity.class));
        overridePendingTransition(0, 0);
        finish();
    }

    /**
     * Valida que el monto ingresado no sea cero o vacío.
     * 
     * @param textAmount Texto del monto a validar
     * @return true si el monto es inválido (vacío, "0", "0.0", "0.00"), false si es válido
     * 
     * Esta validación previene el registro de gastos con monto cero.
     */
    private boolean textAmountComprobation(String textAmount) {
        return textAmount.isEmpty() ||
                textAmount.equals("0") ||
                textAmount.equals("0.0") ||
                textAmount.equals("0.00");
    }
}