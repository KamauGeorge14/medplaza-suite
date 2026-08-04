package com.medplaza.suite.service;

import com.medplaza.suite.model.Consultation;
import com.medplaza.suite.model.Queue;
import com.medplaza.suite.repository.ConsultationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ConsultationService.
 *
 * SOLID Demonstrated:
 *  - Single Responsibility: ConsultationService handles only consultation logic
 *  - Dependency Inversion: depends on repository/service interfaces (mocked here)
 *
 * Testing: Pure unit tests using Mockito.
 *  No database, no Spring context needed — fully isolated.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ConsultationService Unit Tests")
class ConsultationServiceTest {

    @Mock
    ConsultationRepository consultationRepository;

    @Mock
    InvoiceService invoiceService;

    @Mock
    QueueManagementService queueService;

    @InjectMocks
    ConsultationService consultationService;

    // ── Test 1: Fee > 0 → auto-creates invoice ────────────────────────────────
    @Test
    @DisplayName("✅ Should auto-create invoice when consultation fee is greater than zero")
    void createConsultation_WithFee_ShouldAutoCreateInvoice() {
        // ARRANGE
        Consultation c = new Consultation();
        c.setPatientId(1L);
        c.setDoctorId(2L);
        c.setDiagnosis("Malaria");
        c.setConsultationFee(new BigDecimal("1500.00"));
        c.setPharmacyReferral(false);

        when(consultationRepository.save(any(Consultation.class))).thenReturn(c);

        // ACT
        Consultation result = consultationService.createConsultation(c);

        // ASSERT
        assertNotNull(result);
        assertEquals("Malaria", result.getDiagnosis());

        // Invoice must be created with correct patientId and fee
        verify(invoiceService, times(1))
                .createInvoice(eq(1L), isNull(), eq(new BigDecimal("1500.00")));

        // No pharmacy queue — referral is false
        verify(queueService, never()).addToQueueFromBody(any(Queue.class));
    }

    // ── Test 2: pharmacyReferral=true → adds to queue ────────────────────────
    @Test
    @DisplayName("✅ Should add patient to pharmacy queue when referral is checked")
    void createConsultation_WithPharmacyReferral_ShouldAddToQueue() {
        // ARRANGE
        Consultation c = new Consultation();
        c.setPatientId(1L);
        c.setDoctorId(2L);
        c.setDiagnosis("Hypertension");
        c.setConsultationFee(BigDecimal.ZERO);   // no fee
        c.setPharmacyReferral(true);             // referred to pharmacy

        when(consultationRepository.save(any(Consultation.class))).thenReturn(c);

        // ACT
        consultationService.createConsultation(c);

        // ASSERT — queue entry created
        verify(queueService, times(1)).addToQueueFromBody(any(Queue.class));

        // No invoice — fee is zero
        verify(invoiceService, never())
                .createInvoice(anyLong(), any(), any(BigDecimal.class));
    }

    // ── Test 3: No fee, no referral → only saves ─────────────────────────────
    @Test
    @DisplayName("✅ Should only save when fee is zero and no pharmacy referral")
    void createConsultation_NoFeeNoReferral_ShouldOnlySave() {
        // ARRANGE
        Consultation c = new Consultation();
        c.setPatientId(3L);
        c.setDoctorId(1L);
        c.setDiagnosis("Common cold");
        c.setConsultationFee(BigDecimal.ZERO);
        c.setPharmacyReferral(false);

        when(consultationRepository.save(any())).thenReturn(c);

        // ACT
        Consultation result = consultationService.createConsultation(c);

        // ASSERT
        assertNotNull(result);
        assertEquals("Common cold", result.getDiagnosis());
        verify(consultationRepository, times(1)).save(c);
        verify(invoiceService, never()).createInvoice(any(), any(), any());
        verify(queueService,   never()).addToQueueFromBody(any());
    }

    // ── Test 4: Update only changes non-null fields ───────────────────────────
    @Test
    @DisplayName("✅ Update should only overwrite fields that are non-null in the update object")
    void updateConsultation_ShouldOnlyOverwriteNonNullFields() {
        // ARRANGE — existing record
        Consultation existing = new Consultation();
        existing.setConsultationId(10L);
        existing.setDiagnosis("Original Diagnosis");
        existing.setNotes("Original Notes");
        existing.setPrescriptions("Paracetamol 500mg");

        // Update — only changing diagnosis, leave notes and prescriptions intact
        Consultation update = new Consultation();
        update.setDiagnosis("Updated Diagnosis");
        // notes and prescriptions intentionally left null

        when(consultationRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(consultationRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // ACT
        Consultation result = consultationService.updateConsultation(10L, update);

        // ASSERT
        assertEquals("Updated Diagnosis",   result.getDiagnosis());
        assertEquals("Original Notes",      result.getNotes());        // unchanged
        assertEquals("Paracetamol 500mg",   result.getPrescriptions()); // unchanged
    }
}
