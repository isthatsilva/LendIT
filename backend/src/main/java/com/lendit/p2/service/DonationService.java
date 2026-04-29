package com.lendit.p2.service;

import com.lendit.p2.dto.CreateDonationRequest;
import com.lendit.p2.dto.DonationDto;
import com.lendit.p2.model.*;
import com.lendit.p2.repository.BookRepository;
import com.lendit.p2.repository.DonationRepository;
import com.lendit.p2.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DonationService {

    private final DonationRepository donationRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public DonationService(DonationRepository donationRepository, BookRepository bookRepository,
                           UserRepository userRepository, NotificationService notificationService) {
        this.donationRepository = donationRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public DonationDto submit(Long userId, CreateDonationRequest req) {
        User donor = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        Donation d = new Donation(donor, req.title().trim(), req.author().trim(),
                req.isbn(), req.condition());
        d = donationRepository.save(d);

        notificationService.send(donor, Notification.NotifType.DONATION_RECEIVED,
                "Donation received: " + d.getTitle(),
                "Thanks for your donation. Staff will review and add it to the catalog if it meets quality requirements.");

        return DonationDto.from(d);
    }

    public List<DonationDto> myDonations(Long userId) {
        return donationRepository.findByDonorIdOrderByDonatedAtDesc(userId)
                .stream().map(DonationDto::from).toList();
    }

    public List<DonationDto> pending() {
        return donationRepository.findByStatusOrderByDonatedAtAsc(Donation.Status.RECEIVED)
                .stream().map(DonationDto::from).toList();
    }

    @Transactional
    public DonationDto accept(Long donationId) {
        Donation d = donationRepository.findById(donationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Donation not found"));
        if (d.getStatus() != Donation.Status.RECEIVED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Donation is not in RECEIVED state.");
        }
        // Add to catalog
        Book book = new Book(d.getTitle(), d.getAuthor(), d.getIsbn(), null,
                "Donated by " + d.getDonor().getName(),
                Book.AvailabilityStatus.AVAILABLE);
        bookRepository.save(book);

        d.setStatus(Donation.Status.ACCEPTED_TO_CATALOG);
        donationRepository.save(d);

        notificationService.send(d.getDonor(), Notification.NotifType.DONATION_ACCEPTED,
                "Donation accepted: " + d.getTitle(),
                "Your donation '" + d.getTitle() + "' has been added to the catalog. Thanks!");
        return DonationDto.from(d);
    }

    @Transactional
    public DonationDto reject(Long donationId) {
        Donation d = donationRepository.findById(donationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Donation not found"));
        if (d.getStatus() != Donation.Status.RECEIVED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Donation is not in RECEIVED state.");
        }
        d.setStatus(Donation.Status.REJECTED);
        donationRepository.save(d);

        notificationService.send(d.getDonor(), Notification.NotifType.DONATION_REJECTED,
                "Donation declined: " + d.getTitle(),
                "Unfortunately we couldn't add '" + d.getTitle() + "' to the catalog. You're welcome to pick it up at the front desk.");
        return DonationDto.from(d);
    }
}
