package com.mottu.app.dtos.responses;

import com.mottu.app.entities.Vehicle;
import com.mottu.app.enums.vehicle.StatusVehicle;
import com.mottu.app.enums.vehicle.VehicleTransmission;
import com.mottu.app.enums.vehicle.VehicleAcessorie;
import com.mottu.app.enums.vehicle.VehicleManufacturer;
import com.mottu.app.enums.vehicle.VehicleColor;

import java.util.Set;

public record VehicleResponse(
        Long id,
        StatusVehicle statusVehicle,
        String name,
        VehicleManufacturer manufacturer,
        String version,
        String categoryName,
        String urlFipe,
        String plate,
        VehicleColor color,
        VehicleTransmission transmission,
        Double currentKm,
        String passangerCapacity,
        String trunkCapacity,
        Set<VehicleAcessorie> accessories,
        double dailyRate
) {
    public VehicleResponse(Vehicle vehicle) {
        this(
                vehicle.getId(),
                vehicle.getStatusVehicle(),
                vehicle.getName(),
                vehicle.getManufacturer(),
                vehicle.getVersion(),
                vehicle.getCategory().getName(),
                vehicle.getUrlFipe(),
                vehicle.getPlate(),
                vehicle.getColor(),
                vehicle.getTransmission(),
                vehicle.getCurrentKm(),
                vehicle.getPassangerCapacity(),
                vehicle.getTrunkCapacity(),
                vehicle.getAccessories(),
                vehicle.getDailyRate()
        );
    }
}
