package org.example.datting.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.datting.enums.Gender;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserPreferenceRequest {
    private Integer minAge;
    private Integer maxAge;
    private Gender gender;
    private Double maxDestance;
}
