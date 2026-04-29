package com.lendit.p2.controller;

import com.lendit.p2.dto.CreateDonationRequest;
import com.lendit.p2.dto.DonationDto;
import com.lendit.p2.model.User;
import com.lendit.p2.service.AuthService;
import com.lendit.p2.service.DonationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/donations")
public class DonationController {

    private final DonationService donationService;
    private final AuthService authService;

    public DonationController(DonationService donationService, AuthService authService) {
        this.donationService = donationService;
        this.authService = authService;
    }

    @PostMapping
    public DonationDto submit(@Valid @RequestBody CreateDonationRequest req,
                              @RequestHeader("Authorization") String auth) {
        return donationService.submit(authService.validateToken(auth), req);
    }

    @GetMapping("/mine")
    public List<DonationDto> mine(@RequestHeader("Authorization") String auth) {
        return donationService.myDonations(authService.validateToken(auth));
    }

    // ---- Staff endpoints ----

    @GetMapping
    public List<DonationDto> pending(@RequestHeader("Authorization") String auth) {
        authService.requireRole(auth, User.Role.STAFF);
        return donationService.pending();
    }

    @PostMapping("/{id}/accept")
    public DonationDto accept(@PathVariable Long id, @RequestHeader("Authorization") String auth) {
        authService.requireRole(auth, User.Role.STAFF);
        return donationService.accept(id);
    }

    @PostMapping("/{id}/reject")
    public DonationDto reject(@PathVariable Long id, @RequestHeader("Authorization") String auth) {
        authService.requireRole(auth, User.Role.STAFF);
        return donationService.reject(id);
    }
}
