package com.unitech.praticien_service.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.unitech.praticien_service.service.PraticienService;

@RestController
public class InternalAuthController {

    private final PraticienService service;

    public InternalAuthController(PraticienService service) {
        this.service = service;
    }

    @PostMapping("/internal/authenticate")
    public PraticienService.AuthenticatedAccount authentifier(@RequestBody LoginVerification request) {
        return service.authentifier(request.username(), request.password());
    }

    public record LoginVerification(String username, String password) {
    }
}
