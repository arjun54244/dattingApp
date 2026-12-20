package org.example.datting.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.datting.enums.Gender;
import org.example.datting.enums.ProfileVisibility;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Builder
@Table(
        name = "user_profiles",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_user_profile",
                columnNames = {"user_id"}
        )
)
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    @Column(nullable = false, length = 1000)
    private String bio;

    @Column(nullable = false)
    private String city;

    private Double latitude;

    private Double longitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProfileVisibility visibility;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.visibility == null) {
            this.visibility = ProfileVisibility.PUBLIC;
        }
    }
}
