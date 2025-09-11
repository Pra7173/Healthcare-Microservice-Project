package com.appointment_service.Service;

import com.appointment_service.DTO.AppointmentEvent;
import com.appointment_service.Entity.Appointment;
import com.appointment_service.Entity.AppointmentStatus;
import com.appointment_service.Entity.Doctor;
import com.appointment_service.Entity.Patient;
import com.appointment_service.Repository.AppointmentRepository;
import com.appointment_service.request.AppointmentRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
public class AppointmentService {
    @Autowired
    private KafkaTemplate<String, AppointmentEvent> kafkaTemplate;
    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private AppointmentRepository appointmentRepository;
    @Value("${spring.kafka.topic.name}")
    private String topicName;
    @Value("${doctor.service.url}")
    private String doctorServiceUrl;

    @Value("${patient.service.url}")
    private String patientServiceUrl;
    private static final Logger logger = LoggerFactory.getLogger(AppointmentService.class);



    public Appointment bookAppointment(AppointmentRequest appointmentRequest) {
        Doctor doctor = fetchDoctorDetails(appointmentRequest.getDoctorId());
        logger.info("Fetched doctor details inside book appointment: {}", doctor);

        // Fetch and validate patient details
        Patient patient = fetchPatientDetails(appointmentRequest.getPatientId());
        logger.info("Fetched patient details inside book appointment: {}", patient);

        Appointment newAppointment = new Appointment();
        newAppointment.setDoctor(doctor.getId());
        newAppointment.setPatient(patient.getId());
        newAppointment.setAppointmentTime(appointmentRequest.getAppointmentTime());
        newAppointment.setDoctorComments(appointmentRequest.getDoctorComments());
        newAppointment.setNotes(appointmentRequest.getNotes());
        newAppointment.setStatus(AppointmentStatus.PENDING);

        Appointment bookedAppointment = appointmentRepository.save(newAppointment);
        AppointmentEvent appointmentEvent = new AppointmentEvent("Book-Appointment", bookedAppointment);
        sendEventToKafka(topicName, "book",appointmentEvent);
        return bookedAppointment;
    }

    private Patient fetchPatientDetails(long patientId) {
        return restTemplate.getForObject(patientServiceUrl+"/"+patientId, Patient.class);
    }

    private Doctor fetchDoctorDetails(long doctorId) {
        return restTemplate.getForObject(doctorServiceUrl+"/"+doctorId, Doctor.class);
    }

    private void sendEventToKafka(String topicName, String key, AppointmentEvent appointmentEvent){
        CompletableFuture<SendResult<String, AppointmentEvent>> future =
                kafkaTemplate.send(topicName, "book", appointmentEvent);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                logger.info("Event published successfully: {}", appointmentEvent);
            } else {
                logger.error("Failed to publish event to Kafka: {}", ex.getMessage(), ex);
            }
        });
    }

    public List<Appointment> getByDoctorId(long doctorId) {

        return  appointmentRepository.findByDoctorId(doctorId);
    }

    public List<Appointment> getByPatientId(long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll(Sort.by(Sort.Direction.ASC));
    }

    public String updateAppointment(AppointmentRequest appointmentRequest) {
        Optional<Appointment> optionalAppointment = appointmentRepository.findById(appointmentRequest.getId());

        if (optionalAppointment.isEmpty()) {
            String errorMessage = "No Appointment found with id: " + appointmentRequest.getId();
            logger.error(errorMessage);
            return errorMessage;
        }
        Appointment existingAppointment = optionalAppointment.get();
        try {
            // Update doctor if provided
            Doctor doctor = fetchDoctorDetails(appointmentRequest.getDoctorId());
            existingAppointment.setDoctor(doctor.getId());
            Patient patient= fetchPatientDetails(appointmentRequest.getPatientId());
            existingAppointment.setDoctor(doctor.getId());

            if (appointmentRequest.getAppointmentTime() != null) {
                existingAppointment.setAppointmentTime(appointmentRequest.getAppointmentTime());
            }
            if (appointmentRequest.getDoctorComments() != null) {
                existingAppointment.setDoctorComments(appointmentRequest.getDoctorComments());
            }
            if (appointmentRequest.getNotes() != null) {
                existingAppointment.setNotes(appointmentRequest.getNotes());
            }
            if (appointmentRequest.getStatus() != null) {
                existingAppointment.setStatus(AppointmentStatus.valueOf(
                        appointmentRequest.getStatus()));
            }
            appointmentRepository.save(existingAppointment);
            sendEventToKafka(topicName,"update",new AppointmentEvent("Update-Appointment",existingAppointment));

            logger.info("Appointment updated successfully with id: {}", existingAppointment.getId());
            return "Appointment updated successfully with id: " + existingAppointment.getId();

        } catch (Exception e) {
            logger.error("Error updating appointment with id {}: {}", appointmentRequest.getId(), e.getMessage());
            return "Error updating appointment: " + e.getMessage();
        }
    }

}
