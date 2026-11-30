package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient;
import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient.AvailabilityResponse;
import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient.PartResponse;
import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.dto.AppointmentResponse;
import edu.yeditepe.comp301.vehicle.entity.AppointmentItem;
import edu.yeditepe.comp301.vehicle.entity.Customer;
import edu.yeditepe.comp301.vehicle.entity.ServiceAppointment;
import edu.yeditepe.comp301.vehicle.entity.Vehicle;
import edu.yeditepe.comp301.vehicle.exception.BusinessRuleException;
import edu.yeditepe.comp301.vehicle.exception.PartUnavailableException;
import edu.yeditepe.comp301.vehicle.exception.ResourceNotFoundException;
import edu.yeditepe.comp301.vehicle.repository.CustomerRepository;
import edu.yeditepe.comp301.vehicle.repository.ServiceAppointmentRepository;
import edu.yeditepe.comp301.vehicle.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class AppointmentService {
    private static final String STATUS_SCHEDULED = "SCHEDULED";

    private final CustomerRepository customers;
    private final VehicleRepository vehicles;
    private final ServiceAppointmentRepository appointments;
    private final PartsInventoryClient inventory;

    public AppointmentService(CustomerRepository c, VehicleRepository v, ServiceAppointmentRepository a, PartsInventoryClient i) {
        customers = c;
        vehicles = v;
        appointments = a;
        inventory = i;
    }
    @Transactional
    public AppointmentResponse createAppointment(AppointmentRequest request) {
        Customer customer = customers.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + request.customerId()));
        Vehicle vehicle = vehicles.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + request.vehicleId()));

        if (!vehicle.getCustomer().getId().equals(customer.getId())) {
            throw new BusinessRuleException("Vehicle " + vehicle.getId()
                    + " does not belong to customer " + customer.getId());
        }

        List<AppointmentItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (AppointmentRequest.ItemRequest itemRequest : request.items()) {
            PartResponse part = inventory.getPart(itemRequest.partId());                          // 404 if missing
            AvailabilityResponse availability =
                    inventory.checkAvailability(itemRequest.partId(), itemRequest.quantity());

            if (!availability.available()) {                                                       // 409
                throw new PartUnavailableException("Part " + part.id() + " (" + part.partName()
                        + ") unavailable: requested " + itemRequest.quantity()
                        + ", available " + availability.availableQuantity());
            }

            BigDecimal unitPrice = part.unitPrice();
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(itemRequest.quantity()));
            total = total.add(subtotal);
            items.add(new AppointmentItem(itemRequest.description(), part.id(), itemRequest.quantity(), unitPrice));
        }

        ServiceAppointment appointment =
                new ServiceAppointment(request.appointmentDate(), STATUS_SCHEDULED, customer, vehicle);
        items.forEach(appointment::addItem);
        appointment.setEstimatedTotal(total);

        return AppointmentResponse.from(appointments.save(appointment));
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getAppointment(Long id) {
        ServiceAppointment appointment = appointments.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + id));
        return AppointmentResponse.from(appointment);
    }

    public List<ServiceAppointment> byCustomer(Long id) {
        return appointments.findByCustomerIdJpql(id);
    }

    public List<ServiceAppointment> byVehicle(Long id) {
        return appointments.findByVehicleOrdered(id);
    }

    public BigDecimal totalForCustomer(Long id) {
        return appointments.totalByCustomer(id);
    }
}
