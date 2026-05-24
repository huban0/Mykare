package com.mykare.appointments.appointment;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;

public final class AppointmentDtos {
  private AppointmentDtos() {}

  public record CreateAppointmentRequest(
      @NotBlank String doctorId,
      @NotBlank String doctorName,
      @NotNull @Future OffsetDateTime slotStart) {}

  public record AppointmentResponse(
      Long id,
      String doctorId,
      String doctorName,
      OffsetDateTime slotStart,
      OffsetDateTime slotEnd,
      AppointmentStatus status,
      Instant createdAt,
      Instant updatedAt,
      List<LogResponse> history) {}

  public record LogResponse(AppointmentStatus status, String message, Instant createdAt) {}
}
