package com.example.IssueService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/issues")
public class IssueController {
    private final IssueRepository repo;
    private final RestClient books = RestClient.create("http://localhost:8085");
    private final RestClient reservations = RestClient.create("http://localhost:8084");

    public IssueController(IssueRepository repo) {
        this.repo = repo;
    }

    public record Request(String username, Long bookId, Long reservationId) {}
    public record Reservation(String username, Long bookId, String status, LocalDate expiresOn) {}

    @PostMapping
    public Issue issue(@RequestBody Request r) {
        if (r.reservationId() == null) {
            books.put().uri("/books/{id}/hold", r.bookId()).retrieve().toBodilessEntity();
            return repo.save(new Issue(r.username(), r.bookId()));
        }
        Reservation res = reservations.get().uri("/reservations/{id}", r.reservationId())
                .retrieve().body(Reservation.class);
        if (!res.status().equals("ACTIVE") || res.expiresOn().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Reservation not valid");
        }
        reservations.put().uri("/reservations/{id}/complete", r.reservationId())
                .retrieve().toBodilessEntity();
        return repo.save(new Issue(res.username(), res.bookId()));
    }

    @PutMapping("/{id}/return")
    public Issue giveBack(@PathVariable("id") Long id) {
        Issue issue = repo.findById(id).orElseThrow();
        if (issue.getReturnDate() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already returned");
        }
        books.put().uri("/books/{id}/release", issue.getBookId()).retrieve().toBodilessEntity();
        issue.setReturnDate(LocalDate.now());
        return repo.save(issue);
    }

    @GetMapping
    public List<Issue> all() {
        return repo.findAll();
    }

    @GetMapping("/report")
    public Map<String, Long> report() {
        List<Issue> all = repo.findAll();
        long returned = all.stream().filter(i -> i.getReturnDate() != null).count();
        long overdue = all.stream().filter(i -> i.getReturnDate() == null
                && i.getDueDate().isBefore(LocalDate.now())).count();
        return Map.of("totalIssued", (long) all.size(), "returned", returned,
                "notReturned", all.size() - returned, "overdue", overdue);
    }

    @GetMapping("/{id}")
    public Issue one(@PathVariable("id") Long id) {
        return repo.findById(id).orElseThrow();
    }
}