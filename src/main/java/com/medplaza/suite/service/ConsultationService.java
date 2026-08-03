package com.medplaza.suite.service;

import com.medplaza.suite.model.Consultation;
import com.medplaza.suite.model.Invoice;
import com.medplaza.suite.model.Queue;
import com.medplaza.suite.repository.ConsultationRepository;
import com.medplaza.suite.service.InvoiceService;
import com.medplaza.suite.service.QueueManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service for doctor consultations.
 * On save: auto-creates an Invoice if consultationFee > 0,
 *          auto-adds to pharmacy Queue if pharmacyReferral == true.
 */
@Service
@Transactional
public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final InvoiceService          invoiceService;
    private final QueueManagementService  queueService;

    @Autowired
    public ConsultationService(ConsultationRepository consultationRepository,
                               InvoiceService invoiceService,
                               QueueManagementService queueService) {
        this.consultationRepository = consultationRepository;
        this.invoiceService         = invoiceService;
        this.queueService           = queueService;
    }

    // ── CREATE ────────────────────────────────────────────────────────────────

    /**
     * Saves a consultation record.
     * Side-effects:
     *   • If consultationFee > 0 → creates a PENDING Invoice for the patient.
     *   • If pharmacyReferral == true → adds patient to pharmacy Queue (doctorId = 0 = pharmacy).
     */
    public Consultation createConsultation(Consultation c) {
        Consultation saved = consultationRepository.save(c);

        // Auto-create Invoice
        BigDecimal fee = saved.getConsultationFee();
        if (fee != null && fee.compareTo(BigDecimal.ZERO) > 0) {
            invoiceService.createInvoice(
                    saved.getPatientId(),
                    saved.getConsultationId(),   // visitRecordId = consultationId
                    fee
            );
        }

        // Auto-add to pharmacy Queue
        if (Boolean.TRUE.equals(saved.getPharmacyReferral())) {
            Queue q = new Queue();
            q.setPatientId(saved.getPatientId());
            q.setDoctorId(saved.getDoctorId());   // prescribing doctor
            q.setReceptionistId(null);
            q.setStatus(Queue.QueueStatus.WAITING);
            queueService.addToQueueFromBody(q);
        }

        return saved;
    }

    // ── READ ──────────────────────────────────────────────────────────────────

    public List<Consultation> getByPatient(Long patientId) {
        return consultationRepository.findByPatientIdOrderByCreatedAtDesc(patientId);
    }

    public List<Consultation> getByDoctor(Long doctorId) {
        return consultationRepository.findByDoctorIdOrderByCreatedAtDesc(doctorId);
    }

    public Optional<Consultation> getByAppointment(Long appointmentId) {
        return consultationRepository.findByAppointmentId(appointmentId);
    }

    public Consultation getById(Long id) {
        return consultationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Consultation not found: " + id));
    }

    public List<Consultation> getAll() {
        return consultationRepository.findAll();
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    public Consultation updateConsultation(Long id, Consultation update) {
        Consultation existing = getById(id);
        if (update.getDiagnosis()       != null) existing.setDiagnosis(update.getDiagnosis());
        if (update.getPrescriptions()   != null) existing.setPrescriptions(update.getPrescriptions());
        if (update.getNotes()           != null) existing.setNotes(update.getNotes());
        if (update.getConsultationFee() != null) existing.setConsultationFee(update.getConsultationFee());
        if (update.getPharmacyReferral()!= null) existing.setPharmacyReferral(update.getPharmacyReferral());
        if (update.getFollowUpDate()    != null) existing.setFollowUpDate(update.getFollowUpDate());
        return consultationRepository.save(existing);
    }
}
