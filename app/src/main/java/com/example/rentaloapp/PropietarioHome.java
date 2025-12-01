package com.example.rentaloapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// Importación necesaria para la barra de navegación inferior
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class PropietarioHome extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView propertyCountText;
    private long currentUserId = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_propietario_home);

        dbHelper = new DatabaseHelper(this);

        // Referencias a vistas
        TextView greetingText = findViewById(R.id.text_greeting);
        propertyCountText = findViewById(R.id.text_property_count);

        View btnAddProperty = findViewById(R.id.btn_add_propiedad);
        View btnMisPropiedades = findViewById(R.id.btn_mis_propiedades);
        View btnVerInquilinos = findViewById(R.id.btn_ver_inquilinos);

        // Referencia a la barra de navegación
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Configuración de Insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_propietario_home), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 1. Obtener el ID y Nombre del usuario (CRUCIAL)
        Bundle extras = getIntent().getExtras();

        if (extras != null) {
            currentUserId = extras.getLong("USER_ID", 1);
            String userName = extras.getString("USER_NAME");

            if (userName != null && !userName.isEmpty()) {
                greetingText.setText("Hola, " + userName);
            } else {
                greetingText.setText("Hola, Propietario");
            }
        } else {
            greetingText.setText("Hola, Propietario");
        }

        // 2. Cargar el conteo de propiedades al iniciar
        updatePropertyCount();

        // 3. Listeners de navegación de la cuadrícula

        // Botón: Añadir Propiedad
        if (btnAddProperty != null) {
            btnAddProperty.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(PropietarioHome.this, AddPropertyActivity.class);
                    intent.putExtra("USER_ID", currentUserId);
                    startActivity(intent);
                }
            });
        }

        // Botón: Mis Propiedades
        if (btnMisPropiedades != null) {
            btnMisPropiedades.setOnClickListener(v -> {
                Intent intent = new Intent(PropietarioHome.this, MisPropiedadesActivity.class);
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
            });
        }

        // Botón: Ver Inquilinos (SOLUCIÓN AL FILTRADO)
        if (btnVerInquilinos != null) {
            btnVerInquilinos.setOnClickListener(v -> {
                Intent intent = new Intent(PropietarioHome.this, VerInquilinosActivity.class);

                // --- ¡PASAR EL ID DEL DUEÑO! ---
                intent.putExtra("USER_ID", currentUserId);

                startActivity(intent);
                Toast.makeText(this, "Abriendo lista de inquilinos.", Toast.LENGTH_SHORT).show();
            });
        }

        // 4. Lógica de la Barra de Navegación Inferior (BottomNavigationView)
        bottomNavigationView.setSelectedItemId(R.id.nav_home); // Marca "Inicio" como seleccionado

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                return true; // Ya estamos aquí
            } else if (itemId == R.id.nav_calendar) {
                // *** ACCIÓN PARA EL CALENDARIO ***
                Intent intent = new Intent(PropietarioHome.this, CalendarActivity.class);
                intent.putExtra("USER_ID", currentUserId); // También pasamos el ID aquí
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_chat) {
                Toast.makeText(this, "Navegando a Chat", Toast.LENGTH_SHORT).show();
                return true;
            } else if (itemId == R.id.nav_profile) {
                // *** ACCIÓN PARA PERFIL ***
                Intent intent = new Intent(PropietarioHome.this, ProfileActivity.class);
                intent.putExtra("USER_ID", currentUserId); // Pasamos el ID para cargar el perfil
                startActivity(intent);
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updatePropertyCount();
    }

    /**
     * Consulta la base de datos y actualiza el TextView del contador.
     */
    private void updatePropertyCount() {
        if (dbHelper != null && propertyCountText != null) {
            int count = dbHelper.getPropertyCount(currentUserId);
            propertyCountText.setText(String.valueOf(count));
        }
    }
}