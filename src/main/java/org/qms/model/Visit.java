package org.qms.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@RequiredArgsConstructor
@Data
@Table(name = "visits")
public class Visit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name= "patientId")
    private Patient patient;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name= "doctorId")
    private Doctor doctor;

    @DateTimeFormat
    private LocalDateTime dateStart;

    @DateTimeFormat
    private LocalDateTime dateEnd;

    @Column(name = "reminder_sent")
    private Boolean reminderSent = false;

    public boolean isReminderSent() {
        return reminderSent;
    }
}
