/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.medplaza.suite.service;

import com.medplaza.suite.model.Invoice;
import com.medplaza.suite.repository.InvoiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class InvoiceService {
    
    private final InvoiceRepository invoiceRepository;
    
    @Autowired
    public InvoiceService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }
    
    // ... rest of the methods remain the same
    public Invoice createInvoice(Long patientId, Long visitRecordId, BigDecimal amount) {
        Invoice invoice = new Invoice();
        invoice.setPatientId(patientId);
        invoice.setVisitRecordId(visitRecordId);
        invoice.setAmount(amount);
        invoice.setPaymentStatus(Invoice.PaymentStatus.PENDING);
        
        return invoiceRepository.save(invoice);
    }
    
    public Invoice updatePaymentStatus(Long invoiceId, Invoice.PaymentStatus status) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found with id: " + invoiceId));
        invoice.setPaymentStatus(status);
        
        if (status == Invoice.PaymentStatus.PAID) {
            invoice.setPaymentDate(LocalDate.now());
        }
        
        return invoiceRepository.save(invoice);
    }
    
    public List<Invoice> getInvoicesByPatient(Long patientId) {
        return invoiceRepository.findByPatientId(patientId);
    }
    
    public List<Invoice> getPendingInvoices() {
        return invoiceRepository.findByPaymentStatus(Invoice.PaymentStatus.PENDING);
    }
    
    public Invoice getInvoiceById(Long invoiceId) {
        return invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found with id: " + invoiceId));
    }

    // ── NEW: methods required by InvoiceController REST endpoints ─────────────

    /** Returns all invoices regardless of status — used by the FX table. */
    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    /**
     * Creates an invoice directly from an Invoice entity (no separate params).
     */
    public Invoice createInvoiceFromBody(Invoice invoice) {
        if (invoice.getPaymentStatus() == null) {
            invoice.setPaymentStatus(Invoice.PaymentStatus.PENDING);
        }
        return invoiceRepository.save(invoice);
    }

    /**
     * Full invoice update — used by the FX edit dialog.
     */
    public Invoice updateInvoice(Long invoiceId, Invoice update) {
        Invoice existing = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found with id: " + invoiceId));
        if (update.getPatientId() != null)       existing.setPatientId(update.getPatientId());
        if (update.getVisitRecordId() != null)   existing.setVisitRecordId(update.getVisitRecordId());
        if (update.getAmount() != null)          existing.setAmount(update.getAmount());
        if (update.getPaymentStatus() != null) {
            existing.setPaymentStatus(update.getPaymentStatus());
            if (update.getPaymentStatus() == Invoice.PaymentStatus.PAID
                    && existing.getPaymentDate() == null) {
                existing.setPaymentDate(LocalDate.now());
            }
        }
        if (update.getPaymentDate() != null)     existing.setPaymentDate(update.getPaymentDate());
        return invoiceRepository.save(existing);
    }

    /**
     * Hard-deletes an invoice record.
     */
    public void deleteInvoice(Long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found with id: " + invoiceId));
        invoiceRepository.delete(invoice);
    }
}