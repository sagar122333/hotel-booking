package com.example.hotelbooking.repository;

import com.example.hotelbooking.entity.RoomType;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RoomTypeRepository extends JpaRepository<RoomType, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from RoomType r where r.id = :roomTypeId and r.property.id = :propertyId")
    Optional<RoomType> findByIdAndPropertyIdForUpdate(@Param("roomTypeId") Long roomTypeId,
                                                       @Param("propertyId") Long propertyId);
}
