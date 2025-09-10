package com.patient.Service;

import com.patient.Entity.Patient;
import com.patient.Exception.ResourceNotFoundException;
import com.patient.Repository.PatientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PatientService {
    private static final Logger logger = LoggerFactory.getLogger(PatientService.class);

    @Autowired
    private PatientRepository patientRepository;

    public List<Patient> getAllPatients() {
        List<Patient> patientList = patientRepository.findAll();
        logger.debug("Number of patients fetched: {}", patientList.size());
        return new ArrayList<>(patientList);
    }

    public Patient addPatient(Patient patient) throws Exception {
        Optional<Patient> optionalPatient = patientRepository.findByEmail(patient.getEmail());
        if(optionalPatient.isPresent()) {
            logger.error("Failed to add patient: A patient with email {} already exists", patient.getEmail());
            throw new Exception("A patient with this email already exists");
        }

        Patient patientEntity = patientRepository.save(patient);
        logger.debug("Saved patient with id: {}", patientEntity.getId());
        return patientEntity;
    }

    public Patient getPatientById(long id) throws ResourceNotFoundException {
        Optional<Patient> patient = patientRepository.findById(id);
        if(patient.isEmpty()) {
            logger.error("Doctor not found with id: {}", id);
            throw new ResourceNotFoundException("patient not found");
        }
        logger.info("Doctor fetched successfully with id: {}", id);
        return patient.get();
    }

    public Patient getPatientByEmail(String email) throws ResourceNotFoundException {
        Optional<Patient> patient = patientRepository.findByEmail(email);
        if(patient.isEmpty()) {
            logger.error("Doctor not found with email: {}", email);
            throw new ResourceNotFoundException("patient not found");
        }
        logger.info("Doctor fetched successfully with email: {}", email);
        return patient.get();
    }

    public Patient updatePatientById(long id, Patient patient) throws ResourceNotFoundException {
        // Check if the patient exists
        Optional<Patient> existingDoctor = patientRepository.findById(id);
        if (existingDoctor.isEmpty()) {
            logger.error("Failed to update patient: Doctor not found with id: {}", id);
            throw new ResourceNotFoundException("Doctor not found with id: " + id);
        }

        // Get the existing patient entity
        Patient patientToUpdate = existingDoctor.get();

        patientToUpdate.setFirstName(patient.getFirstName());
        patientToUpdate.setLastName(patient.getLastName());
        patientToUpdate.setEmail(patient.getEmail());
        patientToUpdate.setPhone(patient.getPhone());
        patientToUpdate.setAge(patient.getAge());

        // Log the update operation
        logger.debug("Updated patient with id: {}", id);

        // Save the updated patient entity back to the repository
        return patientRepository.save(patientToUpdate);
    }


    public void deletePatientById(long id) throws ResourceNotFoundException {
        if (!patientRepository.existsById(id)) {
            logger.error("Failed to delete patient: {}", id);
            throw new ResourceNotFoundException("patient not found with id: " + id);
        }
        patientRepository.deleteById(id); // Delete the patient by UUID
        logger.info("Doctor deleted successfully with id: {}", id);
    }


}
