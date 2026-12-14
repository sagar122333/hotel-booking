package com.example.hotelbooking.controller;

import com.example.hotelbooking.dto.request.OnboardOwnerRequest;
import com.example.hotelbooking.dto.request.PropertyRequest;
import com.example.hotelbooking.dto.response.OwnerResponse;
import com.example.hotelbooking.dto.response.PropertyResponse;
import com.example.hotelbooking.service.OwnerService;
import com.example.hotelbooking.service.PropertyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/owners")
@RequiredArgsConstructor
public class OwnerController {

    private final OwnerService ownerService;
    private final PropertyService propertyService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OwnerResponse onboard(@Valid @RequestBody OnboardOwnerRequest request) {
        return ownerService.onboard(request);
    }

    @GetMapping("/{ownerId}")
    public OwnerResponse get(@PathVariable Long ownerId) {
        return ownerService.get(ownerId);
    }

    @PostMapping("/{ownerId}/properties")
    @ResponseStatus(HttpStatus.CREATED)
    public PropertyResponse addProperty(@PathVariable Long ownerId, @Valid @RequestBody PropertyRequest request) {
        return propertyService.addProperty(ownerId, request);
    }
}
