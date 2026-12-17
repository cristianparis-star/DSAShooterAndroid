package edu.upc.dsa.shooterandroid;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class QuestionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_question);

        EditText editTextTitulo = findViewById(R.id.editTextTitulo);
        EditText editTextMensaje = findViewById(R.id.editTextMensaje);
        EditText editTextSender = findViewById(R.id.editTextSender);
        Button buttonEnviarConsulta = findViewById(R.id.buttonEnviarConsulta);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:8080/dsaApp/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        QuestionService service = retrofit.create(QuestionService.class);

        buttonEnviarConsulta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String fecha = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                        .format(new Date());

                Question consulta = new Question(
                        fecha,
                        editTextTitulo.getText().toString(),
                        editTextMensaje.getText().toString(),
                        editTextSender.getText().toString());

                service.enviarConsulta(consulta).enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(QuestionActivity.this,
                                    "Consulta enviada", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(QuestionActivity.this,
                                    "Error: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Toast.makeText(QuestionActivity.this,
                                "Error de conexión", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }
}
