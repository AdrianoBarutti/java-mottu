package com.mottu.app.dtos.requests.rent;

import java.time.LocalDate;

/**
 * DTO para requisição de criação de aluguel.
 * Contém os dados necessários para registrar um novo aluguel.
 */
public class RentRequestCreate {
    private Long client_id;
    private Long vehicle_id;
    private int totalDays;
    private Double securityDeposit;
    private LocalDate startDate;
    private LocalDate create_at = LocalDate.now();

    public RentRequestCreate() {
    }

    public Long getClient_id() {
        return client_id;
    }

    public void setClient_id(Long client_id) {
        this.client_id = client_id;
    }

    public Long getVehicle_id() {
        return vehicle_id;
    }

    public void setVehicle_id(Long vehicle_id) {
        this.vehicle_id = vehicle_id;
    }

    public int getTotalDays() {
        return totalDays;
    }

    public void setTotalDays(int totalDays) {
        this.totalDays = totalDays;
    }

    public Double getSecurityDeposit() {
        return securityDeposit;
    }

    public void setSecurityDeposit(Double securityDeposit) {
        this.securityDeposit = securityDeposit;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getCreate_at() {
        return create_at;
    }

    public void setCreate_at(LocalDate create_at) {
        this.create_at = create_at;
    }
}
