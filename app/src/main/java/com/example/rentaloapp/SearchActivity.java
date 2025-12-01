package com.example.rentaloapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.EdgeToEdge;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.EditText;

// (Añadir otras importaciones necesarias como ViewCompat, WindowInsetsCompat)

public class SearchActivity extends AppCompatActivity {

    private EditText searchInput;
    private RecyclerView searchResultsRecyclerView;
    private long currentUserId; // Para saber quién está buscando

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search);

        // Recuperar el ID del inquilino
        currentUserId = getIntent().getLongExtra("USER_ID", -1);

        searchInput = findViewById(R.id.edit_text_search_input);
        searchResultsRecyclerView = findViewById(R.id.recycler_view_search_results);

        // Configurar el RecyclerView (necesitarás un LayoutManager y un Adapter)
        // Ejemplo: searchResultsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // TODO: Implementar la lógica de búsqueda, filtrado y actualización del RecyclerView aquí.
    }
}