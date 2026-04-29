package com.lendit.p2.service;

import com.lendit.p2.model.Notification;
import com.lendit.p2.model.User;
import com.lendit.p2.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Stores a notification record and "sends" it.
 * In dev, sending = logging. In production, swap the send() implementation
 * for an SMTP client, AWS SES, SendGrid, etc. The persisted record is the
 * audit trail either way.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification send(User user, Notification.NotifType type, String subject, String message) {
        Notification n = new Notification(user, type, subject, message);
        n = notificationRepository.save(n);
        // In production, replace this log with a real email send + handle failure
        log.info("[NOTIF -> {}] {} | {}", user.getEmail(), subject, message);
        n.setSentAt(LocalDateTime.now());
        n.setDeliveryStatus(Notification.DeliveryStatus.SENT);
        return notificationRepository.save(n);
    }
}
