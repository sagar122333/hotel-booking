package com.example.hotelbooking.dto.request;

import com.example.hotelbooking.entity.Owner;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record OnboardOwnerRequest(@NotBlank String name,
                                  @NotBlank @Email String email,
                                  @NotEmpty List<@Valid @NotNull PropertyRequest> properties) {

    public Owner toEntity() {
        Owner owner = new Owner(name, email);
        properties.stream().map(PropertyRequest::toEntity).forEach(owner::addProperty);
        return owner;
    }
}
