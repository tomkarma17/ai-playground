package com.example.ai_playground.langchain.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class DateTimeAndWeatherTools {

    @Tool("Returns the current date and time in ISO format")
    public String getCurrentDateTime() {
        return LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    @Tool("Get the current weather forecast for a specified city")
    public String getWeatherForecast(
            @P("The city name, e.g. London, Sheffield, New York") String city) {
        if (city.equalsIgnoreCase("Sheffield")) {
            return "17°C, Partly Cloudy, Light wind";
        } else if (city.equalsIgnoreCase("London")) {
            return "21°C, Clear Sky";
        }
        return "20°C, Overcast";
    }
}