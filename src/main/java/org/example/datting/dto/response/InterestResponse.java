package org.example.datting.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterestResponse {
    private Long id;
    private String name;
    private String description;
}
