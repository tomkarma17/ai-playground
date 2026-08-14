package com.example.ai_playground.springai.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class SpringAiTools {

    @Tool(description = "Returns the current date and time in ISO format")
    public String getCurrentDateTime() {
        return LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    @Tool(description = "Get the current weather forecast for a specified city")
    public String getWeatherForecast(
            @ToolParam(description = "The city name, e.g. London, Bradford, New York") String city) {

        if ("Bradford".equalsIgnoreCase(city)) {
            return "17°C, Partly Cloudy, Light wind";
        } else if ("London".equalsIgnoreCase(city)) {
            return "21°C, Clear Sky";
        }
        return "20°C, Overcast";
    }
}