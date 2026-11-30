package edu.yeditepe.comp301.vehicle.dto;

import edu.yeditepe.comp301.vehicle.entity.Vehicle;

public record VehicleResponse(Long id, String plateNumber, String brand, String model, Integer productionYear,
                              Long customerId) {

    public static VehicleResponse from(Vehicle vehicle) {
        return new VehicleResponse(vehicle.getId(), vehicle.getPlateNumber(), vehicle.getBrand(), vehicle.getModel(),
                vehicle.getProductionYear(), vehicle.getCustomer().getId());
    }
}
