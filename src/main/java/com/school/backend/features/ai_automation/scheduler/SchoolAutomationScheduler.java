package com.school.backend.features.ai_automation.scheduler;

import com.school.backend.features.ai_automation.service.AiAutomationService;
import com.school.backend.features.ai_automation.service.DatabaseBackupService;
import com.school.backend.features.attendance.entity.AttendanceStatus;
import com.school.backend.features.attendance.entity.StudentAttendance;
import com.school.backend.features.attendance.repository.StudentAttendanceRepository;
import com.school.backend.features.auth.entity.User;
import com.school.backend.features.auth.entity.UserRole;
import com.school.backend.features.auth.repository.UserRepository;
import com.school.backend.features.fees.entity.PaymentStatus;
import com.school.backend.features.fees.entity.StudentFeeInvoice;
import com.school.backend.features.fees.repository.FeeInvoiceRepository;
import com.school.backend.features.notification.gateway.UnifiedMessagingService;
import com.school.backend.features.school_profile.repository.SchoolSettingRepository;
import com.school.backend.features.students.entity.ParentGuardian;
import com.school.backend.features.students.entity.StudentProfile;
import com.school.backend.features.students.entity.StudentStatus;
import com.school.backend.features.students.repository.ParentGuardianRepository;
import com.school.backend.features.students.repository.StudentRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SchoolAutomationScheduler {

    private final StudentRepository studentRepository;
    private final ParentGuardianRepository guardianRepository;
    private final StudentAttendanceRepository attendanceRepository;
    private final FeeInvoiceRepository feeInvoiceRepository;
    private final UserRepository userRepository;
    private final SchoolSettingRepository settingRepository;
    private final UnifiedMessagingService messagingService;
    private final AiAutomationService automationService;
    private final DatabaseBackupService backupService;

    @Value("${app.automation.enabled:true}")
    private boolean automationEnabled;

    // Daily at 8:00 AM (configured timezone, default Asia/Kolkata)
    @Scheduled(cron = "0 0 8 * * *", zone = "${app.timezone:Asia/Kolkata}")
    public int sendDailyBirthdayWishes() {
        if (!automationEnabled || !isEnabled("AUTO_BIRTHDAY_WISHES")) {
            return 0;
        }
        LocalDate today = LocalDate.now();
        List<StudentProfile> birthdayStudents = studentRepository.findAll().stream()
                .filter(s -> s.getStatus() == StudentStatus.ACTIVE)
                .filter(s -> s.getDateOfBirth() != null
                        && s.getDateOfBirth().getMonthValue() == today.getMonthValue()
                        && s.getDateOfBirth().getDayOfMonth() == today.getDayOfMonth())
                .toList();

        for (StudentProfile s : birthdayStudents) {
            String msg = "Warm birthday wishes to " + s.getFullName() + "! Wishing you a wonderful year ahead.";
            if (s.getUserId() != null) {
                messagingService.sendInApp(s.getUserId(), "Happy Birthday!", msg);
            }
            if (s.getEmail() != null && !s.getEmail().isBlank()) {
                messagingService.sendEmail(s.getEmail(), "Happy Birthday, " + s.getFullName() + "!", msg);
            }
            if (s.getPhone() != null && !s.getPhone().isBlank()) {
                messagingService.sendWhatsApp(s.getPhone(), msg);
            }
        }
        log.info("Birthday wishes job sent for {} student(s)", birthdayStudents.size());
        return birthdayStudents.size();
    }

    // Daily at 9:00 AM
    @Scheduled(cron = "0 0 9 * * *", zone = "${app.timezone:Asia/Kolkata}")
    public int sendDailyFeeReminders() {
        if (!automationEnabled || !isEnabled("AUTO_FEE_REMINDERS")) {
            return 0;
        }
        LocalDate today = LocalDate.now();
        LocalDate upcomingLimit = today.plusDays(3);
        List<ParentGuardian> allGuardians = guardianRepository.findAll();

        List<StudentFeeInvoice> targetInvoices = feeInvoiceRepository.findAll().stream()
                .filter(i -> i.getStatus() != PaymentStatus.PAID && i.getDueDate() != null)
                .filter(i -> !i.getDueDate().isAfter(upcomingLimit))
                .toList();

        int sentCount = 0;
        for (StudentFeeInvoice inv : targetInvoices) {
            BigDecimal total = inv.getTotalAmount() != null ? inv.getTotalAmount() : BigDecimal.ZERO;
            BigDecimal paid = inv.getPaidAmount() != null ? inv.getPaidAmount() : BigDecimal.ZERO;
            BigDecimal balance = total.subtract(paid);
            if (balance.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            String title = inv.getDueDate().isBefore(today) ? "Overdue Fee Reminder" : "Upcoming Fee Reminder";
            String msg = "Fee invoice #" + inv.getId() + " has a pending balance of INR " + balance
                    + " (due date: " + inv.getDueDate() + "). Please clear the dues at the earliest.";

            for (ParentGuardian g : allGuardians) {
                if (g.getStudent() != null && inv.getStudentId().equals(g.getStudent().getId())) {
                    messagingService.notifyGuardianAllChannels(g, title, msg);
                    sentCount++;
                }
            }
        }
        log.info("Fee reminder job triggered {} guardian notification(s)", sentCount);
        return sentCount;
    }

    // Daily at 11:00 AM
    @Scheduled(cron = "0 0 11 * * *", zone = "${app.timezone:Asia/Kolkata}")
    public int sendDailyAbsenceNotifications() {
        if (!automationEnabled || !isEnabled("AUTO_ABSENCE_ALERTS")) {
            return 0;
        }
        LocalDate today = LocalDate.now();
        List<ParentGuardian> allGuardians = guardianRepository.findAll();
        List<StudentAttendance> absentees = attendanceRepository.findByAttendanceDate(today).stream()
                .filter(a -> a.getStatus() == AttendanceStatus.ABSENT)
                .toList();

        int sentCount = 0;
        for (StudentAttendance a : absentees) {
            String studentName = studentRepository.findById(a.getStudentId())
                    .map(StudentProfile::getFullName)
                    .orElse("Your child");
            String msg = studentName + " was marked ABSENT on " + today
                    + ". Please contact the school office or submit a leave request if required.";

            for (ParentGuardian g : allGuardians) {
                if (g.getStudent() != null && a.getStudentId().equals(g.getStudent().getId())) {
                    messagingService.notifyGuardianAllChannels(g, "Absence Alert", msg);
                    sentCount++;
                }
            }
        }
        log.info("Absence alert job triggered {} guardian notification(s)", sentCount);
        return sentCount;
    }

    // Daily at 5:00 PM
    @Scheduled(cron = "0 0 17 * * *", zone = "${app.timezone:Asia/Kolkata}")
    public int sendDailyAttendanceSummary() {
        if (!automationEnabled || !isEnabled("AUTO_DAILY_ATTENDANCE_REPORT")) {
            return 0;
        }
        Map<String, Object> summary = automationService.getInsightsSummary();
        String title = "Daily Attendance & School Summary (" + summary.get("asOfDate") + ")";
        String body = "Present today: " + summary.get("todayPresent")
                + "\nAbsent today: " + summary.get("todayAbsent")
                + "\nActive students: " + summary.get("activeStudents")
                + "\nPending fees: INR " + summary.get("totalPendingFees")
                + "\nOverdue invoices: " + summary.get("overdueInvoiceCount");

        List<User> admins = userRepository.findAll().stream()
                .filter(u -> u.getRole() == UserRole.SUPER_ADMIN
                        || u.getRole() == UserRole.ADMIN
                        || u.getRole() == UserRole.PRINCIPAL)
                .toList();

        for (User admin : admins) {
            messagingService.sendInApp(admin.getId(), title, body);
            if (admin.getEmail() != null && !admin.getEmail().isBlank()) {
                messagingService.sendEmail(admin.getEmail(), title, body);
            }
        }
        log.info("Daily attendance summary sent to {} admin/principal account(s)", admins.size());
        return admins.size();
    }

    // Configurable cron (default 2:00 AM)
    @Scheduled(cron = "${app.backup.cron:0 0 2 * * *}", zone = "${app.timezone:Asia/Kolkata}")
    public void runDailyDatabaseBackup() {
        if (!automationEnabled) {
            return;
        }
        Map<String, Object> result = backupService.runBackup(false);
        log.info("Scheduled database backup result: {}", result);
    }

    private boolean isEnabled(String settingKey) {
        return settingRepository.findBySettingKeyIgnoreCase(settingKey)
                .map(s -> !"false".equalsIgnoreCase(s.getSettingValue()))
                .orElse(true);
    }
}