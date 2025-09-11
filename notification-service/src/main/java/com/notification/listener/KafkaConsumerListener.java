package com.notification.listener;

import com.notification.DTO.AppointmentEvent;
import com.notification.Entity.Appointment;
import com.notification.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka Consumer Listener to process messages from the Kafka topic.
 */
@Component
public class KafkaConsumerListener {

	// Logger for debugging and monitoring
	private static final Logger logger = LoggerFactory.getLogger(KafkaConsumerListener.class);

	// Service for triggering email notifications
	@Autowired
	private EmailService emailService;
	@Value("${spring.kafka.topic.name}")
	private String topicName;
	@Value("${spring.kafka.consumer.group-id}")
	private String groupId;

	/**
	 * Kafka listener method to process messages from the specified topic and partition.
	 *
	 * @param appointmentEvent Appointment Event received from the Kafka topic.
	 */
	@KafkaListener(topics= "${spring.kafka.topic.name}", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "kafkaListenerContainerFactory")
	public void listen(AppointmentEvent appointmentEvent) {
		try {

			logger.info("Listening on topic: {}", topicName);

			// Deserialize the JSON message into an Appointment object
			Appointment appointment = appointmentEvent.getAppointment();
			String eventType= appointmentEvent.getEventType();
			if(eventType.equalsIgnoreCase("Book-Appointment")){
				logger.info("Book appointment : {}",appointment);
			} else logger.info("Update appointment : {}",appointment);

			// Trigger email notifications based on appointment details
			emailService.triggerEmailNotification(appointment);

			logger.info("Email notification sent for Appointment ID: {}", appointment.getId());
		} catch (Exception ex) {
			// Catch any other unexpected exceptions
			logger.error("Unexpected error while processing message: {}", ex.getMessage());
		}
	}
}
