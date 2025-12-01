package com.example.rentaloapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;

import com.google.android.material.bottomnavigation.BottomNavigationView;

// Importaciones necesarias para el cálculo de fechas (java.time)
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class InquilinoHomeActivity extends AppCompatActivity {

    private long currentUserId;
    private DatabaseHelper dbHelper;
    private TextView greetingTextView;
    private Button btnBuscarCuartos;
    private TextView dueDateTextView;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_inquilino_home);

        // Inicializamos el DBHelper (necesario para consultar el día de pago)
        dbHelper = new DatabaseHelper(this);

        // 1. Inicialización de Vistas
        greetingTextView = findViewById(R.id.text_greeting_inquilino);
        bottomNavigationView = findViewById(R.id.bottom_navigation_inquilino);
        btnBuscarCuartos = findViewById(R.id.btn_buscar_cuartos);
        dueDateTextView = findViewById(R.id.text_due_date); // Vista de la tarjeta de estado

        // Configuración de Insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_inquilino_home), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 2. Obtener el ID del inquilino logueado
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            currentUserId = extras.getLong("USER_ID", -1);
            String userName = extras.getString("USER_NAME");

            if (userName != null && !userName.isEmpty()) {
                greetingTextView.setText("Hola, " + userName);
            } else {
                greetingTextView.setText("Hola, Inquilino");
            }
        } else {
            greetingTextView.setText("Hola, Inquilino");
            currentUserId = -1;
        }

        // 3. Cargar el estado de la renta (Cálculo del día de pago real)
        loadRentalStatus();

        // 4. Listener del Botón "Buscar Otros Cuartos"
        if (btnBuscarCuartos != null) {
            btnBuscarCuartos.setOnClickListener(v -> {
                Intent searchIntent = new Intent(InquilinoHomeActivity.this, SearchActivity.class);
                searchIntent.putExtra("USER_ID", currentUserId);
                startActivity(searchIntent);
            });
        }

        // 5. Configuración de la barra de navegación inferior
        bottomNavigationView.setSelectedItemId(R.id.nav_home_inquilino);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home_inquilino) {
                return true;
            } else if (itemId == R.id.nav_calendar_inquilino) {
                Intent intent = new Intent(InquilinoHomeActivity.this, CalendarActivity.class);
                // NOTA: Para el calendario del inquilino, solo pasamos su ID, pero la Activity del calendario
                // está diseñada para el PROPIETARIO y espera OWNER_ID. Esto puede requerir ajuste futuro.
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_profile_inquilino) {
                Intent intent = new Intent(InquilinoHomeActivity.this, ProfileActivity.class);
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_chat_inquilino) {
                Toast.makeText(InquilinoHomeActivity.this, "Abriendo Chat", Toast.LENGTH_SHORT).show();
                return true;
            }
            return false;
        });
    }

    /**
     * Calcula los días restantes para la próxima fecha de pago
     * usando el día de pago real del inquilino asignado (TENANT_ID).
     */
    private void loadRentalStatus() {
        // 1. OBTENER EL DÍA DE PAGO REAL ASIGNADO AL CONTRATO DEL INQUILINO
        // Requerimos un método que encuentre el día de pago donde ROOMS.TENANT_ID = currentUserId.
        final int PAYMENT_DAY_OF_MONTH = (currentUserId != -1)
                ? dbHelper.getPaymentDayByTenantId(currentUserId)
                : 5;

        // Si la DB devuelve un día inválido (ej. 0 o > 31), usamos 5 como fallback
        final int effectivePaymentDay = (PAYMENT_DAY_OF_MONTH < 1 || PAYMENT_DAY_OF_MONTH > 31)
                ? 5 : PAYMENT_DAY_OF_MONTH;

        try {
            int targetDay = effectivePaymentDay;

            LocalDate today = LocalDate.now();
            LocalDate nextDueDate;

            int currentDay = today.getDayOfMonth();
            int currentMonth = today.getMonthValue();
            int currentYear = today.getYear();

            // Lógica de cálculo (omitiendo la complejidad de fin de mes, ya que LocalDate la maneja)
            if (currentDay < targetDay) {
                nextDueDate = LocalDate.of(currentYear, currentMonth, targetDay);
            } else {
                nextDueDate = LocalDate.of(currentYear, currentMonth, targetDay).plusMonths(1);
            }

            long daysRemaining = ChronoUnit.DAYS.between(today, nextDueDate);

            // 3. Actualizar la interfaz
            String dateText;
            if (daysRemaining > 0) {
                dateText = daysRemaining + " Días (Día " + targetDay + " de cada mes)";
            } else if (daysRemaining == 0) {
                dateText = "¡HOY! Pagar Ahora (Día " + targetDay + " de cada mes)";
            } else {
                dateText = "VENCIDO - Contactar a Propietario";
            }

            dueDateTextView.setText(dateText);

        } catch (Exception e) {
            dueDateTextView.setText("Error al cargar estado de renta.");
            e.printStackTrace();
        }
    }
}