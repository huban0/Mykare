package com.mykare.appointments.appointment;

import com.mykare.appointments.user.AppUser;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
  List<Appointment> findByUserOrderBySlotStartDesc(AppUser user);
  boolean existsByDoctorIdAndSlotStartAndActiveBookingTrue(String doctorId, OffsetDateTime slotStart);
}
