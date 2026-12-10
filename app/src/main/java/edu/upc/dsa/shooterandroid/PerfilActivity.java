package edu.upc.dsa.shooterandroid;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import java.util.Scanner;

public class PerfilActivity extends AppCompatActivity {

    private FrameLayout loadingOverlay;
    private Button buttonVolverPerfil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        TextView textViewNombre = findViewById(R.id.textViewNombre);
        TextView textViewNivel = findViewById(R.id.textViewNivel);
        TextView textViewExperiencia = findViewById(R.id.textViewExperiencia);
        TextView textViewCreditos = findViewById(R.id.textViewCreditos);

        buttonVolverPerfil = findViewById(R.id.buttonVolverPerfil);
        loadingOverlay = findViewById(R.id.loadingOverlay);

        String jugadorId = getIntent().getStringExtra("jugadorId");

        buttonVolverPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        if (jugadorId == null) {
            Toast.makeText(this, "No hay jugador",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Activamos el loading antes de lanzar la petición GET
        setLoading(true);

        new Thread(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection conexion = null;

                try {
                    URL url = new URL(
                            "https://dsa6.upc.edu/dsaApp/jugadores/" + jugadorId);

                    conexion = (HttpURLConnection) url.openConnection(Proxy.NO_PROXY);

                    conexion.setConnectTimeout(5000);
                    conexion.setReadTimeout(5000);
                    conexion.setRequestMethod("GET");

                    int codigo = conexion.getResponseCode();

                    if (codigo == 200) {

                        Scanner lector = new Scanner(
                                conexion.getInputStream(), "UTF-8");

                        lector.useDelimiter("\\A");

                        String respuesta = lector.hasNext() ? lector.next() : "";
                        lector.close();

                        JSONObject perfil = new JSONObject(respuesta);

                        String nombre = perfil.getString("nombre");
                        int nivel = perfil.getInt("nivel");
                        int experiencia = perfil.getInt("experiencia");
                        int creditos = perfil.getInt("creditos");

                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                setLoading(false);
                                textViewNombre.setText("Usuario: " + nombre);
                                textViewNivel.setText("Nivel: " + nivel);
                                textViewExperiencia.setText("Experiencia: " + experiencia);
                                textViewCreditos.setText("Créditos: " + creditos);
                            }
                        });

                    } else {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                setLoading(false);
                                Toast.makeText(PerfilActivity.this,
                                        "Error: " + codigo,
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
                    }

                } catch (Exception e) {
                    e.printStackTrace();

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            setLoading(false);
                            Toast.makeText(PerfilActivity.this,
                                    "Error: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
                } finally {
                    if (conexion != null) {
                        conexion.disconnect();
                    }
                }
            }
        }).start();
    }

    private void setLoading(boolean cargando) {
        loadingOverlay.setVisibility(cargando ? View.VISIBLE : View.GONE);
        buttonVolverPerfil.setEnabled(!cargando);
    }
}