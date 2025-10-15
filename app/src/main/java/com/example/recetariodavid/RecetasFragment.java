package com.example.recetariodavid;

import android.content.res.XmlResourceParser;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;

import org.xmlpull.v1.XmlPullParser;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class RecetasFragment extends Fragment {

    private RecyclerView recyclerView;
    private RecetaAdapter adapter;
    private List<Receta> listaRecetas = new ArrayList<>();
    private MaterialButton btnVolver;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_recetas, container, false);

        recyclerView = v.findViewById(R.id.recyclerRecetas);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RecetaAdapter(new ArrayList<Receta>());
        recyclerView.setAdapter(adapter);

        btnVolver = v.findViewById(R.id.btnVolver);
        // efecto 3D en volver también
        btnVolver.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                    view.animate().scaleX(0.98f).scaleY(0.98f).translationZ(2f).setDuration(80).start();
                } else if (motionEvent.getAction() == MotionEvent.ACTION_UP || motionEvent.getAction() == MotionEvent.ACTION_CANCEL) {
                    view.animate().scaleX(1f).scaleY(1f).translationZ(8f).setDuration(120).start();
                }
                return false;
            }
        });

        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // vuelve al fragment anterior (Filtros)
                if (getActivity() != null) {
                    getActivity().getSupportFragmentManager().popBackStack();
                }
            }
        });

        // Cargar y parsear XML desde res/xml/recetas.xml
        listaRecetas = parsearRecetasDesdeXml();
        // Aplicar filtros pasados por argumentos
        Bundle args = getArguments();
        String dificultad = null;
        String ingrediente = null;
        if (args != null) {
            dificultad = args.getString("dificultad", null);
            ingrediente = args.getString("ingrediente", null);
        }
        List<Receta> filtradas = aplicarFiltros(listaRecetas, dificultad, ingrediente);
        adapter.updateList(filtradas);

        if (filtradas.isEmpty()) {
            Toast.makeText(getContext(), "No se encontraron recetas con esos filtros", Toast.LENGTH_SHORT).show();
        }

        return v;
    }

    // Método que parsea el XML y devuelve lista de Receta
    private List<Receta> parsearRecetasDesdeXml() {
        List<Receta> lista = new ArrayList<>();
        try {
            XmlResourceParser parser = getResources().getXml(R.xml.recetas);
            int eventType = parser.getEventType();

            Receta tempReceta = null;
            List<String> ingredientesTemp = null;
            String currentTag = null;
            String texto = null;

            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    currentTag = parser.getName();
                    if ("receta".equals(currentTag)) {
                        ingredientesTemp = new ArrayList<>();
                        tempReceta = new Receta("", "", "", 0, new ArrayList<String>());
                    }
                } else if (eventType == XmlPullParser.TEXT) {
                    texto = parser.getText();
                } else if (eventType == XmlPullParser.END_TAG) {
                    String tagName = parser.getName();
                    if ("nombre".equals(tagName) && tempReceta != null) {
                        tempReceta = new Receta(texto, tempReceta.getCategoria(), tempReceta.getDificultad(), tempReceta.getTiempo(), tempReceta.getIngredientes());
                    } else if ("categoria".equals(tagName) && tempReceta != null) {
                        tempReceta = new Receta(tempReceta.getNombre(), texto, tempReceta.getDificultad(), tempReceta.getTiempo(), tempReceta.getIngredientes());
                    } else if ("dificultad".equals(tagName) && tempReceta != null) {
                        tempReceta = new Receta(tempReceta.getNombre(), tempReceta.getCategoria(), texto, tempReceta.getTiempo(), tempReceta.getIngredientes());
                    } else if ("tiempo".equals(tagName) && tempReceta != null) {
                        int tiempo = 0;
                        try { tiempo = Integer.parseInt(texto.trim()); } catch (NumberFormatException e) { tiempo = 0; }
                        tempReceta = new Receta(tempReceta.getNombre(), tempReceta.getCategoria(), tempReceta.getDificultad(), tiempo, tempReceta.getIngredientes());
                    } else if ("ingrediente".equals(tagName) && ingredientesTemp != null) {
                        if (texto != null) ingredientesTemp.add(texto);
                    } else if ("receta".equals(tagName) && tempReceta != null) {
                        // crear receta final con lista de ingredientes
                        Receta finalReceta = new Receta(
                                tempReceta.getNombre(),
                                tempReceta.getCategoria(),
                                tempReceta.getDificultad(),
                                tempReceta.getTiempo(),
                                new ArrayList<>(ingredientesTemp)
                        );
                        lista.add(finalReceta);
                        tempReceta = null;
                        ingredientesTemp = null;
                    }
                }
                eventType = parser.next();
            }
            parser.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    // Aplica filtros (dificultad exacta, ingrediente contenido)
    private List<Receta> aplicarFiltros(List<Receta> todas, String dificultad, String ingrediente) {
        if ((dificultad == null || dificultad.isEmpty()) && (ingrediente == null || ingrediente.isEmpty())) {
            return todas;
        }
        List<Receta> res = new ArrayList<>();
        for (Receta r : todas) {
            boolean pasa = true;
            if (dificultad != null && !dificultad.isEmpty()) {
                if (r.getDificultad() == null || !r.getDificultad().equalsIgnoreCase(dificultad)) {
                    pasa = false;
                }
            }
            if (pasa && ingrediente != null && !ingrediente.isEmpty()) {
                // buscar ingrediente en la lista (case-insensitive, partial match)
                boolean encontrado = false;
                for (String ing : r.getIngredientes()) {
                    if (ing != null && ing.toLowerCase(Locale.ROOT).contains(ingrediente.toLowerCase(Locale.ROOT))) {
                        encontrado = true;
                        break;
                    }
                }
                if (!encontrado) pasa = false;
            }
            if (pasa) res.add(r);
        }
        return res;

    }
}