package com.medplaza.suite.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;

/**
 * Represents a doctor's consultation record for an appointment.
 * Stores diagnosis, prescriptions, clinical notes, fee, and pharmacy referral status.
 */
@Entity
@Table(name = "consultation")
public class Consultation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long consultationId;

    @Column(name = "appointment_id")
    private Long appointmentId;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "doctor_id", nullable = false)
    private Long doctorId;

    /** Free-text diagnosis written by the doctor */
    @Column(columnDefinition = "TEXT")
    private String diagnosis;

    /**
     * JSON-encoded list of prescribed drugs.
     * Format: [{"drug":"Amoxicillin","dosage":"500mg","frequency":"3x daily","duration":"7 days"}, ...]
     */
    @Column(columnDefinition = "TEXT")
    private String prescriptions;

    /** General clinical notes, follow-up instructions etc. */
    @Column(columnDefinition = "TEXT")
    private String notes;

    /** Consultation / service fee — triggers Invoice creation on save */
    @Column(name = "consultation_fee", precision = 10, scale = 2)
    private BigDecimal consultationFee;

    /** If true, patient is referred to pharmacy — creates a Queue entry */
    @Column(name = "pharmacy_referral")
    private Boolean pharmacyReferral = false;

    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @Column(name = "follow_up_date")
    private LocalDate followUpDate;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Timestamp createdAt;

    // ── Getters & Setters ──────────────────────────────────────────────────────

    public Long getConsultationId()                    { return consultationId; }
    public void setConsultationId(Long consultationId) { this.consultationId = consultationId; }

    public Long getAppointmentId()                    { return appointmentId; }
    public void setAppointmentId(Long appointmentId)  { this.appointmentId = appointmentId; }

    public Long getPatientId()                 { return patientId; }
    public void setPatientId(Long patientId)   { this.patientId = patientId; }

    public Long getDoctorId()                  { return doctorId; }
    public void setDoctorId(Long doctorId)     { this.doctorId = doctorId; }

    public String getDiagnosis()               { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getPrescriptions()                  { return prescriptions; }
    public void setPrescriptions(String prescriptions) { this.prescriptions = prescriptions; }

    public String getNotes()               { return notes; }
    public void setNotes(String notes)     { this.notes = notes; }

    public BigDecimal getConsultationFee()                   { return consultationFee; }
    public void setConsultationFee(BigDecimal consultationFee) { this.consultationFee = consultationFee; }

    public Boolean getPharmacyReferral()                      { return pharmacyReferral; }
    public void setPharmacyReferral(Boolean pharmacyReferral) { this.pharmacyReferral = pharmacyReferral; }

    public LocalDate getFollowUpDate()                  { return followUpDate; }
    public void setFollowUpDate(LocalDate followUpDate) { this.followUpDate = followUpDate; }

    public Timestamp getCreatedAt()              { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
