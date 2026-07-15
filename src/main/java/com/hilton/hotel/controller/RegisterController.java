package com.hilton.hotel.controller;

import com.hilton.hotel.domain.Guest;

import com.hilton.hotel.dto.RegisterRequest;
import com.hilton.hotel.dto.RegisterResponse;
import com.hilton.hotel.service.RegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/register")
@RequiredArgsConstructor
public class RegisterController {

    private final RegistrationService registrationService;

    @PostMapping
    public ResponseEntity<RegisterResponse> registerGuest(@Valid @RequestBody RegisterRequest request) {
        // Call service to register guest
        Guest guest = registrationService.register(request);

        // Map entity to response DTO
        RegisterResponse response = RegisterResponse.from(guest);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}