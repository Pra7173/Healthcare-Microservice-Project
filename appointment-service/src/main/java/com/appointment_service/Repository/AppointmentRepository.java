package com.appointment_service.Repository;

import com.appointment_service.Entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    
    List<Appointment> findByDoctorId(long doctorId);

    List<Appointment> findByPatientId(long patientId);
}
