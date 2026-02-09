package com.cinema.vortex.users.domain.ports.in;

import com.cinema.vortex.users.domain.model.UserModel;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IUserInPort {
    Mono<UserModel> registerUser(UserModel user);
    Mono<UserModel> getUserById(Long id);
    Mono<UserModel> getUserByEmail(String email);
    Mono<UserModel> updateUser(UserModel user);
    Mono<Void> deactivateUser(Long id);
    Flux<UserModel> getAllUsers();
}