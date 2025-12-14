package org.qms.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.qms.exception.NotFoundException;
import org.qms.exception.NotificationsDisabledException;
import org.qms.exception.SmsApiException;
import org.qms.model.Patient;
import org.qms.model.QmsUser;
import org.qms.model.Visit;
import org.qms.repositories.PatientRepository;
import org.qms.repositories.VisitRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final PatientRepository patientRepository;
    private final VisitRepository visitRepository;
    private final SmsService smsService;
    private final PushService pushService;


    @Transactional
    public void sendAppointmentReminder(Long patientId, String message) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new NotFoundException("Patient with id " + patientId + " not found"));

        if (!patient.isSmsNotificationsEnabled()) {
            throw new NotificationsDisabledException("Patient with id " + patientId + " has disabled notifications");
        }

        QmsUser user = patient.getUser();

        smsService.sendSingleSms(user.getPhone(), message);
    }

    public void scheduleSmsReminder(Long patientId, String message, LocalDateTime reminderTime) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new NotFoundException("Patient with id " + patientId + " not found"));

        if (patient.isSmsNotificationsEnabled()) {
            ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
            long delay = ChronoUnit.SECONDS.between(LocalDateTime.now(), reminderTime);

            scheduler.schedule(() -> {
                try {
                    smsService.sendSingleSms(patient.getUser().getPhone(), message);
                } catch (SmsApiException e) {
                    log.error("Błąd wysyłki zaplanowanego SMS dla pacjenta ID: {}", patientId, e);
                }
            }, delay, TimeUnit.SECONDS);
        }
    }

    // Schedule notification checks
    @Async
    //@Scheduled(cron = "* * 6 * * *")
    @Scheduled(cron = "1 * * * * *")
    @Transactional
    public void checkDailyReminders() {
        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(0).withMinute(0);
        LocalDateTime end = start.plusDays(1).minusSeconds(1);

        visitRepository.findByDateStartBetween(start, end)
                .forEach(this::sendReminderIfNeeded);
    }

    // Send a sms message
    private void sendReminderIfNeeded(Visit visit) {
        try {
            if (!visit.isReminderSent() && visit.getPatient().isSmsNotificationsEnabled()) {
                smsService.sendSingleSms(
                        visit.getPatient().getUser().getPhone(),
                        buildReminderMessage(visit)
                );

                String deviceToken = visit.getPatient().getUser().getDeviceToken();
                if (deviceToken != null && !deviceToken.isEmpty()) {
                    pushService.sendIosPush(
                            deviceToken,
                            "Przypomnienie o wizycie",
                            buildReminderMessage(visit));
                }
            }
        } catch (SmsApiException e) {
            log.error("Error while sending SMS to visit with ID: {}", visit.getId(), e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Create a message to be sent
    private String buildReminderMessage(Visit visit) {
        return String.format(
                "Przypomnienie: Wizyta u %s dnia %s o %s.",
                visit.getDoctor().getUser().getName() + " " + visit.getDoctor().getUser().getSurname(),
                visit.getDateStart().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),
                visit.getDateStart().format(DateTimeFormatter.ofPattern("HH:mm"))
        );
    }
}
