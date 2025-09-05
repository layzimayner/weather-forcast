package org.example;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class Main {
    public static void main(String[] args) throws Exception {
        String apiKey = "afb6c160d18a42a3927103629250509";
        String[] cities = {"Chisinau", "Madrid", "Kyiv", "Amsterdam"};

        System.out.println("+------------+---------+---------+-----------+-------------+----------------+");
        System.out.println("|   City     | MinTemp | MaxTemp | Humidity% | Wind Speed  | Wind Direction |");
        System.out.println("+------------+---------+---------+-----------+-------------+----------------+");

        for (String city : cities) {
            String urlString = String.format(
                    "https://api.weatherapi.com/v1/forecast.json?key=%s&q=%s&days=2&aqi=no&alerts=no",
                    apiKey, city
            );

            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                response.append(line);
            }
            in.close();
            conn.disconnect();

            JsonObject json = JsonParser.parseString(response.toString()).getAsJsonObject();
            JsonObject forecastDay = json
                    .getAsJsonObject("forecast")
                    .getAsJsonArray("forecastday")
                    .get(1).getAsJsonObject();

            JsonObject day = forecastDay.getAsJsonObject("day");

            double minTemp = day.get("mintemp_c").getAsDouble();
            double maxTemp = day.get("maxtemp_c").getAsDouble();
            double humidity = day.get("avghumidity").getAsDouble();
            double windSpeed = day.get("maxwind_kph").getAsDouble();
            String windDir = json.getAsJsonObject("current").get("wind_dir").getAsString();

            System.out.printf(
                    "| %-10s | %-7.1f | %-7.1f | %-9.1f | %-11.1f | %-14s |%n",
                    city, minTemp, maxTemp, humidity, windSpeed, windDir
            );
        }

        System.out.println("+------------+---------+---------+-----------+-------------+----------------+");
    }
}