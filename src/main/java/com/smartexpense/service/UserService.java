package com.smartexpense.service;

import com.smartexpense.dto.*;

import java.util.List;

public interface UserService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    UserInfoResponse getCurrentUser(String email);

    UserInfoResponse updateUser(String email, UserUpdateRequest request);

    void changePassword(String email, ChangePasswordRequest request);

    List<UserInfoResponse> getAllUsers();

    void deleteUser(Long id);
}
