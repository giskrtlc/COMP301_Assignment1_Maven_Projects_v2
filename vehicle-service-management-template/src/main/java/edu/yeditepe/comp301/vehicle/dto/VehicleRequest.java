package edu.yeditepe.comp301.vehicle.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VehicleRequest(@NotBlank String plateNumber, @NotBlank String brand, @NotBlank String model,
                             @NotNull @Min(1900) Integer productionYear) {
}