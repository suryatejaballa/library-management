package com.example.FineService;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/fines")
public class FineController {
    private final RestClient issues = RestClient.create("http://localhost:8086");

    public record Issue(Long id, String username, LocalDate dueDate, LocalDate returnDate) {}
    public record Fine(Long issueId, String username, long daysLate, long amount) {}

    @GetMapping("/{issueId}")
    public Fine one(@PathVariable("issueId") Long issueId) {
        Issue i = issues.get().uri("/issues/{id}", issueId).retrieve().body(Issue.class);
        return calculate(i);
    }

    @GetMapping
    public List<Fine> overdue() {
        Issue[] all = issues.get().uri("/issues").retrieve().body(Issue[].class);
        return Arrays.stream(all).map(this::calculate).filter(f -> f.amount() > 0).toList();
    }

    @GetMapping("/user/{username}")
    public List<Fine> byUser(@PathVariable("username") String username) {
        return overdue().stream().filter(f -> f.username().equals(username)).toList();
    }

    private Fine calculate(Issue i) {
        LocalDate end = i.returnDate() != null ? i.returnDate() : LocalDate.now();
        long days = Math.max(0, ChronoUnit.DAYS.between(i.dueDate(), end));
        return new Fine(i.id(), i.username(), days, days * 5);
    }
}