package com.example.hotelbooking.dto.response;

import com.example.hotelbooking.entity.Owner;
import java.util.List;

public record OwnerResponse(Long id, String name, String email, List<PropertyResponse> properties) {

    public static OwnerResponse from(Owner owner) {
        return new OwnerResponse(
                owner.getId(),
                owner.getName(),
                owner.getEmail(),
                owner.getProperties().stream().map(PropertyResponse::from).toList());
    }
}
