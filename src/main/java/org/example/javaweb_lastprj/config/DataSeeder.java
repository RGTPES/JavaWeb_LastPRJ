package org.example.javaweb_lastprj.config;

import lombok.RequiredArgsConstructor;
import org.example.javaweb_lastprj.enums.AppointmentStatus;
import org.example.javaweb_lastprj.enums.PaymentMethod;
import org.example.javaweb_lastprj.enums.PaymentStatus;
import org.example.javaweb_lastprj.enums.PrescriptionStatus;
import org.example.javaweb_lastprj.enums.Role;
import org.example.javaweb_lastprj.enums.UserStatus;
import org.example.javaweb_lastprj.model.Appointment;
import org.example.javaweb_lastprj.model.Doctor;
import org.example.javaweb_lastprj.model.MedicalRecord;
import org.example.javaweb_lastprj.model.Medicine;
import org.example.javaweb_lastprj.model.Payment;
import org.example.javaweb_lastprj.model.Prescription;
import org.example.javaweb_lastprj.model.PrescriptionDetail;
import org.example.javaweb_lastprj.model.Specialty;
import org.example.javaweb_lastprj.model.TestType;
import org.example.javaweb_lastprj.model.User;
import org.example.javaweb_lastprj.model.UserProfile;
import org.example.javaweb_lastprj.repository.AppointmentRepository;
import org.example.javaweb_lastprj.repository.MedicalRecordRepository;
import org.example.javaweb_lastprj.repository.MedicineRepository;
import org.example.javaweb_lastprj.repository.PaymentRepository;
import org.example.javaweb_lastprj.repository.SpecialtyRepository;
import org.example.javaweb_lastprj.repository.TestTypeRepository;
import org.example.javaweb_lastprj.repository.UserRepository;
import org.example.javaweb_lastprj.utils.PasswordUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final String DEFAULT_PASSWORD = "123456";

    private final UserRepository userRepository;
    private final SpecialtyRepository specialtyRepository;
    private final TestTypeRepository testTypeRepository;
    private final MedicineRepository medicineRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final PaymentRepository paymentRepository;
    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional
    public void run(String... args) {
        dropOldAppointmentUniqueIndexIfExists();

        List<Specialty> specialties = seedSpecialties();
        seedTestTypes();
        List<Medicine> medicines = seedMedicines();

        seedUser(
                "admin@gmail.com",
                Role.ADMIN,
                "Admin Hospital",
                "0900000001",
                "Nam",
                LocalDate.of(1990, 1, 10),
                "Quan 1, TP Ho Chi Minh"
        );

        List<User> doctors = seedDoctors(specialties);
        List<User> patients = seedPatients();

        seedAppointments(patients, doctors, medicines);
    }

    private void dropOldAppointmentUniqueIndexIfExists() {
        ensureIndexExists("idx_appointments_doctor_id", "doctor_id");

        Long indexCount = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.statistics
                WHERE table_schema = DATABASE()
                  AND table_name = 'appointments'
                  AND index_name = 'uk_doctor_appointment_time'
                """, Long.class);

        if (indexCount != null && indexCount > 0) {
            jdbcTemplate.execute("ALTER TABLE appointments DROP INDEX uk_doctor_appointment_time");
        }
    }

    private void ensureIndexExists(String indexName, String columnName) {
        Long indexCount = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.statistics
                WHERE table_schema = DATABASE()
                  AND table_name = 'appointments'
                  AND index_name = ?
                """, Long.class, indexName);

        if (indexCount == null || indexCount == 0) {
            jdbcTemplate.execute("CREATE INDEX " + indexName + " ON appointments(" + columnName + ")");
        }
    }

    private List<Specialty> seedSpecialties() {
        return List.of(
                upsertSpecialty("Noi tong quat", "Kham va dieu tri cac benh ly noi khoa"),
                upsertSpecialty("Nhi khoa", "Kham va cham soc suc khoe tre em"),
                upsertSpecialty("Tim mach", "Kham va theo doi benh ly tim mach"),
                upsertSpecialty("Da lieu", "Kham va dieu tri benh ve da")
        );
    }

    private Specialty upsertSpecialty(String name, String description) {
        Specialty specialty = specialtyRepository.findAll()
                .stream()
                .filter(item -> item.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> Specialty.builder()
                        .name(name)
                        .doctors(new ArrayList<>())
                        .build());

        specialty.setName(name);
        specialty.setDescription(description);
        return specialtyRepository.save(specialty);
    }

    private void seedTestTypes() {
        upsertTestType("Xet nghiem mau", "Kiem tra cac chi so mau co ban");
        upsertTestType("X-quang", "Chan doan hinh anh bang tia X");
        upsertTestType("Sieu am", "Chan doan hinh anh bang song sieu am");
        upsertTestType("Dien tim", "Theo doi hoat dong dien cua tim");
        upsertTestType("Noi soi", "Ho tro chan doan cac benh ly tieu hoa");
    }

    private void upsertTestType(String name, String description) {
        TestType testType = testTypeRepository.findAll()
                .stream()
                .filter(item -> item.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> TestType.builder()
                        .name(name)
                        .medicalTests(new ArrayList<>())
                        .build());

        testType.setName(name);
        testType.setDescription(description);
        testType.setActive(true);
        testTypeRepository.save(testType);
    }

    private List<Medicine> seedMedicines() {
        return List.of(
                upsertMedicine("Paracetamol 500mg", "Vien", 1500.0, 200, "Giam dau, ha sot"),
                upsertMedicine("Amoxicillin 500mg", "Vien", 3500.0, 120, "Khang sinh pho rong"),
                upsertMedicine("Vitamin C 500mg", "Vien", 1000.0, 300, "Bo sung vitamin C"),
                upsertMedicine("Oresol", "Goi", 2500.0, 80, "Bu nuoc va dien giai"),
                upsertMedicine("Cetirizine 10mg", "Vien", 2000.0, 8, "Giam di ung"),
                upsertMedicine("Ibuprofen 400mg", "Vien", 2200.0, 95, "Giam dau, khang viem"),
                upsertMedicine("Omeprazole 20mg", "Vien", 2800.0, 60, "Giam tiet acid da day"),
                upsertMedicine("Loratadine 10mg", "Vien", 2100.0, 6, "Dieu tri viem mui di ung"),
                upsertMedicine("Amlodipine 5mg", "Vien", 3200.0, 45, "Ho tro dieu tri tang huyet ap"),
                upsertMedicine("Salbutamol Inhaler", "Chai", 85000.0, 5, "Ho tro cat con kho tho")
        );
    }

    private Medicine upsertMedicine(
            String name,
            String unit,
            Double price,
            Integer stockQuantity,
            String description
    ) {
        Medicine medicine = medicineRepository.findAll()
                .stream()
                .filter(item -> item.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> Medicine.builder()
                        .name(name)
                        .prescriptionDetails(new ArrayList<>())
                        .build());

        medicine.setName(name);
        medicine.setUnit(unit);
        medicine.setPrice(price);
        medicine.setStockQuantity(stockQuantity);
        medicine.setDescription(description);
        medicine.setActive(true);
        return medicineRepository.save(medicine);
    }

    private List<User> seedDoctors(List<Specialty> specialties) {
        return List.of(
                seedDoctor(
                        "leminh@gmail.com",
                        List.of("doctor1@gmail.com", "doctor@gmail.com"),
                        "Dr. Le Minh",
                        "0900000002",
                        "Nam",
                        LocalDate.of(1984, 3, 15),
                        "Quan 3, TP Ho Chi Minh",
                        specialties.get(0),
                        "Bac si chuyen khoa noi tong quat",
                        "Thac si Y khoa",
                        10
                ),
                seedDoctor(
                        "phaman@gmail.com",
                        List.of("doctor2@gmail.com"),
                        "Dr. Pham An",
                        "0900000003",
                        "Nam",
                        LocalDate.of(1988, 7, 22),
                        "Quan Binh Thanh, TP Ho Chi Minh",
                        specialties.get(1),
                        "Bac si chuyen khoa nhi",
                        "Bac si Chuyen khoa I",
                        8
                ),
                seedDoctor(
                        "nguyenthanh@gmail.com",
                        List.of("doctor3@gmail.com"),
                        "Dr. Nguyen Thanh",
                        "0900000004",
                        "Nam",
                        LocalDate.of(1981, 11, 5),
                        "TP Thu Duc, TP Ho Chi Minh",
                        specialties.get(2),
                        "Bac si theo doi tang huyet ap va benh ly tim mach",
                        "Bac si Chuyen khoa II",
                        14
                ),
                seedDoctor(
                        "tranmai@gmail.com",
                        List.of("doctor4@gmail.com"),
                        "Dr. Tran Mai",
                        "0900000005",
                        "Nu",
                        LocalDate.of(1990, 5, 18),
                        "Quan 7, TP Ho Chi Minh",
                        specialties.get(3),
                        "Bac si dieu tri benh ly da va di ung",
                        "Thac si Da lieu",
                        7
                )
        );
    }

    private List<User> seedPatients() {
        return List.of(
                seedUser(
                        "nguyenvannam@gmail.com",
                        List.of("patient1@gmail.com", "patient@gmail.com"),
                        Role.PATIENT,
                        "Nguyen Van Nam",
                        "0910000001",
                        "Nam",
                        LocalDate.of(1996, 2, 12),
                        "Quan 10, TP Ho Chi Minh"
                ),
                seedUser(
                        "tranthilan@gmail.com",
                        List.of("patient2@gmail.com"),
                        Role.PATIENT,
                        "Tran Thi Lan",
                        "0910000002",
                        "Nu",
                        LocalDate.of(1998, 9, 20),
                        "Quan Go Vap, TP Ho Chi Minh"
                ),
                seedUser(
                        "phamquochuy@gmail.com",
                        List.of("patient3@gmail.com"),
                        Role.PATIENT,
                        "Pham Quoc Huy",
                        "0910000003",
                        "Nam",
                        LocalDate.of(1989, 6, 8),
                        "Quan Tan Binh, TP Ho Chi Minh"
                ),
                seedUser(
                        "lethuha@gmail.com",
                        List.of("patient4@gmail.com"),
                        Role.PATIENT,
                        "Le Thu Ha",
                        "0910000004",
                        "Nu",
                        LocalDate.of(2001, 12, 25),
                        "Quan Phu Nhuan, TP Ho Chi Minh"
                ),
                seedUser(
                        "vominhkhang@gmail.com",
                        List.of("patient5@gmail.com"),
                        Role.PATIENT,
                        "Vo Minh Khang",
                        "0910000005",
                        "Nam",
                        LocalDate.of(1993, 4, 30),
                        "Quan 5, TP Ho Chi Minh"
                )
        );
    }

    private User seedUser(
            String email,
            Role role,
            String fullName,
            String phone,
            String gender,
            LocalDate dateOfBirth,
            String address
    ) {
        return seedUser(email, List.of(), role, fullName, phone, gender, dateOfBirth, address);
    }

    private User seedUser(
            String email,
            List<String> legacyEmails,
            Role role,
            String fullName,
            String phone,
            String gender,
            LocalDate dateOfBirth,
            String address
    ) {
        String normalizedEmail = email.toLowerCase(Locale.ROOT);
        User user = findSeedUser(normalizedEmail, legacyEmails)
                .orElseGet(() -> User.builder()
                        .email(normalizedEmail)
                        .build());

        user.setEmail(normalizedEmail);
        user.setPasswordHash(PasswordUtil.hashPassword(DEFAULT_PASSWORD));
        user.setRole(role);
        user.setStatus(UserStatus.ACTIVE);

        UserProfile profile = user.getProfile();
        if (profile == null) {
            profile = UserProfile.builder()
                    .user(user)
                    .build();
            user.setProfile(profile);
        }

        profile.setFullName(fullName);
        profile.setPhone(phone);
        profile.setGender(gender);
        profile.setDateOfBirth(dateOfBirth);
        profile.setAddress(address);

        return userRepository.save(user);
    }

    private Optional<User> findSeedUser(String normalizedEmail, List<String> legacyEmails) {
        Optional<User> user = userRepository.findByEmail(normalizedEmail);
        if (user.isPresent()) {
            return user;
        }

        for (String legacyEmail : legacyEmails) {
            Optional<User> legacyUser = userRepository.findByEmail(
                    legacyEmail.toLowerCase(Locale.ROOT)
            );
            if (legacyUser.isPresent()) {
                return legacyUser;
            }
        }

        return Optional.empty();
    }

    private User seedDoctor(
            String email,
            List<String> legacyEmails,
            String fullName,
            String phone,
            String gender,
            LocalDate dateOfBirth,
            String address,
            Specialty specialty,
            String description,
            String qualification,
            Integer experienceYears
    ) {
        User doctorUser = seedUser(email, legacyEmails, Role.DOCTOR, fullName, phone, gender, dateOfBirth, address);
        Doctor doctor = doctorUser.getDoctor();
        if (doctor == null) {
            doctor = Doctor.builder()
                    .user(doctorUser)
                    .appointments(new ArrayList<>())
                    .build();
            doctorUser.setDoctor(doctor);
        }

        doctor.setSpecialty(specialty);
        doctor.setDescription(description);
        doctor.setQualification(qualification);
        doctor.setExperienceYears(experienceYears);

        return userRepository.save(doctorUser);
    }

    private void seedAppointments(List<User> patients, List<User> doctors, List<Medicine> medicines) {
        LocalDate today = LocalDate.now();

        upsertPendingAppointment(
                "DEMO-APT-001",
                patients.get(0),
                doctors.get(0).getDoctor(),
                today.plusDays(1),
                LocalTime.of(8, 0),
                "Dau dau va sot nhe"
        );
        upsertPendingAppointment(
                "DEMO-APT-002",
                patients.get(1),
                doctors.get(1).getDoctor(),
                today.plusDays(1),
                LocalTime.of(9, 0),
                "Kham tong quat cho tre em"
        );
        upsertPendingAppointment(
                "DEMO-APT-003",
                patients.get(2),
                doctors.get(2).getDoctor(),
                today.plusDays(2),
                LocalTime.of(8, 30),
                "Dau nguc va hoi hop"
        );
        upsertPendingAppointment(
                "DEMO-APT-004",
                patients.get(3),
                doctors.get(3).getDoctor(),
                today.plusDays(2),
                LocalTime.of(10, 0),
                "Noi man va ngua da"
        );
        upsertPendingAppointment(
                "DEMO-APT-005",
                patients.get(4),
                doctors.get(0).getDoctor(),
                today.plusDays(3),
                LocalTime.of(14, 0),
                "Met moi keo dai"
        );

        upsertCompletedAppointment(
                "DEMO-APT-006",
                patients.get(0),
                doctors.get(0).getDoctor(),
                today.minusDays(8),
                LocalTime.of(9, 30),
                "Ho va dau hong",
                "Ho, dau hong, sot nhe",
                "Viem hong cap",
                "Nghi ngoi, uong nhieu nuoc, tai kham neu sot cao",
                PrescriptionStatus.PENDING_DISPENSE,
                PaymentMethod.CASH,
                150000.0,
                List.of(
                        new PrescriptionItem(medicines.get(0), 10, "2 vien/ngay", "Uong sau an"),
                        new PrescriptionItem(medicines.get(2), 10, "1 vien/ngay", "Uong sau bua sang")
                )
        );
        upsertCompletedAppointment(
                "DEMO-APT-007",
                patients.get(1),
                doctors.get(1).getDoctor(),
                today.minusDays(6),
                LocalTime.of(10, 0),
                "Tieu chay va mat nuoc",
                "Tieu chay, moi met, kho mieng",
                "Roi loan tieu hoa nhe",
                "Bu nuoc, an nhe, theo doi than nhiet",
                PrescriptionStatus.DISPENSED,
                PaymentMethod.VNPAY,
                180000.0,
                List.of(
                        new PrescriptionItem(medicines.get(3), 5, "1 goi/lan", "Pha voi 200ml nuoc"),
                        new PrescriptionItem(medicines.get(2), 7, "1 vien/ngay", "Uong sau an")
                )
        );
        upsertCompletedAppointment(
                "DEMO-APT-008",
                patients.get(2),
                doctors.get(2).getDoctor(),
                today.minusDays(4),
                LocalTime.of(8, 0),
                "Theo doi huyet ap",
                "Huyet ap cao, dau dau nhe",
                "Tang huyet ap do I",
                "Dung thuoc deu, giam muoi, tai kham sau 2 tuan",
                PrescriptionStatus.PENDING_DISPENSE,
                PaymentMethod.CASH,
                220000.0,
                List.of(
                        new PrescriptionItem(medicines.get(8), 14, "1 vien/ngay", "Uong buoi sang")
                )
        );
        upsertCompletedAppointment(
                "DEMO-APT-009",
                patients.get(3),
                doctors.get(3).getDoctor(),
                today.minusDays(3),
                LocalTime.of(15, 0),
                "Viem mui di ung",
                "Hat hoi, ngua mui, noi me day nhe",
                "Viem mui di ung",
                "Han che tac nhan gay di ung, dung thuoc theo don",
                PrescriptionStatus.DISPENSED,
                PaymentMethod.MOMO,
                170000.0,
                List.of(
                        new PrescriptionItem(medicines.get(4), 7, "1 vien/ngay", "Uong buoi toi"),
                        new PrescriptionItem(medicines.get(7), 7, "1 vien/ngay", "Uong khi co trieu chung")
                )
        );
        upsertCompletedAppointment(
                "DEMO-APT-010",
                patients.get(4),
                doctors.get(0).getDoctor(),
                today.minusDays(2),
                LocalTime.of(13, 30),
                "Dau da day",
                "Dau thuong vi, day hoi",
                "Viem da day nhe",
                "An dung bua, tranh do cay nong, theo doi them",
                PrescriptionStatus.PENDING_DISPENSE,
                PaymentMethod.CASH,
                160000.0,
                List.of(
                        new PrescriptionItem(medicines.get(6), 10, "1 vien/ngay", "Uong truoc an sang")
                )
        );

        upsertCancelledAppointment(
                "DEMO-APT-011",
                patients.get(0),
                doctors.get(2).getDoctor(),
                today.minusDays(1),
                LocalTime.of(16, 0),
                "Benh nhan huy lich theo doi tim mach"
        );
        upsertPendingPaymentAppointment(
                "DEMO-APT-012",
                patients.get(2),
                doctors.get(0).getDoctor(),
                today.plusDays(4),
                LocalTime.of(15, 30),
                "Cho thanh toan phi dat lich"
        );
    }

    private void upsertPendingAppointment(
            String code,
            User patient,
            Doctor doctor,
            LocalDate date,
            LocalTime startTime,
            String reason
    ) {
        Appointment appointment = upsertBaseAppointment(
                code,
                patient,
                doctor,
                date,
                startTime,
                reason,
                AppointmentStatus.PENDING
        );
        clearFinishedData(appointment);
        appointmentRepository.save(appointment);
    }

    private void upsertPendingPaymentAppointment(
            String code,
            User patient,
            Doctor doctor,
            LocalDate date,
            LocalTime startTime,
            String reason
    ) {
        Appointment appointment = upsertBaseAppointment(
                code,
                patient,
                doctor,
                date,
                startTime,
                reason,
                AppointmentStatus.PENDING_PAYMENT
        );
        clearFinishedData(appointment);
        appointmentRepository.save(appointment);
    }

    private void upsertCancelledAppointment(
            String code,
            User patient,
            Doctor doctor,
            LocalDate date,
            LocalTime startTime,
            String reason
    ) {
        Appointment appointment = upsertBaseAppointment(
                code,
                patient,
                doctor,
                date,
                startTime,
                reason,
                AppointmentStatus.CANCELLED
        );
        clearFinishedData(appointment);
        appointmentRepository.save(appointment);
    }

    private void upsertCompletedAppointment(
            String code,
            User patient,
            Doctor doctor,
            LocalDate date,
            LocalTime startTime,
            String reason,
            String symptoms,
            String diagnosis,
            String treatmentPlan,
            PrescriptionStatus prescriptionStatus,
            PaymentMethod paymentMethod,
            Double paymentAmount,
            List<PrescriptionItem> prescriptionItems
    ) {
        Appointment appointment = upsertBaseAppointment(
                code,
                patient,
                doctor,
                date,
                startTime,
                reason,
                AppointmentStatus.COMPLETED
        );

        MedicalRecord record = appointment.getMedicalRecord();
        if (record == null) {
            record = MedicalRecord.builder()
                    .appointment(appointment)
                    .prescriptions(new ArrayList<>())
                    .medicalTests(new ArrayList<>())
                    .build();
            appointment.setMedicalRecord(record);
        }

        record.setSymptoms(symptoms);
        record.setDiagnosis(diagnosis);
        record.setTreatmentPlan(treatmentPlan);

        Prescription prescription = record.getPrescriptions()
                .stream()
                .findFirst()
                .orElse(null);
        if (prescription == null) {
            prescription = Prescription.builder()
                    .medicalRecord(record)
                    .prescriptionDetails(new ArrayList<>())
                    .build();
            record.getPrescriptions().add(prescription);
        }
        prescription.setStatus(prescriptionStatus);
        prescription.setDispensedAt(
                prescriptionStatus == PrescriptionStatus.DISPENSED
                        ? LocalDateTime.now().minusDays(1)
                        : null
        );
        prescription.getPrescriptionDetails().clear();
        for (PrescriptionItem item : prescriptionItems) {
            prescription.getPrescriptionDetails().add(
                    PrescriptionDetail.builder()
                            .prescription(prescription)
                            .medicine(item.medicine())
                            .quantity(item.quantity())
                            .dosage(item.dosage())
                            .instruction(item.instruction())
                            .build()
            );
        }

        Payment payment = appointment.getPayment();
        if (payment == null) {
            payment = Payment.builder()
                    .appointment(appointment)
                    .build();
            appointment.setPayment(payment);
        }
        payment.setAmount(paymentAmount);
        payment.setPaymentMethod(paymentMethod);
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        payment.setTransactionCode(code + "-PAY");
        payment.setPaidAt(LocalDateTime.now().minusDays(1));

        appointmentRepository.save(appointment);
    }

    private Appointment upsertBaseAppointment(
            String code,
            User patient,
            Doctor doctor,
            LocalDate date,
            LocalTime startTime,
            String reason,
            AppointmentStatus status
    ) {
        Appointment appointment = findDemoAppointment(code)
                .orElseGet(Appointment::new);

        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDate(date);
        appointment.setStartTime(startTime);
        appointment.setEndTime(startTime.plusMinutes(30));
        appointment.setReason(code + " - " + reason);
        appointment.setStatus(status);

        return appointment;
    }

    private Optional<Appointment> findDemoAppointment(String code) {
        return appointmentRepository.findAll()
                .stream()
                .filter(appointment -> appointment.getReason() != null)
                .filter(appointment -> appointment.getReason().startsWith(code + " - "))
                .findFirst();
    }

    private void clearFinishedData(Appointment appointment) {
        MedicalRecord medicalRecord = appointment.getMedicalRecord();
        if (medicalRecord != null) {
            appointment.setMedicalRecord(null);
            medicalRecordRepository.delete(medicalRecord);
        }

        Payment payment = appointment.getPayment();
        if (payment != null) {
            appointment.setPayment(null);
            paymentRepository.delete(payment);
        }
    }

    private record PrescriptionItem(
            Medicine medicine,
            Integer quantity,
            String dosage,
            String instruction
    ) {
    }
}
