package com.lendit.p2.repository;

import com.lendit.p2.model.Donation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DonationRepository extends JpaRepository<Donation, Long> {
    List<Donation> findByDonorIdOrderByDonatedAtDesc(Long donorId);
    List<Donation> findByStatusOrderByDonatedAtAsc(Donation.Status status);
}
