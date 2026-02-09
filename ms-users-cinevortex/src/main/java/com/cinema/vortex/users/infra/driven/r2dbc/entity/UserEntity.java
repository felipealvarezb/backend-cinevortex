package com.cinema.vortex.users.infra.driven.r2dbc.entity;

import com.cinema.vortex.users.domain.model.RoleEnum;
import com.cinema.vortex.users.domain.model.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table("users")
public class UserEntity {
    @Id
    private Long id;
    
    @Column("email")
    private String email;
    
    @Column("password_hash")
    private String passwordHash;
    
    @Column("first_name")
    private String firstName;
    
    @Column("last_name")
    private String lastName;
    
    @Column("phone_number")
    private String phoneNumber;
    
    @Column("document_type")
    private String documentType;
    
    @Column("document_number")
    private String documentNumber;
    
    @Column("role")
    private RoleEnum role;
    
    @Column("status")
    private StatusEnum status;
    
    @Column("created_at")
    private LocalDateTime createdAt;
    
    @Column("updated_at")
    private LocalDateTime updatedAt;
    
    @Column("last_login")
    private LocalDateTime lastLogin;
}