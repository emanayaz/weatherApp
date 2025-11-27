package com.example.weatherapp.models;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ForecastData {
    private String date;
    private double minTemp;
    private double maxTemp;
    private String description;
    private String iconCode;

    public ForecastData(String date, double minTemp, double maxTemp, String description, String iconCode) {
        this.date = date;
        this.minTemp = minTemp;
        this.maxTemp = maxTemp;
        this.description = description;
        this.iconCode = iconCode;
    }

    public static ForecastData fromJson(JSONObject json) throws JSONException {
        long timestamp = json.getLong("dt") * 1000;
        Date date = new Date(timestamp);
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE", Locale.getDefault());
        String dayName = sdf.format(date);

        JSONObject main = json.getJSONObject("main");
        JSONObject weather = json.getJSONArray("weather").getJSONObject(0);

        double minTemp = main.getDouble("temp_min") - 273.15;
        double maxTemp = main.getDouble("temp_max") - 273.15;
        String description = weather.getString("description");
        String iconCode = weather.getString("icon");

        return new ForecastData(dayName, minTemp, maxTemp, description, iconCode);
    }

    // Getters
    public String getDate() { return date; }
    public double getMinTemp() { return minTemp; }
    public double getMaxTemp() { return maxTemp; }
    public String getDescription() { return description; }
    public String getIconCode() { return iconCode; }
}