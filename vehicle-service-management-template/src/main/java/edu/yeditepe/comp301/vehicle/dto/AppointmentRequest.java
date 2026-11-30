package edu.yeditepe.comp301.vehicle.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.util.List;

public record AppointmentRequest(@NotNull Long customerId, @NotNull Long vehicleId, @NotNull LocalDate appointmentDate,
                                 @NotEmpty List<@Valid ItemRequest> items) {
    public record ItemRequest(@NotBlank String description, @NotNull @Positive Long partId, @NotNull @Positive Integer
    quantity) {
    }
}