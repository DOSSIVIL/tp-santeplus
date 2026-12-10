package com.unitech.notification_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.unitech.notification_service.model.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    boolean existsByEventId(String eventId);

    List<Notification> findAllByOrderByCreeLeDesc();

    List<Notification> findByRendezVousIdOrderByCreeLeDesc(Long rendezVousId);
}
