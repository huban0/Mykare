package com.mykare.appointments.slot;

import java.time.OffsetDateTime;

public final class SlotDtos {
  private SlotDtos() {}

  public record SlotResponse(String doctorId, String doctorName, OffsetDateTime start, OffsetDateTime end, boolean available) {}
}
