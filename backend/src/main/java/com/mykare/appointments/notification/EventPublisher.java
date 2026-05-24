package com.mykare.appointments.notification;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class EventPublisher {
  private final RabbitTemplate rabbitTemplate;
  private final String exchange;
  private final String bookingRoutingKey;
  private final String cancellationRoutingKey;

  public EventPublisher(RabbitTemplate rabbitTemplate,
      @Value("${app.messaging.exchange}") String exchange,
      @Value("${app.messaging.booking-routing-key}") String bookingRoutingKey,
      @Value("${app.messaging.cancellation-routing-key}") String cancellationRoutingKey) {
    this.rabbitTemplate = rabbitTemplate;
    this.exchange = exchange;
    this.bookingRoutingKey = bookingRoutingKey;
    this.cancellationRoutingKey = cancellationRoutingKey;
  }

  public void publishBooked(AppointmentEvent event) {
    rabbitTemplate.convertAndSend(exchange, bookingRoutingKey, event);
  }

  public void publishCancelled(AppointmentEvent event) {
    rabbitTemplate.convertAndSend(exchange, cancellationRoutingKey, event);
  }
}
