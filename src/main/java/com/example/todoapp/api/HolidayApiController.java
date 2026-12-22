package com.example.todoapp.api;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HolidayApiController {
    private final HolidayClient holidayClient;

    public HolidayApiController(HolidayClient holidayClient) {
        this.holidayClient = holidayClient;
    }

    @GetMapping(path = "/api/holidays", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, String> list(
            @RequestParam(name = "from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        Map<String, String> holidays = holidayClient.fetchHolidays();
        if (from == null && to == null) {
            return holidays;
        }

        Map<String, String> filteredHolidays = new LinkedHashMap<>();
        for (Map.Entry<String, String> holiday : holidays.entrySet()) {
            LocalDate date = LocalDate.parse(holiday.getKey());
            if ((from == null || !date.isBefore(from)) && (to == null || !date.isAfter(to))) {
                filteredHolidays.put(holiday.getKey(), holiday.getValue());
            }
        }
        return filteredHolidays;
    }
}
