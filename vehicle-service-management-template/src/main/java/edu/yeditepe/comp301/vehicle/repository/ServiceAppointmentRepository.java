package edu.yeditepe.comp301.vehicle.repository;

import edu.yeditepe.comp301.vehicle.entity.ServiceAppointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ServiceAppointmentRepository extends JpaRepository<ServiceAppointment, Long> {
    @Query("select a from ServiceAppointment a where a.customer.id=:customerId")
    List<ServiceAppointment> findByCustomerIdJpql(@Param("customerId") Long id);

    @Query(name = "ServiceAppointment.findByVehicleOrdered")
    List<ServiceAppointment> findByVehicleOrdered(@Param("vehicleId") Long id);

    @Query(name = "ServiceAppointment.totalByCustomer")
    BigDecimal totalByCustomer(@Param("customerId") Long id);

    @Query("select a from ServiceAppointment a where a.status=:status and a.appointmentDate>:afterDate")
    List<ServiceAppointment> findByStatusAndDateAfter(@Param("status") String s, @Param("afterDate") LocalDate d);
}
