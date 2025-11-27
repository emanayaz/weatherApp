package com.example.weatherapp;

import com.example.weatherapp.models.WeatherData;
import com.example.weatherapp.models.ForecastData;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class WeatherService {
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5";
    private static final String API_KEY = "855ae14ec3be07eb343bdda454b63150"; // REPLACE WITH YOUR API KEY
    private final OkHttpClient client;

    public WeatherService() {
        this.client = new OkHttpClient();
    }

    public WeatherData getCurrentWeather(String cityName) throws IOException, JSONException {
        String url = BASE_URL + "/weather?q=" + cityName + "&appid=" + API_KEY;
        Request request = new Request.Builder().url(url).build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                if (response.code() == 404) {
                    throw new IOException("City not found");
                }
                throw new IOException("Network error: " + response.code());
            }

            String responseData = response.body().string();
            JSONObject json = new JSONObject(responseData);
            return WeatherData.fromJson(json);
        }
    }

    public List<ForecastData> getForecast(String cityName) throws IOException, JSONException {
        String url = BASE_URL + "/forecast?q=" + cityName + "&appid=" + API_KEY;
        Request request = new Request.Builder().url(url).build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Network error: " + response.code());
            }

            String responseData = response.body().string();
            JSONObject json = new JSONObject(responseData);
            JSONArray list = json.getJSONArray("list");

            List<ForecastData> forecast = new ArrayList<>();
            // Get forecast for next 3 days (every 24 hours - 8 intervals of 3 hours)
            for (int i = 0; i < list.length() && forecast.size() < 3; i += 8) {
                JSONObject forecastJson = list.getJSONObject(i);
                forecast.add(ForecastData.fromJson(forecastJson));
            }
            return forecast;
        }
    }
}