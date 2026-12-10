package com.unitech.patient_service.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.unitech.patient_service.service.PatientService;

@RestController
public class InternalAuthController {

    private final PatientService service;

    public InternalAuthController(PatientService service) {
        this.service = service;
    }

    @PostMapping("/internal/authenticate")
    public PatientService.AuthenticatedAccount authentifier(@RequestBody LoginVerification request) {
        return service.authentifier(request.username(), request.password());
    }

    public record LoginVerification(String username, String password) {
    }
}
