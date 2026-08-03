/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.medplaza.suite.repository;

import com.medplaza.suite.model.Queue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface QueueRepository extends JpaRepository<Queue, Long> {
    List<Queue> findByDoctorIdAndStatus(Long doctorId, Queue.QueueStatus status);
    List<Queue> findByStatus(Queue.QueueStatus status);
    List<Queue> findByPatientId(Long patientId);
    boolean existsByPatientIdAndStatus(Long patientId, Queue.QueueStatus status);
}