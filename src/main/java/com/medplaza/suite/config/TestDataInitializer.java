package com.medplaza.suite.config;

import com.medplaza.suite.model.*;
import com.medplaza.suite.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Runs on every startup to ensure test credentials are always valid.
 *
 * Credentials:
 *   Admin        admin@medplaza.com           / Admin@123
 *   Doctor       doctor@medplaza.com          / Doctor@123
 *   Doctor       dr.smith@medplaza.com        / Doctor@123
 *   Doctor       dr.roberto@medplaza.com      / Doctor@123
 *   Doctor       dr.tesla@medplaza.com        / Doctor@123
 *   Receptionist receptionist@medplaza.com    / Recept@123
 */
@Component
public class TestDataInitializer implements CommandLineRunner {

    @Autowired private AdminRepository adminRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private ReceptionistRepository receptionistRepository;
    @Autowired private PatientRepository patientRepository;
    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private MedicalHistoryRepository medicalHistoryRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        resetOrCreateUsers();
        seedPatientsIfMissing();
        seedAppointmentsIfMissing();
        printSummary();
    }

    // ─── Step 1: Reset / create all staff accounts ─────────────────────────────

    private void resetOrCreateUsers() {

        // ── Admin ──
        Admin admin = adminRepository.findByEmail("admin@medplaza.com")
                .orElseGet(() -> {
                    Admin a = new Admin();
                    a.setFirstName("System");
                    a.setLastName("Administrator");
                    a.setEmail("admin@medplaza.com");
                    return a;
                });
        admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
        adminRepository.save(admin);
        System.out.println("✅ Admin reset           → admin@medplaza.com / Admin@123");

        // ── Doctors ──
        String[][] doctors = {
            // firstName, lastName, email, phone, specialization, floor, room
            {"John",    "Smith",   "doctor@medplaza.com",      "+1234567890",   "General Practice", "1", "101"},
            {"John",    "Smith",   "dr.smith@medplaza.com",    "+1234567890",   "Cardiology",       "2", "201"},
            {"Roberto", "Carlos",  "dr.roberto@medplaza.com",  "+254716134287", "Radiology",        "2", "202"},
            {"Nikola",  "Tesla",   "dr.tesla@medplaza.com",    "+254798980099", "Optician",         "3", "301"},
        };
        for (String[] d : doctors) {
            Doctor doc = doctorRepository.findByEmail(d[2]).orElseGet(() -> {
                Doctor nd = new Doctor();
                nd.setEmail(d[2]);
                return nd;
            });
            doc.setFirstName(d[0]);
            doc.setLastName(d[1]);
            doc.setPhoneNumber(d[3]);
            doc.setSpecialization(d[4]);
            doc.setOfficeFloor(d[5]);
            doc.setOfficeRoom(d[6]);
            doc.setIsActive(true);
            doc.setPasswordHash(passwordEncoder.encode("Doctor@123"));
            doctorRepository.save(doc);
            System.out.println("✅ Doctor reset          → " + d[2] + " / Doctor@123");
        }

        // ── Receptionist ──
        Receptionist rec = receptionistRepository.findByEmail("receptionist@medplaza.com")
                .orElseGet(() -> {
                    Receptionist r = new Receptionist();
                    r.setEmail("receptionist@medplaza.com");
                    return r;
                });
        rec.setFirstName("Rapunzel");
        rec.setLastName("White");
        rec.setPhoneNumber("+25675600004");
        rec.setIsActive(true);
        rec.setPasswordHash(passwordEncoder.encode("Recept@123"));
        receptionistRepository.save(rec);
        System.out.println("✅ Receptionist reset     → receptionist@medplaza.com / Recept@123");
    }

    // ─── Step 2: Seed patients if none exist ───────────────────────────────────

    private void seedPatientsIfMissing() {
        if (patientRepository.count() > 0) return;

        Object[][] patients = {
            {"Alice",  "Johnson",  "alice.j@email.com",  "+1234567891",  "USIU RD",    Patient.Gender.FEMALE, "A111222333", LocalDate.of(1985,5,15),  "Ted Johnson",  "+2547900000", "INS001", "Jubilee"},
            {"Sean",   "Michaels", "sean.m@email.com",   "+024687891",   "Mirema Rd",  Patient.Gender.MALE,   "B987654321", LocalDate.of(1995,6,16),  "Dan Jeffers",  "+2557800000", "INS002", "First Assurance"},
            {"Grace",  "Otieno",   "grace.o@email.com",  "+25412345678", "Westlands",  Patient.Gender.FEMALE, "C112233445", LocalDate.of(1990,3,22),  "Mary Otieno",  "+254700111",  "INS003", "AAR"},
            {"David",  "Kimani",   "david.k@email.com",  "+25498765432", "Kileleshwa", Patient.Gender.MALE,   "D556677889", LocalDate.of(1978,11,8),  "Jane Kimani",  "+254700333",  "INS004", "CIC"},
        };

        for (Object[] p : patients) {
            Patient patient = new Patient();
            patient.setFirstName((String) p[0]);
            patient.setLastName((String) p[1]);
            patient.setEmail((String) p[2]);
            patient.setPhoneNumber((String) p[3]);
            patient.setAddress((String) p[4]);
            patient.setGender((Patient.Gender) p[5]);
            patient.setIdNumber((String) p[6]);
            patient.setDateOfBirth((LocalDate) p[7]);
            patient.setEmergencyContactName((String) p[8]);
            patient.setEmergencyContactPhone((String) p[9]);
            patient.setInsuranceNumber((String) p[10]);
            patient.setInsuranceProvider((String) p[11]);
            patient.setIsActive(true);
            Patient saved = patientRepository.save(patient);

            MedicalHistory mh = new MedicalHistory();
            mh.setPatientId(saved.getPatientId());
            medicalHistoryRepository.save(mh);
        }
        System.out.println("✅ Sample patients seeded (4 patients)");
    }

    // ─── Step 3: Seed appointments if none exist ───────────────────────────────

    private void seedAppointmentsIfMissing() {
        if (appointmentRepository.count() > 0) return;

        List<Doctor>  docs     = doctorRepository.findAll();
        List<Patient> patients = patientRepository.findAll();
        if (docs.isEmpty() || patients.isEmpty()) return;

        long[][] pairs = {
            {patients.get(0).getPatientId(), docs.get(0).getDoctorId()},
            {patients.get(1 % patients.size()).getPatientId(), docs.get(1 % docs.size()).getDoctorId()},
        };
        LocalTime[] times = {LocalTime.of(9,0), LocalTime.of(10,30)};

        for (int i = 0; i < pairs.length; i++) {
            Appointment appt = new Appointment();
            appt.setPatientId(pairs[i][0]);
            appt.setDoctorId(pairs[i][1]);
            appt.setAppointmentDate(LocalDate.now());
            appt.setAppointmentTime(times[i]);
            appt.setStatus(Appointment.Status.SCHEDULED);
            appt.setNotes("Auto-seeded appointment");
            appointmentRepository.save(appt);
        }
        System.out.println("✅ Sample appointments seeded (today)");
    }

    // ─── Summary ────────────────────────────────────────────────────────────────

    private void printSummary() {
        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.println("║         MedPlaza Suite — Ready to Use               ║");
        System.out.println("╠══════════════════════════════════════════════════════╣");
        System.out.println("║  ADMIN:        admin@medplaza.com  / Admin@123       ║");
        System.out.println("║  DOCTOR:       doctor@medplaza.com / Doctor@123      ║");
        System.out.println("║  RECEPTIONIST: receptionist@medplaza.com             ║");
        System.out.println("║                              password: Recept@123    ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");
    }
}