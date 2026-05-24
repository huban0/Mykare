package com.mykare.appointments.notification;

import com.mykare.appointments.appointment.AppointmentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class NotificationDtos {
  private NotificationDtos() {}

  public record ProcessingStatusRequest(
      @NotNull AppointmentStatus status,
      @NotBlank String message) {}
}
