package com.medplaza.suite.controller;

import com.medplaza.suite.dto.ApiResponse;
import com.medplaza.suite.model.Queue;
import com.medplaza.suite.service.QueueManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/queue")
public class QueueController {

    @Autowired
    private QueueManagementService queueService;

    // ─── CREATE ─────────────────────────────────────────────────────────────

    /** Standard REST POST — accepts a Queue JSON body. Used by FX client. */
    @PostMapping
    public ResponseEntity<ApiResponse> addToQueueFromBody(@RequestBody Queue queue) {
        try {
            Queue saved = queueService.addToQueueFromBody(queue);
            return ResponseEntity.ok(new ApiResponse(true, "Patient added to queue successfully", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to add to queue: " + e.getMessage()));
        }
    }

    /** Legacy query-param endpoint — kept for backwards compatibility. */
    @PostMapping("/add")
    public ResponseEntity<ApiResponse> addToQueue(
            @RequestParam Long patientId,
            @RequestParam Long doctorId,
            @RequestParam(required = false) Long receptionistId) {
        try {
            Queue queue = queueService.addToQueue(patientId, doctorId, receptionistId);
            return ResponseEntity.ok(new ApiResponse(true, "Patient added to queue successfully", queue));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to add to queue: " + e.getMessage()));
        }
    }

    // ─── READ ────────────────────────────────────────────────────────────────

    /** Returns ALL queue entries — used by FX queue table. */
    @GetMapping
    public ResponseEntity<ApiResponse> getAllQueue() {
        try {
            List<Queue> queue = queueService.getAllQueue();
            return ResponseEntity.ok(new ApiResponse(true, "Queue retrieved successfully", queue));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to retrieve queue: " + e.getMessage()));
        }
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse> getActiveQueue() {
        try {
            List<Queue> queue = queueService.getActiveQueue();
            return ResponseEntity.ok(new ApiResponse(true, "Active queue retrieved successfully", queue));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to retrieve active queue: " + e.getMessage()));
        }
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<ApiResponse> getDoctorQueue(@PathVariable Long doctorId) {
        try {
            List<Queue> queue = queueService.getQueueByDoctor(doctorId);
            return ResponseEntity.ok(new ApiResponse(true, "Queue retrieved successfully", queue));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to retrieve queue: " + e.getMessage()));
        }
    }

    // ─── UPDATE ──────────────────────────────────────────────────────────────

    @PutMapping("/{queueId}/status")
    public ResponseEntity<ApiResponse> updateQueueStatus(
            @PathVariable Long queueId,
            @RequestParam Queue.QueueStatus status) {
        try {
            Queue queue = queueService.updateQueueStatus(queueId, status);
            return ResponseEntity.ok(new ApiResponse(true, "Queue status updated successfully", queue));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to update queue status: " + e.getMessage()));
        }
    }

    // ─── DELETE ──────────────────────────────────────────────────────────────

    @DeleteMapping("/{queueId}")
    public ResponseEntity<ApiResponse> removeFromQueue(@PathVariable Long queueId) {
        try {
            queueService.removeFromQueue(queueId);
            return ResponseEntity.ok(new ApiResponse(true, "Removed from queue successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
}
