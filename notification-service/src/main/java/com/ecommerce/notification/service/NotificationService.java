package com.ecommerce.notification.service;

import com.ecommerce.notification.entity.NotificationEntity;
import com.ecommerce.notification.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Notification Service
 * Handles notification creation and sending
 */
@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    /**
     * Create and send notification
     */
    @Transactional
    public NotificationEntity createNotification(Long userId, String userEmail, 
                                                 String type, String message) {
        NotificationEntity notification = new NotificationEntity();
        notification.setUserId(userId);
        notification.setUserEmail(userEmail);
        notification.setType(type);
        notification.setMessage(message);
        notification.setStatus("SENT");
        notification.setSentAt(LocalDateTime.now());

        // In real scenario, send email/SMS/push notification here
        System.out.println("Sending notification to " + userEmail + ": " + message);

        return notificationRepository.save(notification);
    }

    /**
     * Get notifications for a user
     */
    public List<NotificationEntity> getNotificationsByUserId(Long userId) {
        return notificationRepository.findByUserId(userId);
    }

    /**
     * Get all notifications
     */
    public List<NotificationEntity> getAllNotifications() {
        return notificationRepository.findAll();
    }

    /**
     * Get notifications by status
     */
    public List<NotificationEntity> getNotificationsByStatus(String status) {
        return notificationRepository.findByStatus(status);
    }
}
