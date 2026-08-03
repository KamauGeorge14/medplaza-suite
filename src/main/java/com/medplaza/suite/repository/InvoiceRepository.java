/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.medplaza.suite.repository;

import com.medplaza.suite.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByPatientId(Long patientId);
    List<Invoice> findByPaymentStatus(Invoice.PaymentStatus paymentStatus);
    List<Invoice> findByVisitRecordId(Long visitRecordId);
    boolean existsByVisitRecordId(Long visitRecordId);
}