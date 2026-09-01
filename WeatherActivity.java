package com.igap.electrago.User;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.igap.electrago.R;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.net.URL;

public class WeatherActivity extends AppCompatActivity {

    EditText etCity;
    Button btnGetWeather;
    TextView txtResult;


    String API_KEY = "95d94ea50dff7651a708fd0a045b7648";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather);

        etCity = findViewById(R.id.etCity);
        btnGetWeather = findViewById(R.id.btnGetWeather);
        txtResult = findViewById(R.id.txtResult);

        btnGetWeather.setOnClickListener(v -> {
            String city = etCity.getText().toString().trim();

            if (city.isEmpty()) {
                Toast.makeText(this, "Enter city name", Toast.LENGTH_SHORT).show();
            } else {
                fetchWeather(city);
            }
        });
    }

    private void fetchWeather(String city)
    {
        new Thread(() -> {
            try {
                String encodedCity = URLEncoder.encode(city, "UTF-8");

                String urlStr =
                        "https://api.openweathermap.org/data/2.5/weather?q="
                                + encodedCity + "&units=metric&appid=" + API_KEY;

                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                int responseCode = conn.getResponseCode();
                if (responseCode != 200) {
                    runOnUiThread(() ->
                            Toast.makeText(this, "City not found or API error", Toast.LENGTH_SHORT).show());
                    return;
                }

                BufferedReader reader =
                        new BufferedReader(new InputStreamReader(conn.getInputStream()));

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JSONObject json = new JSONObject(response.toString());
                JSONObject main = json.getJSONObject("main");
                double temp = main.getDouble("temp");
                int humidity = main.getInt("humidity");

                String condition =
                        json.getJSONArray("weather")
                                .getJSONObject(0)
                                .getString("description");

                runOnUiThread(() -> {
                    txtResult.setText(
                            "City: " + city +
                                    "\nTemperature: " + temp + "°C" +
                                    "\nHumidity: " + humidity + "%" +
                                    "\nCondition: " + condition
                    );
                });

            } catch (Exception e)
            {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }
}
