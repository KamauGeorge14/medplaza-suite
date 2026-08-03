/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.medplaza.suite.service;

import com.medplaza.suite.model.Queue;
import com.medplaza.suite.repository.QueueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class QueueManagementService {
    
    private final QueueRepository queueRepository;
    
    @Autowired
    public QueueManagementService(QueueRepository queueRepository) {
        this.queueRepository = queueRepository;
    }
    
    // ... rest of the methods remain the same
    public Queue addToQueue(Long patientId, Long doctorId, Long receptionistId) {
        Queue queue = new Queue();
        queue.setPatientId(patientId);
        queue.setDoctorId(doctorId);
        queue.setReceptionistId(receptionistId);
        queue.setStatus(Queue.QueueStatus.WAITING);
        
        return queueRepository.save(queue);
    }
    
    public List<Queue> getQueueByDoctor(Long doctorId) {
        return queueRepository.findByDoctorIdAndStatus(doctorId, Queue.QueueStatus.WAITING);
    }
    
    public Queue updateQueueStatus(Long queueId, Queue.QueueStatus status) {
        Queue queue = queueRepository.findById(queueId)
                .orElseThrow(() -> new RuntimeException("Queue entry not found with id: " + queueId));
        queue.setStatus(status);
        return queueRepository.save(queue);
    }
    
    public List<Queue> getActiveQueue() {
        return queueRepository.findByStatus(Queue.QueueStatus.WAITING);
    }
    
    public void removeFromQueue(Long queueId) {
        Queue queue = queueRepository.findById(queueId)
                .orElseThrow(() -> new RuntimeException("Queue entry not found with id: " + queueId));
        queue.setStatus(Queue.QueueStatus.COMPLETED);
        queueRepository.save(queue);
    }

    // ── NEW: methods required by QueueController REST endpoints ──────────────

    /** Returns ALL queue entries — used by the FX queue table. */
    public List<Queue> getAllQueue() {
        return queueRepository.findAll();
    }

    /**
     * Adds to queue from a Queue entity body (FX client sends JSON).
     */
    public Queue addToQueueFromBody(Queue queue) {
        if (queue.getStatus() == null) {
            queue.setStatus(Queue.QueueStatus.WAITING);
        }
        return queueRepository.save(queue);
    }
}