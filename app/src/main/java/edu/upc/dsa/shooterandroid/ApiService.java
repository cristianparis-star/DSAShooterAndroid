package edu.upc.dsa.shooterandroid;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {
    @GET("media")
    Call<List<Video>> getMedia();
}
