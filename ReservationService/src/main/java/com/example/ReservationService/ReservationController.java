package com.example.ReservationService;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/reservations")
public class ReservationController {
    private final ReservationRepository repo;
    private final RestClient books = RestClient.create("http://localhost:8085");

    public ReservationController(ReservationRepository repo) {
        this.repo = repo;
    }

    public record Request(String username, Long bookId) {}

    @PostMapping
    public Reservation reserve(@RequestBody Request r) {
        books.put().uri("/books/{id}/hold", r.bookId()).retrieve().toBodilessEntity();
        return repo.save(new Reservation(r.username(), r.bookId()));
    }

    @GetMapping
    public List<Reservation> all() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Reservation one(@PathVariable("id") Long id) {
        return repo.findById(id).orElseThrow();
    }

    @PutMapping("/{id}/complete")
    public Reservation complete(@PathVariable("id") Long id) {
        Reservation res = repo.findById(id).orElseThrow();
        res.setStatus("COMPLETED");
        return repo.save(res);
    }

    @PutMapping("/{id}/cancel")
    public Reservation cancel(@PathVariable("id") Long id) {
        Reservation res = repo.findById(id).orElseThrow();
        if (res.getStatus().equals("ACTIVE")) {
            books.put().uri("/books/{id}/release", res.getBookId()).retrieve().toBodilessEntity();
            res.setStatus("CANCELLED");
        }
        return repo.save(res);
    }
}