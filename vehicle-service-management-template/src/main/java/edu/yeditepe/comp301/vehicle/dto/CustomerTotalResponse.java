package edu.yeditepe.comp301.vehicle.dto;

import java.math.BigDecimal;

public record CustomerTotalResponse(Long customerId, BigDecimal totalEstimatedValue) {
}
