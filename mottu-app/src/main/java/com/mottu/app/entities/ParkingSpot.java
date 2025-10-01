package com.mottu.app.entities;

import com.mottu.app.entities.rent.Rent;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParkingSpot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String location;
    private boolean isOccupied;
    private LocalDateTime occupiedAt;
    private LocalDateTime releasedAt;

    @OneToOne
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @OneToOne
    @JoinColumn(name = "rent_id")
    private Rent rent;

    public void setOccupied(boolean occupied) {
        this.isOccupied = occupied;
    }
}