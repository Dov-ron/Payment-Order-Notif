package com.example.notification_service.repository;

import com.example.notification_service.model.Notification;
import com.example.notification_service.model.NotificationTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, Long>{
    Optional<NotificationTemplate> findByNameAndIsActiveTrue(String name);
    Optional<NotificationTemplate> findByNameAndChannelAndIsActiveTrue(String name, Notification.Channel channel);
}
