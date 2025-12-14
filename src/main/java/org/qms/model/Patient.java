package org.qms.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Entity
@AllArgsConstructor
@RequiredArgsConstructor
@Data
@Table(name = "patients")
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String pesel;

    private boolean smsNotificationsEnabled = true;

    private boolean pushNotificationsEnabled = true;

    @OneToOne
    @JoinColumn(name = "userId")
    private QmsUser user;
}
