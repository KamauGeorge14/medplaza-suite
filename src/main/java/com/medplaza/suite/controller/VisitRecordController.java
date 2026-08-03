/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.medplaza.suite.controller;

import com.medplaza.suite.dto.ApiResponse;
import com.medplaza.suite.dto.VisitRecordDto;
import com.medplaza.suite.model.VisitRecord;
import com.medplaza.suite.service.VisitRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/visits")
public class VisitRecordController {
    
    @Autowired
    private VisitRecordService visitRecordService;
    
    @PostMapping
    public ResponseEntity<ApiResponse> createVisitRecord(@RequestBody VisitRecordDto visitRecordDto) {
        try {
            VisitRecord visitRecord = visitRecordService.createVisitRecord(visitRecordDto);
            return ResponseEntity.ok(new ApiResponse(true, "Visit record created successfully", visitRecord));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse> getPatientVisitHistory(@PathVariable Long patientId) {
        try {
            List<VisitRecord> visitRecords = visitRecordService.getPatientVisitHistory(patientId);
            return ResponseEntity.ok(new ApiResponse(true, "Patient visit history retrieved successfully", visitRecords));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<ApiResponse> getDoctorVisits(@PathVariable Long doctorId) {
        try {
            List<VisitRecord> visitRecords = visitRecordService.getDoctorVisits(doctorId);
            return ResponseEntity.ok(new ApiResponse(true, "Doctor visits retrieved successfully", visitRecords));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/{recordId}")
    public ResponseEntity<ApiResponse> getVisitRecordById(@PathVariable Long recordId) {
        try {
            VisitRecord visitRecord = visitRecordService.getVisitRecordById(recordId);
            return ResponseEntity.ok(new ApiResponse(true, "Visit record retrieved successfully", visitRecord));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PutMapping("/{recordId}")
    public ResponseEntity<ApiResponse> updateVisitRecord(@PathVariable Long recordId, 
                                                       @RequestBody VisitRecordDto updateDto) {
        try {
            VisitRecord visitRecord = visitRecordService.updateVisitRecord(recordId, updateDto);
            return ResponseEntity.ok(new ApiResponse(true, "Visit record updated successfully", visitRecord));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/range")
    public ResponseEntity<ApiResponse> getVisitsBetweenDates(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            List<VisitRecord> visitRecords = visitRecordService.getVisitsBetweenDates(startDate, endDate);
            return ResponseEntity.ok(new ApiResponse(true, "Visit records retrieved successfully", visitRecords));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/stats/daily")
    public ResponseEntity<ApiResponse> getDailyVisitCount(
            @RequestParam Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        try {
            Long count = visitRecordService.getDailyVisitCount(doctorId, date);
            return ResponseEntity.ok(new ApiResponse(true, "Daily visit count retrieved", count));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Failed to get daily count: " + e.getMessage()));
        }
    }
}
