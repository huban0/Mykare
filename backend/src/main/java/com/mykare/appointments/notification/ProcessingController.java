package com.mykare.appointments.notification;

import com.mykare.appointments.appointment.AppointmentDtos.AppointmentResponse;
import com.mykare.appointments.appointment.AppointmentService;
import com.mykare.appointments.notification.NotificationDtos.ProcessingStatusRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/internal/appointments")
public class ProcessingController {
  private final AppointmentService appointmentService;

  public ProcessingController(AppointmentService appointmentService) {
    this.appointmentService = appointmentService;
  }

  @PatchMapping("/{id}/processing-status")
  public AppointmentResponse update(@PathVariable Long id, @Valid @RequestBody ProcessingStatusRequest request) {
    return appointmentService.updateProcessingStatus(id, request.status(), request.message());
  }
}
