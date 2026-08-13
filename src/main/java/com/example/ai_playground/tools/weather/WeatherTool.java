package com.example.ai_playground.tools.weather;

import org.springframework.stereotype.Component;

@Component
public class WeatherTool {

    public String getCurrentWeather(WeatherRequest weatherRequest) {
        if (weatherRequest.location().equalsIgnoreCase("London")) {
            return """
                    {"temperature": "18C", "condition": "Overcast", "humidity": "72%"}
                   """;
        }
        return """
                {"temperature": "22C", "condition": "Sunny", "humidity": "45%"}
               """;
    }

}