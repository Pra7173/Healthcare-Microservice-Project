package com.appointment_service.DTO;

import com.appointment_service.Entity.Appointment;

public class AppointmentEvent {
    private String eventType;
    private Appointment appointment;
    public AppointmentEvent(){}

    public AppointmentEvent(String eventType, Appointment appointment) {
        this.eventType = eventType;
        this.appointment = appointment;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getEventType() {
        return eventType;
    }

    public void setAppointment(Appointment appointment) {
        this.appointment = appointment;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    @Override
    public String toString() {
        return "AppointmentEvent{" +
                "eventType='" + eventType + '\'' +
                ", appointment=" + appointment +
                '}';
    }
}
