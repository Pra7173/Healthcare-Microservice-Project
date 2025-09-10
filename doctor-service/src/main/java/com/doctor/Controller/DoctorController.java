package com.doctor.Controller;

import com.doctor.Entity.Doctor;
import com.doctor.Service.DoctorService;

import com.doctor.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(originPatterns = "*")
@RequestMapping("/api/v1/doctor")
public class DoctorController {

    private static final Logger logger = LoggerFactory.getLogger(DoctorController.class);

    @Autowired
    private DoctorService doctorService;

    @GetMapping("/{id}")
    public ResponseEntity<?> getDoctorById(@PathVariable long id) throws ResourceNotFoundException {
        try {
            Doctor doctor = doctorService.getDoctorById(id);
            logger.info("Doctor fetched successfully");
            return ResponseEntity.status(200).body(doctor);
        } catch (Exception e) {
            logger.error("Error fetching doctor with id: {} {}", id, e.getMessage());
            String errorMessage = "Error fetching doctor's details";
            if (e.getMessage() != null && !e.getMessage().isBlank()) {
                errorMessage += ": " + e.getMessage();
            }
            logger.error(errorMessage);
            return ResponseEntity.status(500).body(errorMessage);
        }

    }

    @GetMapping("/email/{email}")
    public ResponseEntity<?> getDoctorByEmail(@PathVariable String email) throws ResourceNotFoundException {
        try {
            Doctor doctor = doctorService.getDoctorByEmail(email);
            logger.info("Doctor fetched successfully");
            return ResponseEntity.status(200).body(doctor);
        } catch (Exception e) {
            logger.error("Error fetching doctor with email: {} {}", email, e.getMessage());
            String errorMessage = "Error fetching doctor's details";
            if (e.getMessage() != null && !e.getMessage().isBlank()) {
                errorMessage += ": " + e.getMessage();
            }
            logger.error(errorMessage);
            return ResponseEntity.status(500).body(errorMessage);
        }
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllDoctors() throws Exception {
        try {
            List<Doctor> doctors = doctorService.getAllDoctors();
            logger.info("Fetched doctors successfully");
            return ResponseEntity.status(200).body(doctors);
        } catch (Exception e) {
            logger.error("Error fetching doctors: " + e.getMessage());
            String errorMessage = "Error fetching doctors";
            if (e.getMessage() != null && !e.getMessage().isBlank()) {
                errorMessage += ": " + e.getMessage();
            }
            logger.error(errorMessage);
            return ResponseEntity.status(500).body(errorMessage);
        }
    }

    @PostMapping
    public ResponseEntity<?> saveDoctor(@Valid @RequestBody Doctor doctor) throws Exception {
        try {
            Doctor savedDoctor = doctorService.addDoctor(doctor);
            logger.info("Doctor saved successfully");
            return ResponseEntity.status(200).body(savedDoctor);
        } catch(Exception e) {
            logger.error("Error saving doctor: " + e.getMessage());
            return ResponseEntity.status(500).body("Error saving doctor");
        }

    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateDoctor(@Valid @RequestBody Doctor doctor, @PathVariable long id) throws Exception {
        try {
            Doctor updatedDoctor = doctorService.updateDoctorById(id, doctor);
            logger.info("Doctor updated successfully");
            return ResponseEntity.status(200).body(updatedDoctor);
        } catch(Exception e) {
            logger.error("Error updating doctor: " + e.getMessage());
            return ResponseEntity.status(500).body("Error updating doctor");
        }

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDoctor(@PathVariable long id) throws Exception {
        try {
            doctorService.deleteDoctorById(id);
            return ResponseEntity.status(200).body("Doctor deleted successfully");
        } catch(Exception e) {
            logger.error("Error deleting doctor: " + e.getMessage());
            return ResponseEntity.status(500).body("Error deleting doctor");
        }

    }
}
