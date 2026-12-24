package com.example.todoapp.api;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import com.example.todoapp.api.WeatherClient.DailyWeather;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WeatherApiController {
    private final WeatherClient weatherClient;

    public WeatherApiController(WeatherClient weatherClient) {
        this.weatherClient = weatherClient;
    }

    @GetMapping(path = "/api/weather", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<LocalDate, DailyWeather>> list(
            @RequestParam(name = "from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        Optional<Map<LocalDate, DailyWeather>> result = weatherClient.fetchWeather();
        if (result.isEmpty()) {
            return ResponseEntity.ok().header("X-Weather-Unavailable", "true").body(Map.of());
        }

        Map<LocalDate, DailyWeather> weather = new LinkedHashMap<>();
        result.get().forEach((date, forecast) -> {
            if ((from == null || !date.isBefore(from)) && (to == null || !date.isAfter(to))) {
                weather.put(date, forecast);
            }
        });
        return ResponseEntity.ok(weather);
    }
}
