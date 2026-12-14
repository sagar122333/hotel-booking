package com.example.hotelbooking.repository;

import com.example.hotelbooking.entity.Property;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PropertyRepository extends JpaRepository<Property, Long>, JpaSpecificationExecutor<Property> {

    @Override
    @EntityGraph(attributePaths = "roomTypes")
    List<Property> findAll(Specification<Property> specification);
}
