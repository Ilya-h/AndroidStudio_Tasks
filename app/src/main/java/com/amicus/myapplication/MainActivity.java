package com.amicus.myapplication;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.format.DateUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.net.HttpURLConnection;
import java.util.Calendar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    EditText editTextCity;
    Button button;
    Button buttonDetails;
    Button buttonShare;
    TextView textView;
    WeatherApi weatherApi;
    String API_KEY = "a7b76e3c606d48effb4e257c3ff96b01";
    WeatherResponse currentWeather;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        editTextCity = findViewById(R.id.editTextCity);
        button = findViewById(R.id.buttonGenerate);
        buttonDetails = findViewById(R.id.buttonDetails);
        buttonShare = findViewById(R.id.buttonShare);
        textView = findViewById(R.id.textviewResult);
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.openweathermap.org/data/2.5/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        weatherApi = retrofit.create(WeatherApi.class);

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String city = editTextCity.getText().toString();
                if (!city.isEmpty()) {
                    getWeather(city);
                }
            }
        });
        buttonDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (currentWeather != null) {
                    showDetailedWeather();
                } else {
                    Toast.makeText(MainActivity.this, "Сначала получите данные о погоде", Toast.LENGTH_SHORT).show();
                }
            }
        });
        buttonShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (currentWeather != null) {
                    shareWeather();
                } else {
                    Toast.makeText(MainActivity.this, "Сначала получите данные о погоде", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void getWeather(String city) {
        Call<WeatherResponse> call = weatherApi.getWeather(city, API_KEY, "metric");
        call.enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(Call<WeatherResponse> call, Response<WeatherResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentWeather = response.body();
                    displayBasicWeather();
                    Toast.makeText(MainActivity.this, "Данные получены успешно!", Toast.LENGTH_SHORT).show();
                } else {
                    textView.setText("Ошибка: " + response.message());
                    currentWeather = null;
                    Toast.makeText(MainActivity.this, "Ошибка получения данных", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<WeatherResponse> call, Throwable t) {
                textView.setText("Сбой: " + t.getMessage());
                currentWeather = null;
                Toast.makeText(MainActivity.this, "Сбой сети", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void displayBasicWeather() {
        if (currentWeather != null && currentWeather.main != null && currentWeather.weather != null && !currentWeather.weather.isEmpty()) {
            String cityName = currentWeather.name != null ? currentWeather.name : editTextCity.getText().toString();
            String result = "Город: " + cityName + "\n" +
                    "Температура: " + currentWeather.main.temp + "°C\n" +
                    "Ощущается как: " + currentWeather.main.feels_like + "°C\n" +
                    "Погода: " + currentWeather.weather.get(0).description + "\n" +
                    "Влажность: " + currentWeather.main.humidity + "%\n" +
                    "Давление: " + currentWeather.main.pressure + " hPa";
            textView.setText(result);
        }
    }

    private void showDetailedWeather() {
        if (currentWeather != null && currentWeather.main != null && currentWeather.weather != null && !currentWeather.weather.isEmpty()) {
            String cityName = currentWeather.name != null ? currentWeather.name : editTextCity.getText().toString();

            StringBuilder detailedInfo = new StringBuilder();
            detailedInfo.append("=== ДЕТАЛЬНАЯ ИНФОРМАЦИЯ ===\n")
                    .append("Город: ").append(cityName).append("\n")
                    .append("Температура: ").append(currentWeather.main.temp).append("°C\n")
                    .append("Ощущается как: ").append(currentWeather.main.feels_like).append("°C\n")
                    .append("Погода: ").append(currentWeather.weather.get(0).main).append("\n")
                    .append("Описание: ").append(currentWeather.weather.get(0).description).append("\n")
                    .append("Влажность: ").append(currentWeather.main.humidity).append("%\n")
                    .append("Давление: ").append(currentWeather.main.pressure).append(" hPa\n");

            if (currentWeather.wind != null) {
                detailedInfo.append("Скорость ветра: ").append(currentWeather.wind.speed).append(" m/s\n");
            } else {
                detailedInfo.append("Скорость ветра: N/A");
            }

            new AlertDialog.Builder(this)
                    .setTitle("Детали погоды")
                    .setMessage(detailedInfo.toString())
                    .setPositiveButton("OK", null)
                    .show();
        } else {
            Toast.makeText(this, "Нет данных для отображения", Toast.LENGTH_SHORT).show();
        }
    }
    private void shareWeather () {
        if (currentWeather != null) {
            String shareText = "Погода в " + editTextCity.getText().toString() + ":\n" +
                    "Температура: " + currentWeather.main.temp + "°C\n" +
                    "Погода: " + currentWeather.weather.get(0).description + "\n" +
                    "Влажность: " + currentWeather.main.humidity + "%";

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Погода в " + editTextCity.getText().toString());
            startActivity(Intent.createChooser(shareIntent, "Поделиться погодой"));
        }
    }
}