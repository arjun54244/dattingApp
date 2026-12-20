package org.example.datting.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.datting.enums.Gender;
import org.example.datting.enums.ProfileVisibility;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class UserProfileResponse {
    private Long id;
    private Long userId;
    private String fullName;
    private LocalDate dateOfBirth;
    private Gender gender;
    private String bio;
    private String city;
    private Double latitude;
    private Double longitude;
    private ProfileVisibility visibility;
    private LocalDateTime createdAt;
}
