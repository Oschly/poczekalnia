INSERT INTO roles (name)
VALUES  ('ROLE_ADMIN'),
        ('ROLE_PATIENT'),
        ('ROLE_RECEPTION'),
        ('ROLE_DOCTOR');

INSERT INTO users (username, email, phone, name, surname, password)
VALUES  ('jan.kowalski', 'jan.kowalski@qms.com', '48123456789', 'jan', 'kowalski','$2a$10$j3shnF3spfq4BdzLD3KL8uoQVe8tnIZ6xXRuvKL8xNlV1c2k76opm'),
        ('roman.stolarski', 'roman.stolarski@qms.com','48000000000','Roman', 'Stolarski', '$2a$10$j3shnF3spfq4BdzLD3KL8uoQVe8tnIZ6xXRuvKL8xNlV1c2k76opm'),
        ('sebastian.wysocki', 'sebastian.wysocki@qms.com', '48123456789', 'Sebastian', 'Wysocki','$2a$10$j3shnF3spfq4BdzLD3KL8uoQVe8tnIZ6xXRuvKL8xNlV1c2k76opm'),
        ('witkacy.nowak', 'witkacy.nowak@qms.com', '48123456789', 'Witkacy', 'Nowak','$2a$10$j3shnF3spfq4BdzLD3KL8uoQVe8tnIZ6xXRuvKL8xNlV1c2k76opm'),
        ('stefan.polak', 'stefan.polak@qms.com','48123456789','Stefan', 'Polak','$2a$10$j3shnF3spfq4BdzLD3KL8uoQVe8tnIZ6xXRuvKL8xNlV1c2k76opm'),
        ('zdzislaw.niemiec', 'zdzislaw.niemiec@qms.com', '48123456789', 'Zdzisław','Niemiec','$2a$10$j3shnF3spfq4BdzLD3KL8uoQVe8tnIZ6xXRuvKL8xNlV1c2k76opm'),
        ('bozydar.europejski', 'bozydar.europejski@qms.com', '48123456789', 'Bożydar', 'Europejski','$2a$10$j3shnF3spfq4BdzLD3KL8uoQVe8tnIZ6xXRuvKL8xNlV1c2k76opm');

INSERT INTO user_roles (role_id, user_id)
VALUES  (2, 1),
        (2, 2),
        (2, 3),
        (2, 4),
        (4, 5),
        (4, 6),
        (4, 7);

INSERT INTO patients (user_id, pesel, sms_notifications_enabled, push_notifications_enabled)
VALUES  (1, '99999999999', true, true),
        (2,'12314245242', true, true),
        (3, '11323231232', true, true),
        (4, '0031454343242', true, true);

INSERT INTO doctors (user_id, job_id_number, specialization)
VALUES  (5, '971', 'Pediatra'),
        (6, '971', 'Dermatolog'),
        (7, '971', 'Kardiolog');

INSERT INTO visits (date_end, date_start, doctor_id, id, patient_id)
VALUES  ('2026-04-03 09:00:00.000000', '2026-04-03 08:00:00.000000', 1, 1, 1),
        ('2026-04-03 10:00:00.000000', '2026-04-03 09:00:00.000000', 1, 2, 1),
        ('2026-04-03 12:00:00.000000', '2026-04-03 11:00:00.000000', 1, 3, 1),
        ('2026-04-03 12:00:00.000000', '2026-04-03 11:00:00.000000', 2, 4, 2),
        ('2026-04-03 12:00:00.000000', '2026-04-03 11:00:00.000000', 3, 5, 3);

SELECT setval(pg_get_serial_sequence('visits', 'id'), (SELECT MAX(id) FROM visits), true);
SELECT setval(pg_get_serial_sequence('users', 'id'), (SELECT MAX(id) FROM users), true);
SELECT setval(pg_get_serial_sequence('doctors', 'id'), (SELECT MAX(id) FROM doctors), true);
SELECT setval(pg_get_serial_sequence('patients', 'id'), (SELECT MAX(id) FROM patients), true);
SELECT setval(pg_get_serial_sequence('roles', 'id'), (SELECT MAX(id) FROM roles), true);
