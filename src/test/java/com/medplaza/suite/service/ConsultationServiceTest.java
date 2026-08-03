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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ConsultationService.
 *
 * SOLID Demonstrated:
 *  - Single Responsibility: ConsultationService only handles consultation logic
 *  - Dependency Inversion: we mock interfaces, not concrete classes
 *
 * Testing: Pure unit tests using Mockito — no database required.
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

    // ── Test 1: Fee > 0 creates an invoice ─────────────────────────────────

    @Test
    @DisplayName("✅ Should auto-create invoice when consultation fee is provided")
    void createConsultation_WithFee_ShouldCreateInvoice() {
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
        assertNotNull(result, "Result should not be null");
        assertEquals("Malaria", result.getDiagnosis());
        assertEquals(new BigDecimal("1500.00"), result.getConsultationFee());

        // Invoice must be created
        verify(invoiceService, times(1))
                .createInvoice(eq(1L), any(), eq(new BigDecimal("1500.00")));

        // No pharmacy queue (referral = false)
        verify(queueService, never()).addToQueueFromBody(any(Queue.class));
    }

    // ── Test 2: Pharmacy referral adds to queue ─────────────────────────────

    @Test
    @DisplayName("✅ Should add patient to pharmacy queue when referral is checked")
    void createConsultation_WithPharmacyReferral_ShouldAddToQueue() {
        // ARRANGE
        Consultation c = new Consultation();
        c.setPatientId(1L);
        c.setDoctorId(2L);
        c.setDiagnosis("Hypertension");
        c.setConsultationFee(BigDecimal.ZERO);  // no fee
        c.setPharmacyReferral(true);            // send to pharmacy

        when(consultationRepository.save(any(Consultation.class))).thenReturn(c);

        // ACT
        consultationService.createConsultation(c);

        // ASSERT
        verify(queueService, times(1)).addToQueueFromBody(any(Queue.class));
        // No invoice — fee is zero
        verify(invoiceService, never()).createInvoice(any(), any(), any());
    }

    // ── Test 3: No fee, no referral = only save ─────────────────────────────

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
        verify(consultationRepository, times(1)).save(c);
        verify(invoiceService, never()).createInvoice(any(), any(), any());
        verify(queueService,   never()).addToQueueFromBody(any());
    }

    // ── Test 4: Update only changes provided fields ─────────────────────────

    @Test
    @DisplayName("✅ Update should only change fields that are provided")
    void updateConsultation_ShouldOnlyUpdateProvidedFields() {
        // ARRANGE — existing record in DB
        Consultation existing = new Consultation();
        existing.setConsultationId(10L);
        existing.setPatientId(1L);
        existing.setDiagnosis("Original Diagnosis");
        existing.setNotes("Original notes");

        // Partial update — only changing diagnosis
        Consultation update = new Consultation();
        update.setDiagnosis("Updated Diagnosis");

        when(consultationRepository.findById(10L))
                .thenReturn(java.util.Optional.of(existing));
        when(consultationRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // ACT
        Consultation result = consultationService.updateConsultation(10L, update);

        // ASSERT
        assertEquals("Updated Diagnosis", result.getDiagnosis());
        assertEquals("Original notes", result.getNotes()); // unchanged
    }
}
