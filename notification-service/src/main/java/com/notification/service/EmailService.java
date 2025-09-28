package com.notification.service;

import com.notification.Entity.Appointment;
import com.notification.Entity.Doctor;
import com.notification.Entity.Patient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.format.DateTimeFormatter;

@Service
public class EmailService {

    private static final String APPOINTMENT_PENDING_SUBJECT = "Appointment Pending Approval";
    private static final String APPOINTMENT_CONFIRMED_SUBJECT = "Appointment Confirmed";
    private static final String APPOINTMENT_REJECTED_SUBJECT = "Appointment Rejected";
    private static final String APPOINTMENT_UPDATED_SUBJECT = "Appointment Update";
    private static final String APPOINTMENT_COMPLETED_SUBJECT = "Appointment Completed";

    private static final String APPOINTMENT_PENDING_EMAIL_BODY = "Dear Doctor,\n\nYour appointment with Patient: %s is currently pending approval.\nAppointment Date and Time: %s\nNotes: %s\nDoctor's Comments: %s\n\nThank you,\nPranav Rustogi";
    private static final String APPOINTMENT_CONFIRMED_EMAIL_BODY = "Dear Patient,\n\nYour appointment with Doctor: %s has been confirmed.\nAppointment Date and Time: %s\nNotes: %s\nDoctor's Comments: %s\n\nThank you,\nPranav Rustogi";
    private static final String APPOINTMENT_REJECTED_EMAIL_BODY = "Dear Patient,\n\nWe regret to inform you that your appointment with Doctor: %s has been rejected.\nAppointment Date and Time: %s\nNotes: %s\nDoctor's Comments: %s\nPlease contact support for further assistance.\n\nThank you,\nPranav Rustogi";
    private static final String APPOINTMENT_UPDATED_EMAIL_BODY = "Dear Patient,\n\nYour appointment with Doctor: %s has been updated.\nAppointment Date and Time: %s\nNotes: %s\nDoctor's Comments: %s\n\nThank you,\nPranav Rustogi";
    private static final String APPOINTMENT_COMPLETED_EMAIL_BODY = "Dear Patient,\n\nYour appointment with Doctor" +
            ": %s has been successfully completed.\nAppointment Date and Time: %s\nNotes: %s\nDoctor's Comments: %s\n\nThank you,\nPranav Rustogi";

    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd MMMM yyyy, hh:mm a");

    @Value("${spring.mail.username}")
    private String FROM_ADDRESS;

    @Autowired
    private JavaMailSender emailSender;

    @Value("${doctor.service.url}")
    private String doctorServiceUrl;

    @Value("${patient.service.url}")
    private String patientServiceUrl;

    @Autowired
    private RestTemplate restTemplate;

    private Patient fetchPatientDetails(long patientId) {
        return restTemplate.getForObject(patientServiceUrl+"/"+patientId, Patient.class);
    }

    private Doctor fetchDoctorDetails(long doctorId) {
        return restTemplate.getForObject(doctorServiceUrl+"/"+doctorId, Doctor.class);
    }

    private void sendSimpleMessage(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(FROM_ADDRESS);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);

            emailSender.send(message);
        } catch (MailException exception) {
            exception.printStackTrace();
        }
    }

    public void triggerEmailNotification(Appointment appointment) {
        //  Fetch Doctor's Detail from Doctor Service
        Doctor doctor= fetchDoctorDetails(appointment.getDoctor());
        //  Fetch Patient's Detail from Patient Service
        Patient patient= fetchPatientDetails(appointment.getPatient());

        String to, subject, text;
        String doctorName = doctor.getFirstName() + " " + doctor.getLastName();
        String patientName = patient.getFirstName() + " " + patient.getLastName();
        String appointmentNotes = appointment.getNotes().isEmpty() ? "N/A" : appointment.getNotes();
        String doctorComments = appointment.getDoctorComments().isEmpty() ? "N/A" : appointment.getDoctorComments();

        switch (appointment.getStatus()) {
            case PENDING:
                to = doctor.getEmail();
                subject = APPOINTMENT_PENDING_SUBJECT;
                text = String.format(
                        APPOINTMENT_PENDING_EMAIL_BODY,
                        patientName,
                        appointment.getAppointmentTime().format(dateTimeFormatter),
                        appointmentNotes,
                        doctorComments
                );
                break;

            case CONFIRMED:
                to = patient.getEmail();
                subject = APPOINTMENT_CONFIRMED_SUBJECT;
                text = String.format(
                        APPOINTMENT_CONFIRMED_EMAIL_BODY,
                        doctorName,
                        appointment.getAppointmentTime().format(dateTimeFormatter),
                        appointmentNotes,
                        doctorComments
                );
                break;

            case REJECTED:
                to = patient.getEmail();
                subject = APPOINTMENT_REJECTED_SUBJECT;
                text = String.format(
                        APPOINTMENT_REJECTED_EMAIL_BODY,
                        doctorName,
                        appointment.getAppointmentTime().format(dateTimeFormatter),
                        appointmentNotes,
                        doctorComments
                );
                break;

            case COMPLETED:
                to = patient.getEmail();
                subject = APPOINTMENT_COMPLETED_SUBJECT;
                text = String.format(
                        APPOINTMENT_COMPLETED_EMAIL_BODY,
                        doctorName,
                        appointment.getAppointmentTime().format(dateTimeFormatter),
                        appointmentNotes,
                        doctorComments
                );
                break;

            default:
                to = patient.getEmail();
                subject = APPOINTMENT_UPDATED_SUBJECT;
                text = String.format(
                        APPOINTMENT_UPDATED_EMAIL_BODY,
                        doctorName,
                        appointment.getAppointmentTime().format(dateTimeFormatter),
                        appointmentNotes,
                        doctorComments
                );
        }

        sendSimpleMessage(to, subject, text);
    }
}
