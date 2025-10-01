package com.mottu.app.dtos.requests;

import com.mottu.app.enums.client.Gender;
import com.mottu.app.enums.client.PersonType;
import com.mottu.app.enums.client.licenseCategory;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

import lombok.Getter;
import org.hibernate.validator.constraints.br.CPF;

@Getter
public class ClientRequest {

    private PersonType personType;

    @Size(min = 2, max = 100)
    private String naturalPersonName;

    @CPF
    private String cpf;

    @Past
    private LocalDate dateBirth;
    private Gender gender;

    @Email
    private String email;
    private String cep;

    @Size(min = 5, max = 300)
    private String endereco;

    private String drivers_license_number;
    private licenseCategory drivers_license_category;

    public ClientRequest() {
    }

    public void setPersonType(PersonType personType) {
        this.personType = personType;
    }

    public void setNaturalPersonName(String naturalPersonName) {
        this.naturalPersonName = naturalPersonName;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public void setDateBirth(LocalDate dateBirth) {
        this.dateBirth = dateBirth;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public void setDrivers_license_number(String drivers_license_number) {
        this.drivers_license_number = drivers_license_number;
    }

    public void setDrivers_license_category(licenseCategory drivers_license_category) {
        this.drivers_license_category = drivers_license_category;
    }
}
