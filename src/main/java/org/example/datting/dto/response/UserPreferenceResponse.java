package org.example.datting.dto.response;

import org.example.datting.enums.Gender;

public class UserPreferenceResponse {
    private Long id;
    private String userId;
    private Integer minAge;
    private Integer maxAge;
    private Gender gender;
    private Double maxDestance;
}
