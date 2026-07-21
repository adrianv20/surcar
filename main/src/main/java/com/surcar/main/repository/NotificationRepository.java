package com.surcar.main.repository;

import com.surcar.main.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    @Query("SELECT n FROM Notification n WHERE n.deleted = false ORDER BY n.createdAt DESC")
    Page<Notification> findAllNotDeleted(Pageable pageable);

    @Query("SELECT count(n) FROM Notification n WHERE n.deleted = false AND n.read = false")
    long countUnread();
}
