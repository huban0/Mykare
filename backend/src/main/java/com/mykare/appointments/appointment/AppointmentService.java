package com.mykare.appointments.appointment;

import com.mykare.appointments.appointment.AppointmentDtos.*;
import com.mykare.appointments.exception.ConflictException;
import com.mykare.appointments.exception.NotFoundException;
import com.mykare.appointments.exception.ForbiddenException;
import com.mykare.appointments.notification.AppointmentEvent;
import com.mykare.appointments.notification.EventPublisher;
import com.mykare.appointments.user.AppUser;
import java.time.Duration;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {
  private static final Duration SLOT_DURATION = Duration.ofMinutes(30);
  private final AppointmentRepository appointments;
  private final AppointmentLogRepository logs;
  private final EventPublisher publisher;

  public AppointmentService(AppointmentRepository appointments, AppointmentLogRepository logs, EventPublisher publisher) {
    this.appointments = appointments;
    this.logs = logs;
    this.publisher = publisher;
  }

  @Transactional
  public AppointmentResponse create(AppUser user, CreateAppointmentRequest request) {
    if (appointments.existsByDoctorIdAndSlotStartAndActiveBookingTrue(request.doctorId(), request.slotStart())) {
      throw new ConflictException("Slot is already booked");
    }
    Appointment appointment = new Appointment();
    appointment.setUser(user);
    appointment.setDoctorId(request.doctorId());
    appointment.setDoctorName(request.doctorName());
    appointment.setSlotStart(request.slotStart());
    appointment.setSlotEnd(request.slotStart().plus(SLOT_DURATION));
    appointment.setStatus(AppointmentStatus.NOTIFICATION_PENDING);
    try {
      appointments.saveAndFlush(appointment);
    } catch (DataIntegrityViolationException ex) {
      throw new ConflictException("Slot is already booked");
    }
    log(appointment, AppointmentStatus.BOOKED, "Appointment booked");
    log(appointment, AppointmentStatus.NOTIFICATION_PENDING, "Notification event published");
    publisher.publishBooked(event("APPOINTMENT_BOOKED", appointment));
    return toResponse(appointment);
  }

  @Transactional
  public AppointmentResponse cancel(AppUser user, Long appointmentId) {
    Appointment appointment = appointments.findById(appointmentId)
        .orElseThrow(() -> new NotFoundException("Appointment not found"));
    if (!appointment.getUser().getId().equals(user.getId())) {
      throw new ForbiddenException("You cannot cancel another user's appointment");
    }
    if (!appointment.getActiveBooking()) {
      throw new ConflictException("Appointment is already cancelled");
    }
    appointment.setStatus(AppointmentStatus.CANCELLED);
    appointment.setActiveBooking(null);
    log(appointment, AppointmentStatus.CANCELLED, "Appointment cancelled");
    publisher.publishCancelled(event("APPOINTMENT_CANCELLED", appointment));
    return toResponse(appointment);
  }

  @Transactional(readOnly = true)
  public List<AppointmentResponse> list(AppUser user) {
    return appointments.findByUserOrderBySlotStartDesc(user).stream().map(this::toResponse).toList();
  }

  @Transactional
  public AppointmentResponse updateProcessingStatus(Long appointmentId, AppointmentStatus status, String message) {
    Appointment appointment = appointments.findById(appointmentId)
        .orElseThrow(() -> new NotFoundException("Appointment not found"));
    if (appointment.getStatus() != AppointmentStatus.CANCELLED) {
      appointment.setStatus(status);
    }
    log(appointment, status, message);
    return toResponse(appointment);
  }

  private void log(Appointment appointment, AppointmentStatus status, String message) {
    logs.save(new AppointmentLog(appointment, status, message));
  }

  private AppointmentEvent event(String eventType, Appointment appointment) {
    AppUser user = appointment.getUser();
    return new AppointmentEvent(eventType, appointment.getId(), user.getId(), user.getEmail(), user.getName(),
        appointment.getDoctorId(), appointment.getDoctorName(), appointment.getSlotStart(), appointment.getSlotEnd());
  }

  private AppointmentResponse toResponse(Appointment appointment) {
    List<LogResponse> history = logs.findByAppointmentIdOrderByCreatedAtAsc(appointment.getId()).stream()
        .map(log -> new LogResponse(log.getStatus(), log.getMessage(), log.getCreatedAt()))
        .toList();
    return new AppointmentResponse(appointment.getId(), appointment.getDoctorId(), appointment.getDoctorName(),
        appointment.getSlotStart(), appointment.getSlotEnd(), appointment.getStatus(), appointment.getCreatedAt(),
        appointment.getUpdatedAt(), history);
  }
}
