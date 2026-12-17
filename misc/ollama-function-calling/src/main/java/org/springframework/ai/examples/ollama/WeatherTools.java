package org.springframework.ai.examples.ollama;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class WeatherTools {

    public record WeatherResponse(
            String city,
            String temperature,
            String condition) {
    }

    @Tool(description = "Get the current weather for a given city")
    public WeatherResponse getWeather(
            @ToolParam(description = "City name, e.g. Atlanta, GA")
            String city) {

        return new WeatherResponse(city, "72°F", "Partly Cloudy");
    }
}