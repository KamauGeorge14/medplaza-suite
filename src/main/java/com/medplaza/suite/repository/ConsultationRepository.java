package com.medplaza.suite.repository;

import com.medplaza.suite.model.Consultation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConsultationRepository extends JpaRepository<Consultation, Long> {
    List<Consultation> findByPatientIdOrderByCreatedAtDesc(Long patientId);
    List<Consultation> findByDoctorIdOrderByCreatedAtDesc(Long doctorId);
    Optional<Consultation> findByAppointmentId(Long appointmentId);
}
