package com.patient.Controller;

import com.patient.Entity.Patient;
import com.patient.Exception.ResourceNotFoundException;
import com.patient.Repository.PatientRepository;
import com.patient.Service.PatientService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@RestController
@CrossOrigin(originPatterns = "*")
@RequestMapping("/api/v1/patient")
public class PatientController {
    private static final Logger logger = LoggerFactory.getLogger(PatientController.class);

    @Autowired
    private PatientService patientService;

    @GetMapping("/{id}")
    public ResponseEntity<?> getPatientById(@PathVariable long id) throws ResourceNotFoundException {
        try {
            Patient patient = patientService.getPatientById(id);
            logger.info("Patient fetched successfully");
            return ResponseEntity.status(200).body(patient);
        } catch (Exception e) {
            logger.error("Error fetching patient with id: {} {}", id, e.getMessage());
            String errorMessage = "Error fetching patient's details";
            if (e.getMessage() != null && !e.getMessage().isBlank()) {
                errorMessage += ": " + e.getMessage();
            }
            return ResponseEntity.status(500).body(errorMessage);
        }

    }

    @GetMapping("/email/{email}")
    public ResponseEntity<?> getPatientByEmail(@PathVariable String email) throws ResourceNotFoundException {
        try {
            Patient patient = patientService.getPatientByEmail(email);
            logger.info("Patient fetched successfully");
            return ResponseEntity.status(200).body(patient);
        } catch (Exception e) {
            logger.error("Error fetching patient with email: {} {}", email, e.getMessage());
            String errorMessage = "Error fetching patient's details";
            if (e.getMessage() != null && !e.getMessage().isBlank()) {
                errorMessage += ": " + e.getMessage();
            }
            return ResponseEntity.status(500).body(errorMessage);
        }

    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllPatients() throws Exception {
        try {
            List<Patient> patients = patientService.getAllPatients();
            logger.info("Fetched patients successfully");
            return ResponseEntity.status(200).body(patients);
        } catch (Exception e) {
            logger.error("Error fetching patients: " + e.getMessage());
            String errorMessage = "Error fetching patients";
            if (e.getMessage() != null && !e.getMessage().isBlank()) {
                errorMessage += ": " + e.getMessage();
            }
            return ResponseEntity.status(500).body(errorMessage);
        }
    }

    @PostMapping("/")
    public ResponseEntity<?> savePatient(@Valid @RequestBody Patient patient) throws Exception {
        try {
            Patient savedPatient = patientService.addPatient(patient);
            logger.info("Patient saved successfully");
            return ResponseEntity.status(200).body(savedPatient);
        } catch(Exception e) {
            logger.error("Error saving patient: {}", e.getMessage());
            return ResponseEntity.status(500).body("Error saving patient");
        }

    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updatePatient(@Valid @RequestBody Patient patient, @PathVariable long id) throws Exception {
        try {
            Patient updatedPatient = patientService.updatePatientById(id, patient);
            logger.info("Patient updated successfully");
            return ResponseEntity.status(200).body(updatedPatient);
        } catch(Exception e) {
            logger.error("Error updating patient: " + e.getMessage());
            return ResponseEntity.status(500).body("Error updating patient");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePatient(@PathVariable long id) throws Exception {
        try {
            patientService.deletePatientById(id);
            return ResponseEntity.status(200).body("Patient deleted successfully");
        } catch(Exception e) {
            logger.error("Error deleting patient: " + e.getMessage());
            return ResponseEntity.status(500).body("Error deleting Patient");
        }
    }
}
