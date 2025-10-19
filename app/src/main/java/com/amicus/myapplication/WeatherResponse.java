package com.amicus.myapplication;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by sizik on 25.09.2025.
 */
public class WeatherResponse {
    @SerializedName("main")
    Main main;
    @SerializedName("weather")
    List<Weather> weather;
    @SerializedName("wind")
    Wind wind;
    @SerializedName("name")
    public String name;
    public class Main {
        @SerializedName("temp")
        float temp;
        @SerializedName("feels_like")
        float feels_like;
        @SerializedName("pressure")
        float pressure;
        @SerializedName("humidity")
        float humidity;
    }

    public class Weather {
        @SerializedName("main")
        String main;
        @SerializedName("description")
        String description;
    }

    public class Wind {
        @SerializedName("speed")
        float speed;
    }
}
