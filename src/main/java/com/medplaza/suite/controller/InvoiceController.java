package com.medplaza.suite.controller;

import com.medplaza.suite.dto.ApiResponse;
import com.medplaza.suite.model.Invoice;
import com.medplaza.suite.service.InvoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/invoices")   // Fixed: plural to match FX client
public class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    // ─── CREATE ─────────────────────────────────────────────────────────────

    /** Standard REST POST — accepts an Invoice JSON body. Used by FX client. */
    @PostMapping
    public ResponseEntity<ApiResponse> createInvoice(@RequestBody Invoice invoice) {
        try {
            Invoice saved = invoiceService.createInvoiceFromBody(invoice);
            return ResponseEntity.ok(new ApiResponse(true, "Invoice created successfully", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to create invoice: " + e.getMessage()));
        }
    }

    /** Legacy query-param endpoint — kept for backwards compatibility. */
    @PostMapping("/create")
    public ResponseEntity<ApiResponse> createInvoiceLegacy(
            @RequestParam Long patientId,
            @RequestParam Long visitRecordId,
            @RequestParam BigDecimal amount) {
        try {
            Invoice invoice = invoiceService.createInvoice(patientId, visitRecordId, amount);
            return ResponseEntity.ok(new ApiResponse(true, "Invoice created successfully", invoice));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to create invoice: " + e.getMessage()));
        }
    }

    // ─── READ ────────────────────────────────────────────────────────────────

    /** Returns ALL invoices — used by FX invoice table. */
    @GetMapping
    public ResponseEntity<ApiResponse> getAllInvoices() {
        try {
            List<Invoice> invoices = invoiceService.getAllInvoices();
            return ResponseEntity.ok(new ApiResponse(true, "Invoices retrieved successfully", invoices));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to retrieve invoices: " + e.getMessage()));
        }
    }

    @GetMapping("/{invoiceId}")
    public ResponseEntity<ApiResponse> getInvoiceById(@PathVariable Long invoiceId) {
        try {
            Invoice invoice = invoiceService.getInvoiceById(invoiceId);
            return ResponseEntity.ok(new ApiResponse(true, "Invoice retrieved successfully", invoice));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse> getPatientInvoices(@PathVariable Long patientId) {
        try {
            List<Invoice> invoices = invoiceService.getInvoicesByPatient(patientId);
            return ResponseEntity.ok(new ApiResponse(true, "Invoices retrieved successfully", invoices));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to retrieve invoices: " + e.getMessage()));
        }
    }

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse> getPendingInvoices() {
        try {
            List<Invoice> invoices = invoiceService.getPendingInvoices();
            return ResponseEntity.ok(new ApiResponse(true, "Pending invoices retrieved successfully", invoices));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to retrieve pending invoices: " + e.getMessage()));
        }
    }

    // ─── UPDATE ──────────────────────────────────────────────────────────────

    /** Full invoice update — used by FX edit dialog. */
    @PutMapping("/{invoiceId}")
    public ResponseEntity<ApiResponse> updateInvoice(@PathVariable Long invoiceId,
                                                     @RequestBody Invoice invoice) {
        try {
            Invoice updated = invoiceService.updateInvoice(invoiceId, invoice);
            return ResponseEntity.ok(new ApiResponse(true, "Invoice updated successfully", updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/{invoiceId}/payment")
    public ResponseEntity<ApiResponse> updatePaymentStatus(
            @PathVariable Long invoiceId,
            @RequestParam Invoice.PaymentStatus status) {
        try {
            Invoice invoice = invoiceService.updatePaymentStatus(invoiceId, status);
            return ResponseEntity.ok(new ApiResponse(true, "Payment status updated successfully", invoice));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to update payment status: " + e.getMessage()));
        }
    }

    // ─── DELETE ──────────────────────────────────────────────────────────────

    @DeleteMapping("/{invoiceId}")
    public ResponseEntity<ApiResponse> deleteInvoice(@PathVariable Long invoiceId) {
        try {
            invoiceService.deleteInvoice(invoiceId);
            return ResponseEntity.ok(new ApiResponse(true, "Invoice deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
}
