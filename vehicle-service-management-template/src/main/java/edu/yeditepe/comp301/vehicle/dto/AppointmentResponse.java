package edu.yeditepe.comp301.vehicle.dto;

import edu.yeditepe.comp301.vehicle.entity.AppointmentItem;
import edu.yeditepe.comp301.vehicle.entity.ServiceAppointment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record AppointmentResponse(Long id, LocalDate appointmentDate, String status, BigDecimal estimatedTotal,
                                  Long customerId, String customerName, Long vehicleId, String plateNumber,
                                  List<ItemResponse> items) {

    public static AppointmentResponse from(ServiceAppointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getAppointmentDate(),
                appointment.getStatus(),
                appointment.getEstimatedTotal(),
                appointment.getCustomer().getId(),
                appointment.getCustomer().getFullName(),
                appointment.getVehicle().getId(),
                appointment.getVehicle().getPlateNumber(),
                appointment.getItems().stream().map(ItemResponse::from).toList());
    }

    public record ItemResponse(Long id, String description, Long partId, Integer quantity, BigDecimal unitPrice,
                               BigDecimal subtotal) {

        public static ItemResponse from(AppointmentItem item) {
            return new ItemResponse(item.getId(), item.getDescription(), item.getPartId(), item.getQuantity(),
                    item.getUnitPrice(), item.getUnitPrice().multiply(java.math.BigDecimal.valueOf(item.getQuantity())));
        }
    }
}
