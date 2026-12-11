package edu.upc.dsa.shooterandroid;

import android.content.Intent;
import android.text.Html;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import java.util.Scanner;

public class InventarioActivity extends AppCompatActivity{

    private FrameLayout loadingOverlay;
    Button buttonVolverInventario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventario);

        TextView lblArmas = findViewById(R.id.armaslbl);
        TextView lblGranadas = findViewById(R.id.granadaslbl);
        TextView lblComplementos = findViewById(R.id.complementoslbl);
        

        buttonVolverInventario = findViewById(R.id.buttonVolverInventario);
        loadingOverlay = findViewById(R.id.loadingOverlay);

        String jugadorId = getIntent().getStringExtra("jugadorId");

        buttonVolverInventario.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {finish();}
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
                            "https://dsa6.upc.edu/dsaApp/jugadores/" + jugadorId + "/inventario");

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

                        JSONArray armasArray = perfil.optJSONArray("armas");
                        JSONArray granadasArray = perfil.optJSONArray("granadas");
                        JSONArray complementosArray = perfil.optJSONArray("complementos");

// 1. Armas (nombre, nivelRequerido, damage, ammo, cadencia)
                        StringBuilder armastxt = new StringBuilder("<b><big>ARMAS</big></b><br><br>");
                        if (armasArray != null && armasArray.length() > 0) {
                            for (int i = 0; i < armasArray.length(); i++) {
                                JSONObject arma = armasArray.getJSONObject(i);
                                armastxt.append("• <b>").append(arma.optString("nombre", "Desconocida")).append("</b>")
                                        .append(" <font color='#57606F'>(Nvl. ").append(arma.optInt("nivelRequerido", 0)).append(")</font><br>")
                                        .append("&nbsp;&nbsp;&nbsp;Daño: <b>").append(arma.optInt("damage", 0)).append("</b>")
                                        .append(" &nbsp;|&nbsp; Munición: <b>").append(arma.optInt("ammo", 0)).append("</b>")
                                        .append(" &nbsp;|&nbsp; Cadencia: <b>").append(arma.optInt("cadencia", 0)).append("</b>");
                                if (i < armasArray.length() - 1) armastxt.append("<br><br>");
                            }
                        } else {
                            armastxt.append("<font color='#747D8C'>No tienes armas en el inventario.</font>");
                        }

// 2. Granadas (nombre, cantidad, nivelRequerido, damage, radio, efecto, duracionEfecto)
                        StringBuilder granadastxt = new StringBuilder("<b><big>GRANADAS</big></b><br><br>");
                        if (granadasArray != null && granadasArray.length() > 0) {
                            for (int i = 0; i < granadasArray.length(); i++) {
                                JSONObject granada = granadasArray.getJSONObject(i);
                                granadastxt.append("• <b>").append(granada.optString("nombre", "Desconocida")).append("</b>")
                                        .append(" &nbsp;<font color='#2ED573'><b>(x").append(granada.optInt("cantidad", 1)).append(")</b></font>")
                                        .append(" <font color='#57606F'>(Nvl. ").append(granada.optInt("nivelRequerido", 0)).append(")</font><br>")
                                        .append("&nbsp;&nbsp;&nbsp;Daño: <b>").append(granada.optInt("damage", 0)).append("</b>")
                                        .append(" &nbsp;|&nbsp; Radio: <b>").append(granada.optInt("radio", 0)).append("</b><br>")
                                        .append("&nbsp;&nbsp;&nbsp;Efecto: <b>").append(granada.optString("efecto", "Ninguno")).append("</b>")
                                        .append(" (Duración: <b>").append(granada.optInt("duracionEfecto", 0)).append("s</b>)");
                                if (i < granadasArray.length() - 1) granadastxt.append("<br><br>");
                            }
                        } else {
                            granadastxt.append("<font color='#747D8C'>No tienes granadas.</font>");
                        }

// 3. Complementos (nombre, tipo, nivelRequerido, efecto)
                        StringBuilder complementostxt = new StringBuilder("<b><big>COMPLEMENTOS</big></b><br><br>");
                        if (complementosArray != null && complementosArray.length() > 0) {
                            for (int i = 0; i < complementosArray.length(); i++) {
                                JSONObject comp = complementosArray.getJSONObject(i);
                                complementostxt.append("• <b>").append(comp.optString("nombre", "Desconocido")).append("</b>")
                                        .append(" <font color='#57606F'>[").append(comp.optString("tipo", "")).append(" - Nvl. ")
                                        .append(comp.optInt("nivelRequerido", 0)).append("]</font><br>")
                                        .append("&nbsp;&nbsp;&nbsp;Efecto: ").append(comp.optString("efecto", "Ninguno"));
                                if (i < complementosArray.length() - 1) complementostxt.append("<br><br>");
                            }
                        } else {
                            complementostxt.append("<font color='#747D8C'>No tienes complementos.</font>");
                        }

                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                setLoading(false);
                                lblArmas.setText(Html.fromHtml(armastxt.toString(), Html.FROM_HTML_MODE_LEGACY));
                                lblGranadas.setText(Html.fromHtml(granadastxt.toString(), Html.FROM_HTML_MODE_LEGACY));
                                lblComplementos.setText(Html.fromHtml(complementostxt.toString(), Html.FROM_HTML_MODE_LEGACY));
                            }
                        });

                    } else {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                setLoading(false);
                                Toast.makeText(InventarioActivity.this,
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
                            Toast.makeText(InventarioActivity.this,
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
        buttonVolverInventario.setEnabled(!cargando);
    }

}
