package edu.upc.dsa.shooterandroid;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import java.net.URL;
import java.net.HttpURLConnection;
import org.json.JSONObject;
import java.io.OutputStream;
import java.net.Proxy;
import android.content.Intent;
import java.util.Scanner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        EditText editTextUsuario = findViewById(R.id.editTextUsuario);
        EditText editTextPassword = findViewById(R.id.editTextPassword);
        Button buttonRegistrar = findViewById(R.id.buttonRegistrar);
        Button buttonLogin = findViewById(R.id.buttonLogin);
        buttonRegistrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String usuario = editTextUsuario.getText().toString();
                String password = editTextPassword.getText().toString();
                if (usuario.trim().isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Rellena todos los campos", Toast.LENGTH_SHORT).show();
                    return;
                }
                else{
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                URL url = new URL("https://dsa6.upc.edu/dsaApp/auth/register");


                                HttpURLConnection conexion =
                                        (HttpURLConnection) url.openConnection(Proxy.NO_PROXY);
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
                                }

                                final String jugadorId = id;

                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {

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

                                conexion.disconnect();

                            }
                            catch (Exception e) {
                                e.printStackTrace();

                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        Toast.makeText(MainActivity.this,
                                                "Error: " + e.getMessage(),
                                                Toast.LENGTH_LONG).show();
                                    }
                                });
                            }
                        }
                    }).start();
                }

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
                else {
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                URL url = new URL("https://dsa6.upc.edu/dsaApp/auth/login");

                                HttpURLConnection conexion =
                                        (HttpURLConnection) url.openConnection(Proxy.NO_PROXY);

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
                                }

                                final String jugadorId = id;

                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {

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

                                conexion.disconnect();

                            } catch (Exception e) {
                                e.printStackTrace();

                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        Toast.makeText(MainActivity.this,
                                                "Error: " + e.getMessage(),
                                                Toast.LENGTH_LONG).show();
                                    }
                                });
                            }
                        }
                    }).start();
                }
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}