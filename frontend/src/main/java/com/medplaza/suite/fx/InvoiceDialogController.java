package com.medplaza.suite.fx;

import com.medplaza.suite.model.Invoice;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;

public class InvoiceDialogController {

    public enum Mode { ADD, EDIT }

    @FXML private Label    dialogTitle;
    @FXML private TextField patientIdField;
    @FXML private TextField visitRecordIdField;
    @FXML private TextField amountField;
    @FXML private ComboBox<Invoice.PaymentStatus> statusCombo;
    @FXML private DatePicker paymentDatePicker;
    @FXML private Label      errorLabel;

    private Mode    mode    = Mode.ADD;
    private Invoice invoice = null;
    private Runnable onSaved;

    public void setInvoice(Invoice i) { setMode(i == null ? Mode.ADD : Mode.EDIT, i); }
    public void setOnSaved(Runnable r) { this.onSaved = r; }

    @FXML
    public void initialize() {
        statusCombo.getItems().addAll(Invoice.PaymentStatus.values());
        statusCombo.setValue(Invoice.PaymentStatus.PENDING);
    }

    public void setMode(Mode mode, Invoice invoice) {
        this.mode    = mode;
        this.invoice = invoice;

        if (mode == Mode.EDIT && invoice != null) {
            dialogTitle.setText("Edit Invoice");
            patientIdField.setText(invoice.getPatientId() != null ? String.valueOf(invoice.getPatientId()) : "");
            visitRecordIdField.setText(invoice.getVisitRecordId() != null ? String.valueOf(invoice.getVisitRecordId()) : "");
            amountField.setText(invoice.getAmount() != null ? invoice.getAmount().toPlainString() : "");
            statusCombo.setValue(invoice.getPaymentStatus());
            paymentDatePicker.setValue(invoice.getPaymentDate());
        } else {
            dialogTitle.setText("Create Invoice");
        }
    }

    @FXML
    private void handleSave() {
        String pidTxt = patientIdField.getText().trim();
        String vidTxt = visitRecordIdField.getText().trim();
        String amtTxt = amountField.getText().trim();

        if (pidTxt.isEmpty() || amtTxt.isEmpty()) {
            showError("Patient ID and Amount are required.");
            return;
        }

        Long patientId, visitId;
        BigDecimal amount;
        try { patientId = Long.parseLong(pidTxt); }
        catch (NumberFormatException e) { showError("Patient ID must be a number."); return; }
        try { visitId = Long.parseLong(vidTxt); }
        catch (NumberFormatException e) { showError("Visit Record ID must be a number."); return; }
        try { amount = new BigDecimal(amtTxt); }
        catch (NumberFormatException e) { showError("Amount must be a valid decimal number."); return; }

        Invoice inv = (mode == Mode.EDIT && invoice != null) ? invoice : new Invoice();
        inv.setPatientId(patientId);
        inv.setVisitRecordId(visitId);
        inv.setAmount(amount);
        inv.setPaymentStatus(statusCombo.getValue() != null
                ? statusCombo.getValue() : Invoice.PaymentStatus.PENDING);
        inv.setPaymentDate(paymentDatePicker.getValue());

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                if (mode == Mode.ADD) {
                    ApiService.createInvoice(inv);
                } else {
                    ApiService.updateInvoice(invoice.getInvoiceId(), inv);
                }
                return null;
            }
        };
        task.setOnSucceeded(e -> { if (onSaved != null) onSaved.run(); closeDialog(); });
        task.setOnFailed(e -> showError("Save failed: " + task.getException().getMessage()));
        new Thread(task, "save-invoice").start();
    }

    @FXML private void handleCancel() { closeDialog(); }

    private void closeDialog() {
        ((Stage) patientIdField.getScene().getWindow()).close();
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
