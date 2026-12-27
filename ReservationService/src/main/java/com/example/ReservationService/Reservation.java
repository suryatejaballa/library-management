package com.example.ReservationService;

import java.time.LocalDate;
import jakarta.persistence.*;

@Entity
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private Long bookId;
    private String status;
    private LocalDate expiresOn;

    public Reservation() {}

    public Reservation(String username, Long bookId) {
        this.username = username;
        this.bookId = bookId;
        this.status = "ACTIVE";
        this.expiresOn = LocalDate.now().plusDays(2);
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public Long getBookId() { return bookId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getExpiresOn() { return expiresOn; }
}