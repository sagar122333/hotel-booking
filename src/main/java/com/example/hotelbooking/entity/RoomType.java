package com.example.hotelbooking.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "room_types")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RoomType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "property_id")
    private Property property;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int maxGuests;

    @Column(nullable = false)
    private int totalRooms;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal basePrice;

    public RoomType(String name, int maxGuests, int totalRooms, BigDecimal basePrice) {
        this.name = name;
        this.maxGuests = maxGuests;
        this.totalRooms = totalRooms;
        this.basePrice = basePrice;
    }

    public int roomsRequiredFor(int guests) {
        return (guests + maxGuests - 1) / maxGuests;
    }

    void attachTo(Property property) {
        this.property = property;
    }
}
