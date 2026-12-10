package com.unitech.notification_service.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.unitech.notification_service.dto.NotificationResponse;
import com.unitech.notification_service.service.NotificationService;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    /** Journal des notifications traitées (utile pour vérifier la réception et l'absence de doublon). */
    @GetMapping
    public List<NotificationResponse> lister(@RequestParam(required = false) Long rendezVousId) {
        return service.lister(rendezVousId).stream().map(NotificationResponse::from).toList();
    }
}
