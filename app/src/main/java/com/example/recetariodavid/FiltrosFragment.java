package com.example.recetariodavid;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;


public class FiltrosFragment extends Fragment {

    private RadioGroup rgDificultad;
    private TextInputEditText etIngrediente;
    private MaterialButton btnAplicar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_filtros, container, false);

        rgDificultad = v.findViewById(R.id.rgDificultad);
        etIngrediente = v.findViewById(R.id.etIngrediente);
        btnAplicar = v.findViewById(R.id.btnAplicar);

        // Animación 3D simple al pulsar el botón (efecto pressed)
        btnAplicar.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                // ACTION_DOWN: reducir escala y bajar elevación; ACTION_UP/CANCEL: volver
                if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                    view.animate().scaleX(0.98f).scaleY(0.98f).translationZ(2f).setDuration(80).start();
                } else if (motionEvent.getAction() == MotionEvent.ACTION_UP || motionEvent.getAction() == MotionEvent.ACTION_CANCEL) {
                    view.animate().scaleX(1f).scaleY(1f).translationZ(8f).setDuration(120).start();
                }
                return false; // permitimos que el click se procese
            }
        });

        btnAplicar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Obtener dificultad seleccionada
                int idSel = rgDificultad.getCheckedRadioButtonId();
                String dificultad = null;
                if (idSel != -1) {
                    RadioButton rb = v.findViewById(idSel);
                    String text = rb.getText() != null ? rb.getText().toString().trim() : "";
                    if (!text.equalsIgnoreCase("Todos")) {
                        dificultad = text;
                    }
                }
                // Obtener ingrediente escrito (si hay)
                String ingrediente = etIngrediente.getText() != null ? etIngrediente.getText().toString().trim() : "";
                if (ingrediente.isEmpty()) ingrediente = null;

                // Pasamos argumentos al fragment de recetas
                com.example.recetariodavid.RecetasFragment frag = new com.example.recetariodavid.RecetasFragment();
                Bundle args = new Bundle();
                if (dificultad != null) args.putString("dificultad", dificultad);
                if (ingrediente != null) args.putString("ingrediente", ingrediente);
                frag.setArguments(args);

                // Reemplazamos fragment y añadimos a back stack para poder volver
                getActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.contenedorFragments, frag)
                        .addToBackStack(null)
                        .commit();
            }
        });

        return v;
    }
}