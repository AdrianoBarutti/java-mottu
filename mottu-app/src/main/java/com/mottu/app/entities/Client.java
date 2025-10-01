package com.mottu.app.entities;

import com.mottu.app.enums.client.Gender;
import com.mottu.app.enums.client.PersonType;
import com.mottu.app.enums.client.licenseCategory;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.Entity;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private PersonType personType;

    private Date dateBirth;

    private String cep;

    private String endereco;

    private LocalDate registration;

    private String email;

    private String cpf;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private String naturalPersonName;

    private String drivers_license_number;

    @Enumerated(EnumType.STRING)
    @ElementCollection
    @CollectionTable(name = "driver_license_categories", joinColumns = @JoinColumn(name = "driver_id"))

    @Column(name = "license_category")
    private List<licenseCategory> drivers_license_category;
}