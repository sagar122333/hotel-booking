package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.request.OnboardOwnerRequest;
import com.example.hotelbooking.dto.response.OwnerResponse;
import com.example.hotelbooking.entity.Owner;
import com.example.hotelbooking.exception.DuplicateResourceException;
import com.example.hotelbooking.exception.ResourceNotFoundException;
import com.example.hotelbooking.repository.OwnerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OwnerService {

    private final OwnerRepository ownerRepository;

    @Transactional
    public OwnerResponse onboard(OnboardOwnerRequest request) {
        if (ownerRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Owner already registered: " + request.email());
        }
        return OwnerResponse.from(ownerRepository.save(request.toEntity()));
    }

    @Transactional(readOnly = true)
    public OwnerResponse get(Long id) {
        return OwnerResponse.from(findOwner(id));
    }

    Owner findOwner(Long id) {
        return ownerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Owner", id));
    }
}
