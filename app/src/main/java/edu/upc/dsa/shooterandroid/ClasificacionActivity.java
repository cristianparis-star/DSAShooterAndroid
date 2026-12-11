package edu.upc.dsa.shooterandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class ClasificacionActivity extends AppCompatActivity {
    private static final String URL_JUGADORES = "https://dsa6.upc.edu/dsaApp/jugadores";
    Button buttonVolverClasificacion;
    private FrameLayout loadingOverlay;
    ListView lista;
    TextView textEstado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clasificacion);

        buttonVolverClasificacion = findViewById(R.id.buttonVolverClasificacion);
        loadingOverlay = findViewById(R.id.loadingOverlay);
        ListView lista = findViewById(R.id.listaClasificacion);
        TextView textEstado = findViewById(R.id.textEstado);

        buttonVolverClasificacion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {finish();}
        });

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    URL url = new URL(URL_JUGADORES);
                    HttpURLConnection conexion = (HttpURLConnection) url.openConnection(Proxy.NO_PROXY);
                    conexion.setConnectTimeout(5000);
                    conexion.setReadTimeout(5000);
                    conexion.setRequestMethod("GET");

                    int codigo = conexion.getResponseCode();
                    if (codigo != 200) {
                        mostrarError(textEstado, "Error: " + codigo);
                        return;
                    }

                    Scanner lector = new Scanner(conexion.getInputStream(), "UTF-8");
                    lector.useDelimiter("\\A");
                    String respuesta = lector.hasNext() ? lector.next() : "[]";
                    lector.close();
                    conexion.disconnect();

                    JSONArray array = new JSONArray(respuesta);
                    List<JSONObject> jugadores = new ArrayList<>();
                    for (int i = 0; i < array.length(); i++) {
                        jugadores.add(array.getJSONObject(i));
                    }

                    // Ordenar por puntos, de mayor a menor
                    Collections.sort(jugadores, new Comparator<JSONObject>() {
                        @Override
                        public int compare(JSONObject a, JSONObject b) {
                            return Integer.compare(b.optInt("puntos", 0), a.optInt("puntos", 0));
                        }
                    });

                    List<String> filas = new ArrayList<>();
                    for (int i = 0; i < jugadores.size(); i++) {
                        JSONObject j = jugadores.get(i);
                        String nombre = j.optString("usuario", j.optString("nombre", "?"));
                        filas.add((i + 1) + ".  " + nombre + "  -  " + j.optInt("puntos", 0) + " pts");
                    }

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            textEstado.setText(filas.isEmpty() ? "No hay jugadores" : "");
                            lista.setAdapter(new ArrayAdapter<>(
                                    ClasificacionActivity.this,
                                    android.R.layout.simple_list_item_1,
                                    filas));
                        }
                    });

                } catch (Exception e) {
                    e.printStackTrace();
                    mostrarError(textEstado, "Error: " + e.getMessage());
                }
            }
        }).start();
    }

    private void mostrarError(TextView textEstado, String mensaje) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                textEstado.setText(mensaje);
            }
        });
    }

    private void setLoading(boolean cargando) {
        loadingOverlay.setVisibility(cargando ? View.VISIBLE : View.GONE);
        buttonVolverClasificacion.setEnabled(!cargando);
        lista.setEnabled(!cargando);
        textEstado.setEnabled(!cargando);
    }
}