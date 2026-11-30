package edu.yeditepe.comp301.vehicle.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerRequest(@NotBlank String fullName, @Email @NotBlank String email, String phone) {
}