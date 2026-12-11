package edu.upc.dsa.shooterandroid;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface ApiService {
    @GET("user/{id}/team")
    Call<Team> getTeam(@Path("id") String id);
}
