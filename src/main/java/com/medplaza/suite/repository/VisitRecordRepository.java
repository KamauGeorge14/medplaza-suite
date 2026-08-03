/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.medplaza.suite.repository;

import com.medplaza.suite.model.VisitRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface VisitRecordRepository extends JpaRepository<VisitRecord, Long> {
    List<VisitRecord> findByPatientId(Long patientId);
    List<VisitRecord> findByDoctorId(Long doctorId);
    List<VisitRecord> findByPatientIdOrderByVisitDateDesc(Long patientId);
    
    @Query("SELECT v FROM VisitRecord v WHERE v.visitDate BETWEEN :startDate AND :endDate")
    List<VisitRecord> findVisitRecordsBetweenDates(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT COUNT(v) FROM VisitRecord v WHERE v.doctorId = :doctorId AND v.visitDate = :date")
    Long countVisitsByDoctorAndDate(@Param("doctorId") Long doctorId, @Param("date") LocalDate date);
}
