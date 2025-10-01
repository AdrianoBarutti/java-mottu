package com.mottu.app.dtos.requests.rent;

import com.mottu.app.entities.Client;
import com.mottu.app.entities.Vehicle;
import com.mottu.app.enums.rent.RentStatus;

import java.time.LocalDate;

public class RentRequestUpdate {
    private RentStatus status;
    private String user;
    private Client client;
    private Vehicle vehicle;
    private int totalDays;
    private Double securityDeposit;
    private LocalDate rentalDateTimeIn;
    private LocalDate rentalDateTimeOut;
    private Double dailyRate;
    private Double kmInitial;
    private Double kmFinal;
    private LocalDate create_at;
    private LocalDate update_at;

    public RentRequestUpdate() {
    }
}