package com.mykare.appointments.notification;

import java.time.OffsetDateTime;

public record AppointmentEvent(
    String eventType,
    Long appointmentId,
    Long userId,
    String userEmail,
    String userName,
    String doctorId,
    String doctorName,
    OffsetDateTime slotStart,
    OffsetDateTime slotEnd) {}
