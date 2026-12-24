package com.example.todoapp;

import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class CalendarController {
    @GetMapping("/calendar")
    public String calendar(@RequestParam(name = "year", required = false) Integer year,
            @RequestParam(name = "month", required = false) Integer month,
            @RequestParam(name = "date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date, Model model) {
        LocalDate referenceDate = date == null ? LocalDate.now() : date;
        YearMonth referenceMonth = YearMonth.from(referenceDate);
        YearMonth displayedMonth;
        YearMonth previousMonth;
        YearMonth nextMonth;
        try {
            displayedMonth = YearMonth.of(year == null ? referenceMonth.getYear() : year,
                    month == null ? referenceMonth.getMonthValue() : month);
            previousMonth = displayedMonth.minusMonths(1);
            nextMonth = displayedMonth.plusMonths(1);
        } catch (DateTimeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "年または月が範囲外です", exception);
        }

        LocalDate firstDay = displayedMonth.atDay(1);
        LocalDate lastDay = displayedMonth.atEndOfMonth();
        int leadingEmptyCells = firstDay.getDayOfWeek().getValue() % 7;
        List<List<LocalDate>> weeks = new ArrayList<>();
        for (int weekStart = 1 - leadingEmptyCells; weekStart <= lastDay.getDayOfMonth(); weekStart += 7) {
            List<LocalDate> week = new ArrayList<>(7);
            for (int day = weekStart; day < weekStart + 7; day++) {
                week.add(day >= 1 && day <= lastDay.getDayOfMonth() ? displayedMonth.atDay(day) : null);
            }
            weeks.add(week);
        }

        model.addAttribute("displayedMonth", displayedMonth);
        model.addAttribute("previousMonth", previousMonth);
        model.addAttribute("nextMonth", nextMonth);
        model.addAttribute("weekView", false);
        model.addAttribute("referenceDate", displayedMonth.equals(referenceMonth) ? referenceDate : firstDay);
        return renderCalendar(model, firstDay, lastDay, weeks);
    }

    @GetMapping(path = "/calendar", params = "view=week")
    public String week(@RequestParam(name = "date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date, Model model) {
        LocalDate referenceDate = date == null ? LocalDate.now() : date;
        LocalDate firstDay;
        LocalDate lastDay;
        LocalDate previousWeek;
        LocalDate nextWeek;
        try {
            firstDay = referenceDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
            lastDay = firstDay.plusDays(6);
            previousWeek = referenceDate.minusWeeks(1);
            nextWeek = referenceDate.plusWeeks(1);
        } catch (DateTimeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "日付が範囲外です", exception);
        }

        List<LocalDate> days = firstDay.datesUntil(firstDay.plusWeeks(1)).toList();
        model.addAttribute("weekView", true);
        model.addAttribute("referenceDate", referenceDate);
        model.addAttribute("previousWeek", previousWeek);
        model.addAttribute("nextWeek", nextWeek);
        return renderCalendar(model, firstDay, lastDay, List.of(days));
    }

    private String renderCalendar(Model model, LocalDate firstDay, LocalDate lastDay, List<List<LocalDate>> weeks) {
        model.addAttribute("firstDay", firstDay);
        model.addAttribute("lastDay", lastDay);
        model.addAttribute("weeks", weeks);
        return "calendar";
    }
}
