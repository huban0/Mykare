package com.mykare.appointments.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
  @Bean
  DirectExchange appointmentExchange(@Value("${app.messaging.exchange}") String exchange) {
    return ExchangeBuilder.directExchange(exchange).durable(true).build();
  }

  @Bean
  Queue notificationQueue(@Value("${app.messaging.queue}") String queue) {
    return QueueBuilder.durable(queue).build();
  }

  @Bean
  Binding bookedBinding(DirectExchange appointmentExchange, Queue notificationQueue,
      @Value("${app.messaging.booking-routing-key}") String routingKey) {
    return BindingBuilder.bind(notificationQueue).to(appointmentExchange).with(routingKey);
  }

  @Bean
  Binding cancelledBinding(DirectExchange appointmentExchange, Queue notificationQueue,
      @Value("${app.messaging.cancellation-routing-key}") String routingKey) {
    return BindingBuilder.bind(notificationQueue).to(appointmentExchange).with(routingKey);
  }

  @Bean
  MessageConverter jsonMessageConverter() {
    return new Jackson2JsonMessageConverter();
  }
}
