package com.mottu.app.entities.rent;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.mottu.app.entities.Accident;
import com.mottu.app.entities.Client;
import com.mottu.app.entities.Vehicle;
import com.mottu.app.enums.rent.RentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;


@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Rent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private RentStatus status;

    private String user;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false, unique = false)
    private Vehicle vehicle;

    private int totalDays;

    private Double securityDeposit;

    private LocalDate startDate;

    private LocalDate expectedCompletionDate;

    private LocalDate finishedDate;

    private Double dailyRate;

    private Double totalValue;

    private Double kmInitial;

    private Double kmFinal;

    @ManyToOne
    @JoinColumn(name = "accident_id")
    private Accident accident;

    @OneToMany(mappedBy = "rent", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<RestrictionRental> restrictions;

    private LocalDate create_at;

    private LocalDate update_at;
}