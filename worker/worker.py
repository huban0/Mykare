import json
import logging
import os
import time

import pika
import requests


logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(message)s")

RABBITMQ_HOST = os.getenv("RABBITMQ_HOST", "localhost")
RABBITMQ_PORT = int(os.getenv("RABBITMQ_PORT", "5672"))
RABBITMQ_USERNAME = os.getenv("RABBITMQ_USERNAME", "guest")
RABBITMQ_PASSWORD = os.getenv("RABBITMQ_PASSWORD", "guest")
QUEUE_NAME = os.getenv("QUEUE_NAME", "appointments.notifications")
BACKEND_URL = os.getenv("BACKEND_URL", "http://localhost:8080")


def update_status(appointment_id, status, message):
    url = f"{BACKEND_URL}/api/internal/appointments/{appointment_id}/processing-status"
    response = requests.patch(url, json={"status": status, "message": message}, timeout=10)
    response.raise_for_status()


def process_event(event):
    appointment_id = event["appointmentId"]
    event_type = event.get("eventType", "APPOINTMENT_BOOKED")
    user_email = event.get("userEmail", "patient@example.com")
    doctor_name = event.get("doctorName", "Doctor")
    slot_start = event.get("slotStart", "")

    logging.info("Processing %s for appointment %s", event_type, appointment_id)
    update_status(appointment_id, "NOTIFICATION_PENDING", "Python worker received notification event")

    time.sleep(1)
    action = "cancelled" if event_type == "APPOINTMENT_CANCELLED" else "booked"
    logging.info("Notification sent to %s: appointment %s with %s at %s", user_email, action, doctor_name, slot_start)
    update_status(appointment_id, "NOTIFICATION_SENT", "Notification sent by Python worker")


def on_message(channel, method, properties, body):
    try:
        event = json.loads(body.decode("utf-8"))
        process_event(event)
        channel.basic_ack(delivery_tag=method.delivery_tag)
    except Exception as exc:
        logging.exception("Event processing failed: %s", exc)
        try:
            if "event" in locals() and event.get("appointmentId"):
                update_status(event["appointmentId"], "NOTIFICATION_FAILED", str(exc)[:450])
        finally:
            channel.basic_nack(delivery_tag=method.delivery_tag, requeue=False)


def main():
    credentials = pika.PlainCredentials(RABBITMQ_USERNAME, RABBITMQ_PASSWORD)
    parameters = pika.ConnectionParameters(
        host=RABBITMQ_HOST,
        port=RABBITMQ_PORT,
        credentials=credentials,
        heartbeat=30,
        blocked_connection_timeout=60,
    )

    while True:
        try:
            connection = pika.BlockingConnection(parameters)
            channel = connection.channel()
            channel.queue_declare(queue=QUEUE_NAME, durable=True)
            channel.basic_qos(prefetch_count=1)
            channel.basic_consume(queue=QUEUE_NAME, on_message_callback=on_message)
            logging.info("Worker listening on queue %s", QUEUE_NAME)
            channel.start_consuming()
        except pika.exceptions.AMQPConnectionError:
            logging.warning("RabbitMQ unavailable, retrying in 5 seconds")
            time.sleep(5)


if __name__ == "__main__":
    main()
