package org.example.datting.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserInterestResponse {
    private Long id;
    private Long userId;
    private Long interestId;
    private String interestName;
}
