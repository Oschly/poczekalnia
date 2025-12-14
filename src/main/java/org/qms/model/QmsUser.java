package org.qms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@AllArgsConstructor
@RequiredArgsConstructor
@Builder
@Data
@Table(name = "users")
public class QmsUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 3, max = 50)
    private String username;

    @Size(min = 6, max = 50)
    @Email
    private String email;

    @NotBlank(message = "Phone number cannot be blank")
    @Digits(integer = 11, fraction = 0)
    private String phone;

    @NotBlank
    @Size(min = 8, max = 200, message = "Password has to be between 8 and 200 characters")
    private String password;

    private String deviceToken;

    @NotBlank
    private String name;

    @NotBlank
    private String surname;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    public QmsUser(String username, String email, String phone, String name, String surname, String encode) {
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.name = name;
        this.surname = surname;
        this.password = encode;
    }
}