package com.cinema.vortex.users.infra.driver.rest.dto.response;

import com.cinema.vortex.users.domain.model.RoleEnum;
import com.cinema.vortex.users.domain.model.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String documentType;
    private String documentNumber;
    private RoleEnum role;
    private StatusEnum status;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;
}