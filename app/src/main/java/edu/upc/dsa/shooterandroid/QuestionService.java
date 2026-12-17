package edu.upc.dsa.shooterandroid;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface QuestionService {

    @POST("question")
    Call<Void> enviarConsulta(@Body Question consulta);
}
