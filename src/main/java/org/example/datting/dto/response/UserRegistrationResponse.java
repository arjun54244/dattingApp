package org.example.datting.dto.response;

import lombok.Getter;
import lombok.Setter;
import org.example.datting.enums.AccountStatus;
import org.example.datting.enums.Role;

import java.time.LocalDateTime;

@Getter
@Setter
public class UserRegistrationResponse {
    private Long id;
    private String email;
    private Role role;
    private AccountStatus status;
    private LocalDateTime createdAt;
}
