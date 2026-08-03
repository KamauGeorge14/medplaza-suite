package com.medplaza.suite.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/**
 * Client-side DTO for Consultation — mirrors the backend Consultation entity.
 * Used for JSON deserialization in the JavaFX client.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Consultation {

    private Long   consultationId;
    private Long   appointmentId;
    private Long   patientId;
    private Long   doctorId;
    private String diagnosis;
    private String prescriptions;   // JSON string
    private String notes;
    private BigDecimal consultationFee;
    private Boolean pharmacyReferral;
    private String  followUpDate;   // "yyyy-MM-dd" string
    private String  createdAt;

    // ── Getters & Setters ──────────────────────────────────────────────────────

    public Long getConsultationId()                    { return consultationId; }
    public void setConsultationId(Long v)              { this.consultationId = v; }

    public Long getAppointmentId()                     { return appointmentId; }
    public void setAppointmentId(Long v)               { this.appointmentId = v; }

    public Long getPatientId()                         { return patientId; }
    public void setPatientId(Long v)                   { this.patientId = v; }

    public Long getDoctorId()                          { return doctorId; }
    public void setDoctorId(Long v)                    { this.doctorId = v; }

    public String getDiagnosis()                       { return diagnosis; }
    public void setDiagnosis(String v)                 { this.diagnosis = v; }

    public String getPrescriptions()                   { return prescriptions; }
    public void setPrescriptions(String v)             { this.prescriptions = v; }

    public String getNotes()                           { return notes; }
    public void setNotes(String v)                     { this.notes = v; }

    public BigDecimal getConsultationFee()             { return consultationFee; }
    public void setConsultationFee(BigDecimal v)       { this.consultationFee = v; }

    public Boolean getPharmacyReferral()               { return pharmacyReferral; }
    public void setPharmacyReferral(Boolean v)         { this.pharmacyReferral = v; }

    public String getFollowUpDate()                    { return followUpDate; }
    public void setFollowUpDate(String v)              { this.followUpDate = v; }

    public String getCreatedAt()                       { return createdAt; }
    public void setCreatedAt(String v)                 { this.createdAt = v; }
}
