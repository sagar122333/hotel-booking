package com.example.hotelbooking.controller;

import com.example.hotelbooking.dto.request.PropertySearchRequest;
import com.example.hotelbooking.dto.response.PropertyResponse;
import com.example.hotelbooking.dto.response.PropertySearchResult;
import com.example.hotelbooking.service.PropertySearchService;
import com.example.hotelbooking.service.PropertyService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/properties")
@RequiredArgsConstructor
public class PropertyController {

    private final PropertyService propertyService;
    private final PropertySearchService searchService;

    @GetMapping("/{propertyId}")
    public PropertyResponse get(@PathVariable Long propertyId) {
        return propertyService.get(propertyId);
    }

    @GetMapping("/search")
    public List<PropertySearchResult> search(@Valid @ParameterObject PropertySearchRequest request) {
        return searchService.search(request);
    }
}
