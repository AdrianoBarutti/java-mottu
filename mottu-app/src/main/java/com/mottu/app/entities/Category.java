package com.mottu.app.entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    private String description;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JsonManagedReference
    private List<DelayPenalty> delayPenalties = new ArrayList<>();

    private LocalDate registration;

    public Category() {}

    public Category(Long id, String name, String description, List<DelayPenalty> delayPenalties, LocalDate registration) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.delayPenalties = delayPenalties;
        this.registration = registration;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<DelayPenalty> getDelayPenalties() {
        return delayPenalties;
    }

    public void setDelayPenalties(List<DelayPenalty> delayPenalties) {
        this.delayPenalties = delayPenalties;
    }

    public LocalDate getRegistration() {
        return registration;
    }

    public void setRegistration(LocalDate registration) {
        this.registration = registration;
    }
}