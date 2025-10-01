package com.mottu.app.dtos.requests;

import com.mottu.app.enums.vehicle.VehicleAcessorie;
import com.mottu.app.enums.vehicle.VehicleColor;
import com.mottu.app.enums.vehicle.VehicleManufacturer;
import com.mottu.app.enums.vehicle.VehicleTransmission;

import java.util.Set;

public class VehicleRequest {
    private String name;
    private VehicleManufacturer manufacturer;
    private String version;
    private String categoryName;
    private String urlFipe;
    private String plate;
    private VehicleColor color;
    private VehicleTransmission transmission;
    private String currentKm;
    private String passangerCapacity;
    private String trunkCapacity;
    private Set<VehicleAcessorie> accessories;
    private double dailyRate;

    public VehicleRequest() {
    }

    // Getters e setters para todos os campos

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public VehicleManufacturer getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(VehicleManufacturer manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getUrlFipe() {
        return urlFipe;
    }

    public void setUrlFipe(String urlFipe) {
        this.urlFipe = urlFipe;
    }

    public String getPlate() {
        return plate;
    }

    public void setPlate(String plate) {
        this.plate = plate;
    }

    public VehicleColor getColor() {
        return color;
    }

    public void setColor(VehicleColor color) {
        this.color = color;
    }

    public VehicleTransmission getTransmission() {
        return transmission;
    }

    public void setTransmission(VehicleTransmission transmission) {
        this.transmission = transmission;
    }

    public String getCurrentKm() {
        return currentKm;
    }

    public void setCurrentKm(String currentKm) {
        this.currentKm = currentKm;
    }

    public String getPassangerCapacity() {
        return passangerCapacity;
    }

    public void setPassangerCapacity(String passangerCapacity) {
        this.passangerCapacity = passangerCapacity;
    }

    public String getTrunkCapacity() {
        return trunkCapacity;
    }

    public void setTrunkCapacity(String trunkCapacity) {
        this.trunkCapacity = trunkCapacity;
    }

    public Set<VehicleAcessorie> getAccessories() {
        return accessories;
    }

    public void setAccessories(Set<VehicleAcessorie> accessories) {
        this.accessories = accessories;
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(double dailyRate) {
        this.dailyRate = dailyRate;
    }
}