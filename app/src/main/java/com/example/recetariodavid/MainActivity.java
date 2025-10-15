package com.example.recetariodavid;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        // Cargar el layout que contiene el contenedorFragments
        setContentView(R.layout.activity_main);

        // Cargamos el fragment inicial (Filtros) solo si no hay ya uno (evita re-creación al rotar)
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.contenedorFragments, new com.example.recetariodavid.FiltrosFragment())
                    .commit();
        }
    }
}