package com.mykare.appointments.appointment;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "appointment_logs")
public class AppointmentLog {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  private Appointment appointment;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 32)
  private AppointmentStatus status;

  @Column(nullable = false, length = 500)
  private String message;

  @Column(nullable = false, updatable = false)
  private Instant createdAt = Instant.now();

  public AppointmentLog() {}

  public AppointmentLog(Appointment appointment, AppointmentStatus status, String message) {
    this.appointment = appointment;
    this.status = status;
    this.message = message;
  }

  public Long getId() { return id; }
  public Appointment getAppointment() { return appointment; }
  public AppointmentStatus getStatus() { return status; }
  public String getMessage() { return message; }
  public Instant getCreatedAt() { return createdAt; }
}
