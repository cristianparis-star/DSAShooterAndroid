package edu.upc.dsa.shooterandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import java.util.Scanner;

public class MainActivity extends AppCompatActivity {

    private FrameLayout loadingOverlay;
    private EditText editTextUsuario;
    private EditText editTextPassword;
    private Button buttonRegistrar;
    private Button buttonLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        editTextUsuario = findViewById(R.id.editTextUsuario);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonRegistrar = findViewById(R.id.buttonRegistrar);
        buttonLogin = findViewById(R.id.buttonLogin);
        loadingOverlay = findViewById(R.id.loadingOverlay);

        buttonRegistrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String usuario = editTextUsuario.getText().toString();
                String password = editTextPassword.getText().toString();

                if (usuario.trim().isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this,
                            "Rellena todos los campos", Toast.LENGTH_SHORT).show();
                    return;
                }

                setLoading(true);

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        HttpURLConnection conexion = null;
                        try {
                            URL url = new URL("https://dsa6.upc.edu/dsaApp/auth/register");

                            conexion = (HttpURLConnection) url.openConnection(Proxy.NO_PROXY);
                            conexion.setConnectTimeout(5000);
                            conexion.setReadTimeout(5000);

                            conexion.setRequestMethod("POST");
                            conexion.setRequestProperty("Content-Type", "application/json");
                            conexion.setDoOutput(true);

                            JSONObject datos = new JSONObject();
                            datos.put("usuario", usuario);
                            datos.put("password", password);

                            OutputStream salida = conexion.getOutputStream();
                            salida.write(datos.toString().getBytes("UTF-8"));
                            salida.close();

                            int codigo = conexion.getResponseCode();
                            String id = null;

                            if (codigo == 201) {
                                Scanner lector = new Scanner(conexion.getInputStream(), "UTF-8");
                                lector.useDelimiter("\\A");

                                String respuesta = lector.hasNext() ? lector.next() : "";
                                lector.close();

                                id = new JSONObject(respuesta).getString("id");
                                // Guardamos el jugador para que el splash entre directo la próxima vez.
                                getSharedPreferences(SplashActivity.PREFS, MODE_PRIVATE).edit()
                                        .putString(SplashActivity.CLAVE_JUGADOR_ID, id)
                                        .apply();
                            }

                            final String jugadorId = id;

                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    setLoading(false);

                                    if (codigo == 201) {
                                        Toast.makeText(MainActivity.this,
                                                "Registro correcto", Toast.LENGTH_SHORT).show();

                                        Intent intent = new Intent(
                                                MainActivity.this, MenuActivity.class);

                                        intent.putExtra("jugadorId", jugadorId);
                                        startActivity(intent);

                                    } else {
                                        Toast.makeText(MainActivity.this,
                                                "Error: " + codigo, Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });

                        } catch (Exception e) {
                            e.printStackTrace();

                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    setLoading(false);
                                    Toast.makeText(MainActivity.this,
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
        });

        buttonLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String usuario = editTextUsuario.getText().toString();
                String password = editTextPassword.getText().toString();

                if (usuario.trim().isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this,
                            "Rellena todos los campos", Toast.LENGTH_SHORT).show();
                    return;
                }

                setLoading(true);

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        HttpURLConnection conexion = null;
                        try {
                            URL url = new URL("https://dsa6.upc.edu/dsaApp/auth/login");

                            conexion = (HttpURLConnection) url.openConnection(Proxy.NO_PROXY);
                            conexion.setConnectTimeout(5000);
                            conexion.setReadTimeout(5000);

                            conexion.setRequestMethod("POST");
                            conexion.setRequestProperty("Content-Type", "application/json");
                            conexion.setDoOutput(true);

                            JSONObject datos = new JSONObject();
                            datos.put("usuario", usuario);
                            datos.put("password", password);

                            OutputStream salida = conexion.getOutputStream();
                            salida.write(datos.toString().getBytes("UTF-8"));
                            salida.close();

                            int codigo = conexion.getResponseCode();
                            String id = null;

                            if (codigo == 200) {
                                Scanner lector = new Scanner(conexion.getInputStream(), "UTF-8");
                                lector.useDelimiter("\\A");

                                String respuesta = lector.hasNext() ? lector.next() : "";
                                lector.close();

                                id = new JSONObject(respuesta).getString("id");
                                // Guardamos el jugador para que el splash entre directo la próxima vez.
                                getSharedPreferences(SplashActivity.PREFS, MODE_PRIVATE).edit()
                                        .putString(SplashActivity.CLAVE_JUGADOR_ID, id)
                                        .apply();
                            }

                            final String jugadorId = id;

                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    setLoading(false);

                                    if (codigo == 200) {
                                        Toast.makeText(MainActivity.this,
                                                "Inicio de sesión correcto",
                                                Toast.LENGTH_SHORT).show();

                                        Intent intent = new Intent(
                                                MainActivity.this, MenuActivity.class);

                                        intent.putExtra("jugadorId", jugadorId);
                                        startActivity(intent);

                                    } else if (codigo == 401) {
                                        Toast.makeText(MainActivity.this,
                                                "Usuario o contraseña incorrectos",
                                                Toast.LENGTH_SHORT).show();

                                    } else {
                                        Toast.makeText(MainActivity.this,
                                                "Error: " + codigo,
                                                Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });

                        } catch (Exception e) {
                            e.printStackTrace();

                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    setLoading(false);
                                    Toast.makeText(MainActivity.this,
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
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void setLoading(boolean cargando) {
        loadingOverlay.setVisibility(cargando ? View.VISIBLE : View.GONE);
        buttonRegistrar.setEnabled(!cargando);
        buttonLogin.setEnabled(!cargando);
        editTextUsuario.setEnabled(!cargando);
        editTextPassword.setEnabled(!cargando);
    }
}