package com.mykare.appointments.slot;

import com.mykare.appointments.appointment.AppointmentRepository;
import com.mykare.appointments.slot.SlotDtos.SlotResponse;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/slots")
public class SlotController {
  private final AppointmentRepository appointments;

  public SlotController(AppointmentRepository appointments) {
    this.appointments = appointments;
  }

  @GetMapping
  public List<SlotResponse> availableSlots(@RequestParam(defaultValue = "doc-1") String doctorId) {
    String doctorName = switch (doctorId) {
      case "doc-2" -> "Dr. Meera Nair";
      case "doc-3" -> "Dr. Arjun Shah";
      default -> "Dr. Aisha Menon";
    };
    OffsetDateTime base = OffsetDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0);
    List<SlotResponse> slots = new ArrayList<>();
    for (int day = 0; day < 5; day++) {
      for (int hour = 9; hour <= 16; hour++) {
        OffsetDateTime start = base.plusDays(day).withHour(hour);
        boolean available = !appointments.existsByDoctorIdAndSlotStartAndActiveBookingTrue(doctorId, start);
        slots.add(new SlotResponse(doctorId, doctorName, start, start.plusMinutes(30), available));
      }
    }
    return slots;
  }
}
