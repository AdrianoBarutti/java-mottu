package com.mottu.app.dtos.responses.rent;

import com.mottu.app.entities.rent.Rent;
import com.mottu.app.enums.rent.RentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class RentResponse {

    private Long id;
    private RentStatus status;
    private String user;
    private Long clientId;
    private Long vehicleId;
    private Double deposit;
    private LocalDate startDate;
    private int totalDays;
    private LocalDate expectedCompletionDate;
    private LocalDate finishedDate;
    private Double dailyRate;
    private Double totalValue;
    private Double kmInitial;
    private Double kmFinal;
    private LocalDate create_at;
    private LocalDate update_at;

    public RentResponse(Rent rent) {
        this.id = rent.getId();
        this.status = rent.getStatus();
        this.user = rent.getUser();
        this.clientId = rent.getClient().getId();
        this.vehicleId = rent.getVehicle().getId();
        this.startDate = rent.getStartDate();
        this.dailyRate = rent.getDailyRate();
        this.totalDays = rent.getTotalDays();
        this.expectedCompletionDate = rent.getExpectedCompletionDate();
        this.finishedDate = rent.getFinishedDate();
        this.deposit = rent.getSecurityDeposit();
        this.kmInitial = rent.getKmInitial();
        this.kmFinal = rent.getKmFinal();
        this.totalValue = rent.getTotalValue();
        this.create_at = rent.getCreate_at();
        this.update_at = rent.getUpdate_at();
    }
}
