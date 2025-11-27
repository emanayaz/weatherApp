package com.example.weatherapp.models;

import org.json.JSONException;
import org.json.JSONObject;

public class WeatherData {
    private String cityName;
    private double temperature;
    private String description;
    private int humidity;
    private double windSpeed;
    private String iconCode;
    private double feelsLike;

    public WeatherData(String cityName, double temperature, String description,
                       int humidity, double windSpeed, String iconCode, double feelsLike) {
        this.cityName = cityName;
        this.temperature = temperature;
        this.description = description;
        this.humidity = humidity;
        this.windSpeed = windSpeed;
        this.iconCode = iconCode;
        this.feelsLike = feelsLike;
    }

    public static WeatherData fromJson(JSONObject json) throws JSONException {
        String cityName = json.getString("name");
        JSONObject main = json.getJSONObject("main");
        JSONObject weather = json.getJSONArray("weather").getJSONObject(0);
        JSONObject wind = json.getJSONObject("wind");

        double temp = main.getDouble("temp") - 273.15; // Kelvin to Celsius
        double feelsLike = main.getDouble("feels_like") - 273.15;
        String description = weather.getString("description");
        int humidity = main.getInt("humidity");
        double windSpeed = wind.getDouble("speed");
        String iconCode = weather.getString("icon");

        return new WeatherData(cityName, temp, description, humidity, windSpeed, iconCode, feelsLike);
    }

    // Getters
    public String getCityName() { return cityName; }
    public double getTemperature() { return temperature; }
    public String getDescription() { return description; }
    public int getHumidity() { return humidity; }
    public double getWindSpeed() { return windSpeed; }
    public String getIconCode() { return iconCode; }
    public double getFeelsLike() { return feelsLike; }
}