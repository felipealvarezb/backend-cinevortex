package com.cinema.vortex.users.application.usecases;

import com.cinema.vortex.users.domain.model.StatusEnum;
import com.cinema.vortex.users.domain.model.UserModel;
import com.cinema.vortex.users.domain.ports.in.IUserInPort;
import com.cinema.vortex.users.infra.driven.r2dbc.adapter.UserRepositoryAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserUseCaseImpl implements IUserInPort {

    private final UserRepositoryAdapter userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Mono<UserModel> registerUser(UserModel user) {
        return userRepository.findByEmail(user.getEmail())
                .hasElement()
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new RuntimeException("Email already exists"));
                    }
                    
                    UserModel newUser = UserModel.builder()
                            .email(user.getEmail())
                            .passwordHash(passwordEncoder.encode(user.getPasswordHash()))
                            .firstName(user.getFirstName())
                            .lastName(user.getLastName())
                            .phoneNumber(user.getPhoneNumber())
                            .documentType(user.getDocumentType())
                            .documentNumber(user.getDocumentNumber())
                            .role(user.getRole())
                            .status(StatusEnum.ACTIVE)
                            .createdAt(LocalDateTime.now())
                            .updatedAt(LocalDateTime.now())
                            .build();
                    
                    return userRepository.save(newUser);
                });
    }

    @Override
    public Mono<UserModel> getUserById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public Mono<UserModel> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public Mono<UserModel> updateUser(UserModel user) {
        return userRepository.findById(user.getId())
                .flatMap(existingUser -> {
                    existingUser.setFirstName(user.getFirstName());
                    existingUser.setLastName(user.getLastName());
                    existingUser.setPhoneNumber(user.getPhoneNumber());
                    existingUser.setUpdatedAt(LocalDateTime.now());
                    return userRepository.save(existingUser);
                });
    }

    @Override
    public Mono<Void> deactivateUser(Long id) {
        return userRepository.findById(id)
                .flatMap(user -> {
                    user.setStatus(StatusEnum.INACTIVE);
                    user.setUpdatedAt(LocalDateTime.now());
                    return userRepository.save(user);
                })
                .then();
    }

    @Override
    public Flux<UserModel> getAllUsers() {
        return userRepository.findByRole(com.cinema.vortex.users.domain.model.RoleEnum.USER);
    }
}