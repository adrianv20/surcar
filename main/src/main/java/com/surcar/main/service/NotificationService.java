package com.surcar.main.service;

import com.surcar.main.entity.Notification;
import com.surcar.main.exception.ResourceNotFoundException;
import com.surcar.main.repository.NotificationRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional(readOnly = true)
    public Page<Notification> getAllNotifications(Pageable pageable) {
        return notificationRepository.findAllNotDeleted(pageable);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount() {
        return notificationRepository.countUnread();
    }

    @Transactional
    public Notification createNotification(String title, String message, String type) {
        Notification notification = Notification.builder()
                .title(title)
                .message(message)
                .type(type != null ? type : "INFO")
                .read(false)
                .createdAt(LocalDateTime.now())
                .build();
        notification.setDeleted(false);
        return notificationRepository.save(notification);
    }

    @Transactional
    public Notification markAsRead(UUID id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + id));
        if (notification.getDeleted()) {
            throw new ResourceNotFoundException("Notification not found with id: " + id);
        }
        notification.setRead(true);
        return notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead() {
        List<Notification> all = notificationRepository.findAll();
        for (Notification n : all) {
            if (!n.getDeleted() && !n.getRead()) {
                n.setRead(true);
                notificationRepository.save(n);
            }
        }
    }

    @Transactional
    public void deleteNotification(UUID id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + id));
        if (notification.getDeleted()) {
            throw new ResourceNotFoundException("Notification not found with id: " + id);
        }
        notification.setDeleted(true);
        notificationRepository.save(notification);
    }
}
