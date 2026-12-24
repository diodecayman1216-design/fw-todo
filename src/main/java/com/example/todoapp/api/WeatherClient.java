package com.example.todoapp.api;

import java.net.URI;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class WeatherClient {
    private static final URI TOKYO_FORECAST = URI.create("https://api.open-meteo.com/v1/forecast"
            + "?latitude=35.6895&longitude=139.6917&daily=weather_code,temperature_2m_max,temperature_2m_min"
            + "&timezone=Asia%2FTokyo&forecast_days=7");

    private final RestClient restClient;

    public WeatherClient() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(3000);
        requestFactory.setReadTimeout(5000);
        restClient = RestClient.builder().requestFactory(requestFactory).build();
    }

    public Optional<Map<LocalDate, DailyWeather>> fetchWeather() {
        try {
            Forecast forecast = restClient.get().uri(TOKYO_FORECAST).retrieve().body(Forecast.class);
            if (forecast == null || forecast.daily() == null) {
                return Optional.empty();
            }

            DailyValues daily = forecast.daily();
            if (!daily.hasAlignedValues()) {
                return Optional.empty();
            }

            Map<LocalDate, DailyWeather> weather = new LinkedHashMap<>();
            for (int index = 0; index < daily.time().size(); index++) {
                LocalDate date = daily.time().get(index);
                Integer code = daily.weatherCodes().get(index);
                Double high = daily.highs().get(index);
                Double low = daily.lows().get(index);
                if (date != null && code != null && high != null && low != null) {
                    weather.put(date, new DailyWeather(labelFor(code), high, low));
                }
            }
            return weather.isEmpty() ? Optional.empty() : Optional.of(weather);
        } catch (RestClientException exception) {
            return Optional.empty();
        }
    }

    private String labelFor(int code) {
        return switch (code) {
            case 0, 1 -> "晴れ";
            case 2, 3 -> "くもり";
            case 45, 48 -> "霧";
            case 51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> "雨";
            case 71, 73, 75, 77, 85, 86 -> "雪";
            case 95, 96, 97, 99 -> "雷雨";
            default -> "天気不明";
        };
    }

    public record DailyWeather(String summary, double high, double low) {}

    private record Forecast(DailyValues daily) {}

    private record DailyValues(
            List<LocalDate> time,
            @JsonProperty("weather_code") List<Integer> weatherCodes,
            @JsonProperty("temperature_2m_max") List<Double> highs,
            @JsonProperty("temperature_2m_min") List<Double> lows) {

        boolean hasAlignedValues() {
            return time != null && weatherCodes != null && highs != null && lows != null
                    && time.size() == weatherCodes.size() && time.size() == highs.size() && time.size() == lows.size();
        }
    }
}
