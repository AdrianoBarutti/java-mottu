package com.mottu.app.dtos.responses;

import com.mottu.app.entities.Client;
import com.mottu.app.enums.client.Gender;
import com.mottu.app.enums.client.PersonType;
import com.mottu.app.enums.client.licenseCategory;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClientResponse(
        Long id,
        PersonType personType,
        String naturalPersonName,
        String cpf,
        String email,
        String drivers_license_number,
        List<licenseCategory> drivers_license_category,
        Gender gender,
        Date dateBirth,
        String cep,
        String endereco,
        LocalDate registration

) {
    public ClientResponse(Client client) {
        this(
                client.getId(),
                client.getPersonType(),
                client.getNaturalPersonName(),
                client.getCpf(),
                client.getEmail(),
                client.getDrivers_license_number(),
                client.getDrivers_license_category(),
                client.getGender(),
                client.getDateBirth(),
                client.getCep(),
                client.getEndereco(),
                client.getRegistration()
        );
    }
}