package com.mottu.app.dtos.requests.rent;

import com.mottu.app.entities.Accident;
import com.mottu.app.entities.rent.RestrictionRental;

import java.time.LocalDate;
import java.util.List;

public record RentalRequestClose(
        LocalDate finishedDate,
        Double kmFinal,
        Accident accident,
        List<RestrictionRental> restrictions
) {
}
