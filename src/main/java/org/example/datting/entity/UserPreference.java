package org.example.datting.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.datting.enums.Gender;
import org.hibernate.Length;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "user_preference")
public class UserPreference {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @Column(name = "user_id")
    private User user;

    @Column(nullable = false)
    private Integer minAge;


    @Column(nullable = false)
    private Integer maxAge;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Gender gender;


}
