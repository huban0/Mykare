package com.mykare.appointments.appointment;

import com.mykare.appointments.user.AppUser;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.OffsetDateTime;

@Entity
@Table(name = "appointments",
    uniqueConstraints = @UniqueConstraint(name = "uk_doctor_slot_active", columnNames = {"doctor_id", "slot_start", "active_booking"}))
public class Appointment {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  private AppUser user;

  @Column(name = "doctor_id", nullable = false, length = 80)
  private String doctorId;

  @Column(nullable = false, length = 120)
  private String doctorName;

  @Column(name = "slot_start", nullable = false)
  private OffsetDateTime slotStart;

  @Column(name = "slot_end", nullable = false)
  private OffsetDateTime slotEnd;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 32)
  private AppointmentStatus status = AppointmentStatus.BOOKED;

  @Column(name = "active_booking")
  private Boolean activeBooking = true;

  @Column(nullable = false, updatable = false)
  private Instant createdAt = Instant.now();

  @Column(nullable = false)
  private Instant updatedAt = Instant.now();

  @Version
  private Long version;

  @PreUpdate
  void touch() {
    updatedAt = Instant.now();
  }

  public Long getId() { return id; }
  public AppUser getUser() { return user; }
  public void setUser(AppUser user) { this.user = user; }
  public String getDoctorId() { return doctorId; }
  public void setDoctorId(String doctorId) { this.doctorId = doctorId; }
  public String getDoctorName() { return doctorName; }
  public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
  public OffsetDateTime getSlotStart() { return slotStart; }
  public void setSlotStart(OffsetDateTime slotStart) { this.slotStart = slotStart; }
  public OffsetDateTime getSlotEnd() { return slotEnd; }
  public void setSlotEnd(OffsetDateTime slotEnd) { this.slotEnd = slotEnd; }
  public AppointmentStatus getStatus() { return status; }
  public void setStatus(AppointmentStatus status) { this.status = status; }
  public Boolean getActiveBooking() { return activeBooking; }
  public void setActiveBooking(Boolean activeBooking) { this.activeBooking = activeBooking; }
  public Instant getCreatedAt() { return createdAt; }
  public Instant getUpdatedAt() { return updatedAt; }
}
