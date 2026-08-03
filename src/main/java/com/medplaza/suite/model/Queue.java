/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.medplaza.suite.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.sql.Timestamp;

@Entity
@Table(name = "queue")
public class Queue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long queueId;
    
    @Column(name = "patient_id", nullable = false)
    private Long patientId;
    
    @Column(name = "receptionist_id")
    private Long receptionistId;
    
    @Column(name = "doctor_id", nullable = false)
    private Long doctorId;
    
    @CreationTimestamp
    @Column(name = "queued_at", updatable = false)
    private Timestamp queuedAt;
    
    @Enumerated(EnumType.STRING)
    private QueueStatus status = QueueStatus.WAITING;
    
    public enum QueueStatus {
        WAITING, IN_PROGRESS, COMPLETED, CANCELLED
    }
    
    // Getters and Setters
    public Long getQueueId() { return queueId; }
    public void setQueueId(Long queueId) { this.queueId = queueId; }
    
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    
    public Long getReceptionistId() { return receptionistId; }
    public void setReceptionistId(Long receptionistId) { this.receptionistId = receptionistId; }
    
    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
    
    public Timestamp getQueuedAt() { return queuedAt; }
    public void setQueuedAt(Timestamp queuedAt) { this.queuedAt = queuedAt; }
    
    public QueueStatus getStatus() { return status; }
    public void setStatus(QueueStatus status) { this.status = status; }
}