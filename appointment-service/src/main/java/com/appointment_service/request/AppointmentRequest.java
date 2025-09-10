package com.appointment_service.request;


import com.appointment_service.utils.ValidEnum;
import com.appointment_service.Entity.AppointmentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents a request payload for creating or updating an appointment.
 * Includes necessary fields like doctor ID, patient ID, appointment time, and status.
 */

public class AppointmentRequest implements Serializable {

    /**
     * Unique identifier for the appointment (optional for creation).
     */
    private long id;

    /**
     * Unique identifier for the doctor associated with the appointment.
     */
    @NotNull(message = "Doctor ID must not be null")
    private long doctorId;

    /**
     * Unique identifier for the patient associated with the appointment.
     */
    @NotNull(message = "Patient ID must not be null")
    private long patientId;

    /**
     * The scheduled time for the appointment.
     */
    @NotNull(message = "Appointment time must not be null")
    private LocalDateTime appointmentTime;

    /**
     * Status of the appointment (e.g., PENDING, CONFIRMED, REJECTED).
     * Must match a valid value from {@link AppointmentStatus}.
     */
    @NotNull(message = "Status must be provided")
    @ValidEnum(message = "Status must be valid", enumClass = AppointmentStatus.class)
    private String status;

    /**
     * Notes associated with the appointment (max 200 characters).
     */
    @NotBlank(message = "Notes must not be blank")
    @Size(max = 200, message = "Notes must be 200 characters or less")
    private String notes;

    /**
     * Comments provided by the doctor (optional, max 200 characters).
     */
    @Size(max = 200, message = "Doctor comments must be 200 characters or less")
    private String doctorComments;
    public AppointmentRequest(){}

    public AppointmentRequest(long id, long doctorId, long patientId, LocalDateTime appointmentTime, String status, String notes, String doctorComments) {
        this.id = id;
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.appointmentTime = appointmentTime;
        this.status = status;
        this.notes = notes;
        this.doctorComments = doctorComments;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @NotNull(message = "Doctor ID must not be null")
    public long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(@NotNull(message = "Doctor ID must not be null") long doctorId) {
        this.doctorId = doctorId;
    }

    @NotNull(message = "Patient ID must not be null")
    public long getPatientId() {
        return patientId;
    }

    public void setPatientId(@NotNull(message = "Patient ID must not be null") long patientId) {
        this.patientId = patientId;
    }

    public @NotNull(message = "Appointment time must not be null") LocalDateTime getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(@NotNull(message = "Appointment time must not be null") LocalDateTime appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public @NotNull(message = "Status must be provided") String getStatus() {
        return status;
    }

    public void setStatus(@NotNull(message = "Status must be provided") String status) {
        this.status = status;
    }

    public @NotBlank(message = "Notes must not be blank") @Size(max = 200, message = "Notes must be 200 characters or less") String getNotes() {
        return notes;
    }

    public void setNotes(@NotBlank(message = "Notes must not be blank") @Size(max = 200, message = "Notes must be 200 characters or less") String notes) {
        this.notes = notes;
    }

    public @Size(max = 200, message = "Doctor comments must be 200 characters or less") String getDoctorComments() {
        return doctorComments;
    }

    public void setDoctorComments(@Size(max = 200, message = "Doctor comments must be 200 characters or less") String doctorComments) {
        this.doctorComments = doctorComments;
    }

}
