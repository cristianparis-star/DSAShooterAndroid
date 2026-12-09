
package edu.upc.dsa.shooterandroid;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;

public class TiendaActivity extends AppCompatActivity {

    private final String servidor = "https://dsa6.upc.edu/dsaApp/";

    private String jugadorId;
    private TextView textViewCatalogo;
    private TextView textViewResultado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tienda);

        Button buttonCatalogo = findViewById(R.id.buttonCatalogo);
        Button buttonComprar = findViewById(R.id.buttonComprar);
        EditText editTextProducto = findViewById(R.id.editTextProducto);

        textViewCatalogo = findViewById(R.id.textViewCatalogo);
        textViewResultado = findViewById(R.id.textViewResultado);

        // obtenemos el id del jugador registrado
        jugadorId = getIntent().getStringExtra("jugadorId");

        Button buttonVolver = findViewById(R.id.buttonVolver);

        buttonVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        buttonCatalogo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cargarCatalogo();
            }
        });

        buttonComprar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String producto = editTextProducto.getText().toString().trim();

                if (producto.isEmpty()) {
                    Toast.makeText(TiendaActivity.this,
                            "Escribe un producto",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                if (jugadorId == null) {
                    Toast.makeText(TiendaActivity.this,
                            "No hay jugador registrado",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                comprar(producto);
            }
        });
    }

    // consulta los productos del servidor
    private void cargarCatalogo() {

        new Thread(new Runnable() {
            @Override
            public void run() {

                HttpURLConnection conexion = null;

                try {
                    URL url = new URL(servidor + "tienda/catalogo");

                    conexion = (HttpURLConnection)
                            url.openConnection(Proxy.NO_PROXY);

                    conexion.setRequestMethod("GET");
                    conexion.setConnectTimeout(5000);
                    conexion.setReadTimeout(5000);

                    int codigo = conexion.getResponseCode();

                    if (codigo == 200) {

                        String respuesta = leerRespuesta(conexion.getInputStream());
                        JSONObject catalogo = new JSONObject(respuesta);

                        StringBuilder texto = new StringBuilder();

                        añadirProductos(texto, "ARMAS",
                                catalogo.optJSONArray("armas"));

                        añadirProductos(texto, "GRANADAS",
                                catalogo.optJSONArray("granadas"));

                        añadirProductos(texto, "COMPLEMENTOS",
                                catalogo.optJSONArray("complementos"));

                        mostrarCatalogo(texto.toString());

                    } else {
                        mostrarMensaje("Error al consultar: " + codigo);
                    }

                } catch (Exception e) {
                    mostrarMensaje("Error: " + e.getMessage());

                } finally {
                    if (conexion != null) {
                        conexion.disconnect();
                    }
                }
            }
        }).start();
    }

    // convierte los productos a texto para mostrarlos
    private void añadirProductos(StringBuilder texto,
                                 String categoria, JSONArray productos) {

        texto.append(categoria).append("\n");

        if (productos != null) {
            for (int i = 0; i < productos.length(); i++) {

                JSONObject producto = productos.optJSONObject(i);

                if (producto != null) {
                    texto.append(producto.optString("nombre"));
                    texto.append(" - ");
                    texto.append(producto.optInt("precio"));
                    texto.append(" créditos");
                    texto.append(" (nivel ");
                    texto.append(producto.optInt("nivelRequerido"));
                    texto.append(")\n");
                }
            }
        }

        texto.append("\n");
    }

    // realiza una compra
    private void comprar(String producto) {

        new Thread(new Runnable() {
            @Override
            public void run() {

                HttpURLConnection conexion = null;

                try {
                    URL url = new URL(servidor + "tienda/comprar");

                    conexion = (HttpURLConnection)
                            url.openConnection(Proxy.NO_PROXY);

                    conexion.setRequestMethod("POST");
                    conexion.setRequestProperty("Content-Type",
                            "application/json");
                    conexion.setDoOutput(true);
                    conexion.setConnectTimeout(5000);
                    conexion.setReadTimeout(5000);

                    JSONObject datos = new JSONObject();

                    datos.put("jugadorId", jugadorId);
                    datos.put("itemId", producto);
                    datos.put("cantidad", 1);

                    OutputStream salida = conexion.getOutputStream();
                    salida.write(datos.toString().getBytes("UTF-8"));
                    salida.close();

                    int codigo = conexion.getResponseCode();

                    if (codigo == 200) {

                        String respuesta = leerRespuesta(conexion.getInputStream());
                        JSONObject perfil = new JSONObject(respuesta);

                        mostrarMensaje("Compra correcta. Créditos: "
                                + perfil.optInt("creditos"));

                    } else {
                        mostrarMensaje("Compra rechazada. Error: " + codigo);
                    }

                } catch (Exception e) {
                    mostrarMensaje("Error: " + e.getMessage());

                } finally {
                    if (conexion != null) {
                        conexion.disconnect();
                    }
                }
            }
        }).start();
    }

    // lee el texto que devuelve el servidor
    private String leerRespuesta(InputStream entrada) throws Exception {

        BufferedReader lector = new BufferedReader(
                new InputStreamReader(entrada, "UTF-8"));

        StringBuilder respuesta = new StringBuilder();
        String linea;

        while ((linea = lector.readLine()) != null) {
            respuesta.append(linea);
        }

        lector.close();

        return respuesta.toString();
    }

    // actualiza el texto del catálogo
    private void mostrarCatalogo(String texto) {

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                textViewCatalogo.setText(texto);
            }
        });
    }

    // muestra los resultados desde el hilo principal
    private void mostrarMensaje(String mensaje) {

        runOnUiThread(new Runnable() {
            @Override
            public void run() {

                textViewResultado.setText(mensaje);

                Toast.makeText(TiendaActivity.this,
                        mensaje, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
