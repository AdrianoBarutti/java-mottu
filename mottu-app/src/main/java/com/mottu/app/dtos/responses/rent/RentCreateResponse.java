package com.mottu.app.dtos.responses.rent;

import com.mottu.app.entities.rent.Rent;
import com.mottu.app.enums.rent.RentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class RentCreateResponse {
    private Long id;
    private RentStatus status;
    private String user;
    private Long clientId;
    private Long vehicleId;
    private Double deposit;
    private LocalDate startDate;
    private int totalDays;
    private LocalDate expectedCompletionDate;
    private Double dailyRate;
    private Double kmInitial;
    private Double totalValue;
    private LocalDate create_at;

    public RentCreateResponse(Rent rent) {
        this.id = rent.getId();
        this.status = rent.getStatus();
        this.user = rent.getUser();
        this.clientId = rent.getClient().getId();
        this.vehicleId = rent.getVehicle().getId();
        this.startDate = rent.getStartDate();
        this.dailyRate = rent.getDailyRate();
        this.totalDays = rent.getTotalDays();
        this.expectedCompletionDate = rent.getExpectedCompletionDate();
        this.deposit = rent.getSecurityDeposit();
        this.kmInitial = rent.getKmInitial();
        this.totalValue = rent.getTotalValue();
        this.create_at = rent.getCreate_at();
    }
}
