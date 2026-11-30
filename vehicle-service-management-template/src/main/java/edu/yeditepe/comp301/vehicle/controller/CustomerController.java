package edu.yeditepe.comp301.vehicle.controller;

import edu.yeditepe.comp301.vehicle.dto.CustomerRequest;
import edu.yeditepe.comp301.vehicle.dto.VehicleRequest;
import edu.yeditepe.comp301.vehicle.entity.Customer;
import edu.yeditepe.comp301.vehicle.entity.Vehicle;
import edu.yeditepe.comp301.vehicle.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final VehicleService s;

    public CustomerController(VehicleService s) {
        this.s = s;
    }

    @PostMapping
    public Customer create(@Valid @RequestBody CustomerRequest r) {
        return s.registerCustomer(r);
    }

    @PostMapping("/{id}/vehicles")
    public Vehicle add(@PathVariable Long id, @Valid @RequestBody VehicleRequest r) {
        return s.registerVehicle(id, r);
    }

    @GetMapping("/{id}/vehicles")
    public List<Vehicle> list(@PathVariable Long id) {
        return s.getCustomerVehicles(id);
    }
}
