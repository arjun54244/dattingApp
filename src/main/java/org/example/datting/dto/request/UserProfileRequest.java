package org.example.datting.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.example.datting.enums.Gender;
import org.example.datting.enums.ProfileVisibility;

import java.time.LocalDate;

@Getter
@Setter
public class UserProfileRequest {

    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Full name cannot exceed 100 characters")
    private String fullName;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @NotNull(message = "Gender is required")
    private Gender gender;

    @NotBlank(message = "Bio is required")
    @Size(max = 1000, message = "Bio cannot exceed 1000 characters")
    private String bio;

    @NotBlank(message = "City is required")
    private String city;

    private Double latitude;

    private Double longitude;

    private ProfileVisibility visibility;
}
