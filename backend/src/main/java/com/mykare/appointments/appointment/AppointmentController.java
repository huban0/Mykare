package com.mykare.appointments.appointment;

import com.mykare.appointments.appointment.AppointmentDtos.AppointmentResponse;
import com.mykare.appointments.appointment.AppointmentDtos.CreateAppointmentRequest;
import com.mykare.appointments.user.AppUser;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
  private final AppointmentService appointmentService;

  public AppointmentController(AppointmentService appointmentService) {
    this.appointmentService = appointmentService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public AppointmentResponse create(@AuthenticationPrincipal AppUser user,
      @Valid @RequestBody CreateAppointmentRequest request) {
    return appointmentService.create(user, request);
  }

  @PostMapping("/{id}/cancel")
  public AppointmentResponse cancel(@AuthenticationPrincipal AppUser user, @PathVariable Long id) {
    return appointmentService.cancel(user, id);
  }

  @GetMapping
  public List<AppointmentResponse> list(@AuthenticationPrincipal AppUser user) {
    return appointmentService.list(user);
  }
}
