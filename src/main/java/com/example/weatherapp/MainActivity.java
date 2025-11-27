package com.example.weatherapp;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.weatherapp.adapters.ForecastAdapter;
import com.example.weatherapp.models.WeatherData;
import com.example.weatherapp.models.ForecastData;
import com.squareup.picasso.Picasso;

import org.json.JSONException;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private EditText searchEditText;
    private ImageButton searchButton; // Changed from Button to ImageButton
    private LinearLayout loadingLayout;
    private LinearLayout errorLayout;
    private TextView errorTextView;
    private TextView errorSubtextView;
    private LinearLayout initialLayout;
    private CardView currentWeatherCard;
    private CardView forecastCard;

    // Current Weather Views
    private TextView cityTextView;
    private ImageView weatherIcon;
    private TextView tempTextView;
    private TextView descTextView;
    private TextView feelsLikeTextView;
    private TextView humidityTextView;
    private TextView windTextView;

    // Forecast Views
    private RecyclerView forecastRecyclerView;

    private WeatherService weatherService;
    private ExecutorService executorService;

    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, MMM d", Locale.getDefault());
        return sdf.format(new Date());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Remove action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        initializeViews();
        weatherService = new WeatherService();
        executorService = Executors.newSingleThreadExecutor();
    }

    private void initializeViews() {
        // Search views - FIXED: ImageButton instead of Button
        searchEditText = findViewById(R.id.searchEditText);
        searchButton = findViewById(R.id.searchButton); // This should work now

        // Layout containers
        loadingLayout = findViewById(R.id.loadingLayout);
        errorLayout = findViewById(R.id.errorLayout);
        errorTextView = findViewById(R.id.errorTextView);
        errorSubtextView = findViewById(R.id.errorSubtextView);
        initialLayout = findViewById(R.id.initialLayout);
        currentWeatherCard = findViewById(R.id.currentWeatherCard);
        forecastCard = findViewById(R.id.forecastCard);

        // Current weather views
        cityTextView = findViewById(R.id.cityTextView);
        weatherIcon = findViewById(R.id.weatherIcon);
        tempTextView = findViewById(R.id.tempTextView);
        descTextView = findViewById(R.id.descTextView);
        feelsLikeTextView = findViewById(R.id.feelsLikeTextView);
        humidityTextView = findViewById(R.id.humidityTextView);
        windTextView = findViewById(R.id.windTextView);

        // Forecast views
        forecastRecyclerView = findViewById(R.id.forecastRecyclerView);
        forecastRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Set up search button click listener
        searchButton.setOnClickListener(v -> searchWeather());

        // Set up search on keyboard enter
        searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            searchWeather();
            return true;
        });
    }

    private void searchWeather() {
        String cityName = searchEditText.getText().toString().trim();
        if (!cityName.isEmpty()) {
            // Hide keyboard
            hideKeyboard();
            showLoading();

            // Use ExecutorService instead of deprecated AsyncTask
            executorService.execute(() -> {
                try {
                    WeatherData weather = weatherService.getCurrentWeather(cityName);
                    List<ForecastData> forecast = weatherService.getForecast(cityName);

                    runOnUiThread(() -> showWeatherData(weather, forecast));

                } catch (IOException | JSONException e) {
                    runOnUiThread(() -> {
                        String errorMessage = e.getMessage();
                        if (errorMessage != null && errorMessage.contains("City not found")) {
                            showError("City not found", "Please check the city name and try again");
                        } else if (errorMessage != null && errorMessage.contains("Network error")) {
                            showError("Network error", "Please check your internet connection");
                        } else {
                            showError("Error", "Failed to fetch weather data");
                        }
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        showError("Error", "Something went wrong. Please try again.");
                    });
                }
            });
        }
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null && searchEditText.getWindowToken() != null) {
            imm.hideSoftInputFromWindow(searchEditText.getWindowToken(), 0);
        }
    }

    private void showLoading() {
        loadingLayout.setVisibility(View.VISIBLE);
        errorLayout.setVisibility(View.GONE);
        initialLayout.setVisibility(View.GONE);
        currentWeatherCard.setVisibility(View.GONE);
        forecastCard.setVisibility(View.GONE);
    }

    private void showError(String message, String subMessage) {
        loadingLayout.setVisibility(View.GONE);
        errorLayout.setVisibility(View.VISIBLE);
        initialLayout.setVisibility(View.GONE);
        currentWeatherCard.setVisibility(View.GONE);
        forecastCard.setVisibility(View.GONE);

        errorTextView.setText(message);
        errorSubtextView.setText(subMessage);
    }

    private void showWeatherData(WeatherData weather, List<ForecastData> forecast) {
        loadingLayout.setVisibility(View.GONE);
        errorLayout.setVisibility(View.GONE);
        initialLayout.setVisibility(View.GONE);
        currentWeatherCard.setVisibility(View.VISIBLE);
        forecastCard.setVisibility(View.VISIBLE);

        // Set current weather data
        cityTextView.setText(weather.getCityName());
        tempTextView.setText(String.format("%.0f°", weather.getTemperature()));
        descTextView.setText(capitalizeFirstLetter(weather.getDescription()));
        feelsLikeTextView.setText(String.format("%.0f°", weather.getFeelsLike()));
        humidityTextView.setText(String.format("%d%%", weather.getHumidity()));
        windTextView.setText(String.format("%.1f m/s", weather.getWindSpeed()));

        // Load weather icon
        String iconUrl = "https://openweathermap.org/img/wn/" + weather.getIconCode() + "@2x.png";
        Picasso.get().load(iconUrl).into(weatherIcon);

        // Set up forecast
        ForecastAdapter adapter = new ForecastAdapter(forecast);
        forecastRecyclerView.setAdapter(adapter);

        TextView dateTextView = findViewById(R.id.dateTextView);
        dateTextView.setText(getCurrentDate());
    }

    private String capitalizeFirstLetter(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}