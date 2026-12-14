package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.request.PropertyRequest;
import com.example.hotelbooking.dto.response.PropertyResponse;
import com.example.hotelbooking.entity.Owner;
import com.example.hotelbooking.entity.Property;
import com.example.hotelbooking.exception.ResourceNotFoundException;
import com.example.hotelbooking.repository.PropertyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PropertyService {

    private final OwnerService ownerService;
    private final PropertyRepository propertyRepository;

    @Transactional
    public PropertyResponse addProperty(Long ownerId, PropertyRequest request) {
        Owner owner = ownerService.findOwner(ownerId);
        Property property = request.toEntity();
        owner.addProperty(property);
        return PropertyResponse.from(propertyRepository.save(property));
    }

    @Transactional(readOnly = true)
    public PropertyResponse get(Long id) {
        return PropertyResponse.from(propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property", id)));
    }
}
