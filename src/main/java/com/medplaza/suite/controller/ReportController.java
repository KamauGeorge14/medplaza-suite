package com.medplaza.suite.controller;

import com.medplaza.suite.dto.ApiResponse;
import com.medplaza.suite.model.Appointment;
import com.medplaza.suite.model.Invoice;
import com.medplaza.suite.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    @Autowired private PatientRepository     patientRepository;
    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private InvoiceRepository     invoiceRepository;
    @Autowired private DoctorRepository      doctorRepository;
    @Autowired private ReceptionistRepository receptionistRepository;
    @Autowired private QueueRepository       queueRepository;

    /** GET /api/admin/reports/summary — high-level counts + revenue */
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse> getSummary() {
        try {
            Map<String, Object> data = new HashMap<>();

            // Counts
            data.put("totalPatients",      patientRepository.count());
            data.put("totalDoctors",       doctorRepository.count());
            data.put("activeDoctors",      doctorRepository.findAll().stream().filter(d -> Boolean.TRUE.equals(d.getIsActive())).count());
            data.put("totalReceptionists", receptionistRepository.count());
            data.put("totalAppointments",  appointmentRepository.count());
            data.put("totalInvoices",      invoiceRepository.count());

            // Revenue
            List<Invoice> allInvoices = invoiceRepository.findAll();
            BigDecimal totalRevenue = allInvoices.stream()
                    .filter(i -> Invoice.PaymentStatus.PAID.equals(i.getPaymentStatus()) && i.getAmount() != null)
                    .map(Invoice::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal pendingRevenue = allInvoices.stream()
                    .filter(i -> Invoice.PaymentStatus.PENDING.equals(i.getPaymentStatus()) && i.getAmount() != null)
                    .map(Invoice::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            data.put("totalRevenuePaid",    totalRevenue);
            data.put("totalRevenuePending", pendingRevenue);

            // Queue
            data.put("currentQueueSize", queueRepository.count());

            return ResponseEntity.ok(new ApiResponse(true, "Summary retrieved", data));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse(false, "Failed: " + e.getMessage()));
        }
    }

    /** GET /api/admin/reports/appointments — breakdown by status */
    @GetMapping("/appointments")
    public ResponseEntity<ApiResponse> getAppointmentBreakdown() {
        try {
            List<Appointment> all = appointmentRepository.findAll();
            Map<String, Long> byStatus = all.stream()
                    .filter(a -> a.getStatus() != null)
                    .collect(Collectors.groupingBy(a -> a.getStatus().name(), Collectors.counting()));

            // Ensure all statuses are present
            for (Appointment.Status s : Appointment.Status.values()) {
                byStatus.putIfAbsent(s.name(), 0L);
            }

            Map<String, Object> data = new HashMap<>();
            data.put("byStatus", byStatus);
            data.put("total",    (long) all.size());

            return ResponseEntity.ok(new ApiResponse(true, "Appointment breakdown retrieved", data));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse(false, "Failed: " + e.getMessage()));
        }
    }

    /** GET /api/admin/reports/revenue — invoice revenue breakdown */
    @GetMapping("/revenue")
    public ResponseEntity<ApiResponse> getRevenueBreakdown() {
        try {
            List<Invoice> all = invoiceRepository.findAll();
            Map<String, Object> data = new HashMap<>();

            data.put("totalInvoices", all.size());
            data.put("paid",    all.stream().filter(i -> Invoice.PaymentStatus.PAID.equals(i.getPaymentStatus())).count());
            data.put("pending", all.stream().filter(i -> Invoice.PaymentStatus.PENDING.equals(i.getPaymentStatus())).count());
            data.put("cancelled", all.stream().filter(i -> Invoice.PaymentStatus.CANCELLED.equals(i.getPaymentStatus())).count());

            BigDecimal paidAmt = all.stream()
                    .filter(i -> Invoice.PaymentStatus.PAID.equals(i.getPaymentStatus()) && i.getAmount() != null)
                    .map(Invoice::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal pendingAmt = all.stream()
                    .filter(i -> Invoice.PaymentStatus.PENDING.equals(i.getPaymentStatus()) && i.getAmount() != null)
                    .map(Invoice::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            data.put("paidAmount",    paidAmt);
            data.put("pendingAmount", pendingAmt);

            return ResponseEntity.ok(new ApiResponse(true, "Revenue breakdown retrieved", data));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse(false, "Failed: " + e.getMessage()));
        }
    }
}
