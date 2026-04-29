package com.lendit.p2.controller;

import com.lendit.p2.dto.CreateReservationRequest;
import com.lendit.p2.dto.ReservationDto;
import com.lendit.p2.service.AuthService;
import com.lendit.p2.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final AuthService authService;

    public ReservationController(ReservationService reservationService, AuthService authService) {
        this.reservationService = reservationService;
        this.authService = authService;
    }

    @GetMapping("/me")
    public List<ReservationDto> mine(@RequestHeader("Authorization") String auth) {
        return reservationService.getUserReservations(authService.validateToken(auth));
    }

    @PostMapping
    public ReservationDto create(@Valid @RequestBody CreateReservationRequest req,
                                 @RequestHeader("Authorization") String auth) {
        return reservationService.reserve(authService.validateToken(auth), req.bookId());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long id,
                                       @RequestHeader("Authorization") String auth) {
        reservationService.cancel(authService.validateToken(auth), id);
        return ResponseEntity.noContent().build();
    }
}
