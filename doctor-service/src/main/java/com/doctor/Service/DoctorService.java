package com.doctor.Service;

import com.doctor.Entity.Doctor;
import com.doctor.Entity.DoctorStatus;
import com.doctor.Repository.DoctorRepository;
import com.doctor.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DoctorService {
    private static final Logger logger = LoggerFactory.getLogger(DoctorService.class);
    @Autowired
    private DoctorRepository doctorRepository;

    public Doctor addDoctor(Doctor doctor) throws Exception {
        Optional<Doctor> optionalDoctor = doctorRepository.findByEmail(doctor.getEmail());
        if(optionalDoctor.isPresent()) {
            logger.error("Failed to add doctor: A doctor with email {} already exists", doctor.getEmail());
            throw new Exception("A doctor with this email already exists");
        }
        doctor.setStatus(DoctorStatus.fromValue(doctor.getStatus()).toValue());
        Doctor doctorEntity= doctorRepository.save(doctor);
        logger.debug("Saved doctor with id: {}", doctorEntity.getId());
        return doctorEntity;
    }

    public Doctor getDoctorById(long id) {
        Optional<Doctor> doctor = doctorRepository.findById(id);
        if(doctor.isEmpty()) {
            logger.error("Doctor not found with id: {}", id);
            throw new ResourceNotFoundException("doctor not found");
        }
        logger.info("Doctor fetched successfully with id: {}", id);
        return doctor.get();
    }
    public List<Doctor> getAllDoctors() {
        List<Doctor> doctorList = doctorRepository.findAll();
        logger.debug("Number of doctors fetched: {}", doctorList.size());
        return new ArrayList<>(doctorList);
    }
    public Doctor getDoctorByEmail(String email) throws ResourceNotFoundException {
        Optional<Doctor> doctor = doctorRepository.findByEmail(email);
        if(doctor.isEmpty()) {
            logger.error("Doctor not found with email: {}", email);
            throw new ResourceNotFoundException("doctor not found");
        }
        logger.info("Doctor fetched successfully with email: {}", email);
        return doctor.get();
    }
    public Doctor updateDoctorById(long id, Doctor doctor) throws ResourceNotFoundException {

        // Check if the doctor exists
        Optional<Doctor> existingDoctor = doctorRepository.findById(id);
        if (existingDoctor.isEmpty()) {
            logger.error("Failed to update doctor: Doctor not found with id: {}", id);
            throw new ResourceNotFoundException("Doctor not found with id: " + id);
        }

        // Get the existing doctor entity
        Doctor doctorToUpdate = existingDoctor.get();

        // Update the fields of the existing doctor with the new values
        doctorToUpdate.setId(id);
        doctorToUpdate.setFirstName(doctor.getFirstName());
        doctorToUpdate.setLastName(doctor.getLastName());
        doctorToUpdate.setEmail(doctor.getEmail());
        doctorToUpdate.setPhone(doctor.getPhone());
        doctorToUpdate.setSpeciality(doctor.getSpeciality());
        doctorToUpdate.setYearsOfExperience(doctor.getYearsOfExperience());
        doctorToUpdate.setStatus(DoctorStatus.fromValue(doctor.getStatus()).toValue());

        // Log the update operation
        logger.debug("Updated doctor with id: {}", id);

        // Save the updated doctor entity back to the repository
        return doctorRepository.save(doctorToUpdate);
    }


    public void deleteDoctorById(long id) throws ResourceNotFoundException {
        Optional<Doctor> optionalDoctor = doctorRepository.findById(id);
        if (optionalDoctor.isEmpty()) {
            logger.error("Failed to delete doctor: Doctor not found with id: {}", id);
            throw new ResourceNotFoundException("doctor not found with id: " + id);
        }
        Doctor doctor = optionalDoctor.get();
        doctor.setStatus(DoctorStatus.fromValue("DISABLED").toValue()) ;
        doctorRepository.save(doctor); // Delete the doctor by UUID
        logger.info("Doctor deleted successfully with id: {}", id);
    }

}
