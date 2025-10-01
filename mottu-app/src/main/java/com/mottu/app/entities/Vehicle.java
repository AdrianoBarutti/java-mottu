package com.mottu.app.entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.mottu.app.enums.vehicle.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Entidade que representa um veículo no sistema.
 * Contém informações detalhadas sobre o veículo, como fabricante, categoria, placa, cor, transmissão,
 * acessórios, status, data de registro e histórico de acidentes.
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Vehicle {

    /**
     * Identificador único do veículo.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    /**
     * Nome ou modelo do veículo.
     */
    private String name;

    /**
     * Fabricante do veículo.
     */
    @Enumerated(EnumType.STRING)
    private VehicleManufacturer manufacturer;

    /**
     * Versão ou variante do veículo.
     */
    private String version;

    /**
     * Categoria à qual o veículo pertence.
     */
    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    /**
     * URL para consulta na tabela FIPE.
     */
    private String urlFipe;

    /**
     * Placa do veículo, validada por expressão regular.
     */
    @Pattern(regexp = "^[A-Za-z]{3}[0-9]{1}[A-Za-z0-9]{1}[0-9]{2}$|^[A-Za-z]{3}-[0-9]{4}$", message = "O formato da placa deve ser: ABC1234 ou ABC1D23")
    private String plate;

    /**
     * Cor do veículo.
     */
    @Enumerated(EnumType.STRING)
    private VehicleColor color;

    /**
     * Tipo de transmissão do veículo.
     */
    @Enumerated(EnumType.STRING)
    private VehicleTransmission transmission;

    /**
     * Quilometragem atual do veículo.
     */
    private double currentKm;

    /**
     * Capacidade de passageiros do veículo.
     */
    private String passangerCapacity;

    /**
     * Capacidade do porta-malas do veículo.
     */
    private String trunkCapacity;

    /**
     * Conjunto de acessórios presentes no veículo.
     */
    @ElementCollection
    @Enumerated(EnumType.STRING)
    private Set<VehicleAcessorie> accessories;

    /**
     * Valor da diária para locação do veículo.
     */
    private double dailyRate;

    /**
     * Lista de acidentes registrados para o veículo.
     */
    @OneToMany(mappedBy = "vehicle")
    @JsonManagedReference
    private List<Accident> accidents = new ArrayList<>();

    @OneToOne(mappedBy = "vehicle")
    private ParkingSpot parkingSpot;

    /**
     * Status atual do veículo (ex: disponível, alugado, manutenção).
     */
    private StatusVehicle statusVehicle;

    /**
     * Data de registro do veículo no sistema.
     */
    private LocalDate registrationDate;

    /**
     * Vaga de estacionamento associada ao veículo.
     * @param parkingSpot
     */
    public void setParkingSpot(ParkingSpot parkingSpot) {
        this.parkingSpot = parkingSpot;
    }
}
