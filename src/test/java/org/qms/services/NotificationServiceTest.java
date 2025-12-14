package org.qms.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.qms.model.Doctor;
import org.qms.model.Patient;
import org.qms.model.QmsUser;
import org.qms.model.Visit;
import org.qms.repositories.PatientRepository;
import org.qms.repositories.VisitRepository;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private PatientRepository patientRepository;
    @Mock
    private VisitRepository visitRepository;
    @Mock
    private SmsService smsService;
    @Mock
    private PushService pushService;

    @Test
    void checkDailyReminders_sendsForVisits() throws Exception {
        NotificationService svc = new NotificationService(patientRepository, visitRepository, smsService, pushService);

        QmsUser patientUser = new QmsUser();
        patientUser.setPhone("123");
        // no device token -> push should not be invoked in this test
        Patient patient = new Patient();
        patient.setUser(patientUser);
        patient.setSmsNotificationsEnabled(true);

        QmsUser doctorUser = new QmsUser();
        doctorUser.setName("Jan");
        doctorUser.setSurname("Kowalski");
        Doctor doctor = new Doctor();
        doctor.setUser(doctorUser);

        Visit visit = new Visit();
        visit.setId(1L);
        visit.setPatient(patient);
        visit.setDoctor(doctor);
        visit.setDateStart(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0));
        visit.setReminderSent(false);

        when(visitRepository.findByDateStartBetween(any(), any())).thenReturn(Collections.singletonList(visit));

        svc.checkDailyReminders();

        verify(smsService).sendSingleSms(eq("123"), contains("Przypomnienie"));
        verify(pushService, never()).sendIosPush(any(), any(), any());
    }

    @Test
    void checkDailyReminders_sendsPushWhenDeviceTokenPresent() throws Exception {
        NotificationService svc = new NotificationService(patientRepository, visitRepository, smsService, pushService);

        QmsUser patientUser = new QmsUser();
        patientUser.setPhone("123");
        patientUser.setDeviceToken("token123");
        Patient patient = new Patient();
        patient.setUser(patientUser);
        patient.setSmsNotificationsEnabled(true);

        QmsUser doctorUser = new QmsUser();
        doctorUser.setName("Jan");
        doctorUser.setSurname("Kowalski");
        Doctor doctor = new Doctor();
        doctor.setUser(doctorUser);

        Visit visit = new Visit();
        visit.setId(1L);
        visit.setPatient(patient);
        visit.setDoctor(doctor);
        visit.setDateStart(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0));
        visit.setReminderSent(false);

        when(visitRepository.findByDateStartBetween(any(), any())).thenReturn(Collections.singletonList(visit));

        svc.checkDailyReminders();

        verify(smsService).sendSingleSms(eq("123"), contains("Przypomnienie"));
        verify(pushService).sendIosPush(eq("token123"), eq("Przypomnienie o wizycie"), contains("Przypomnienie"));
    }
}
