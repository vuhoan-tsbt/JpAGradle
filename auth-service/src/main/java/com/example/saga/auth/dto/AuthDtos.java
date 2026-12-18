package com.example.saga.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank(message = "Tên đăng nhập không được để trống")
            @Size(min = 3, max = 30, message = "Tên đăng nhập phải từ 3 đến 30 ký tự")
            @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Tên đăng nhập chỉ được chứa chữ cái, số và dấu gạch dưới")
            String username,

            @NotBlank(message = "Email không được để trống")
            @Email(message = "Email không đúng định dạng")
            @Size(max = 120, message = "Email tối đa 120 ký tự")
            String email,

            @NotBlank(message = "Họ tên không được để trống")
            @Size(min = 2, max = 80, message = "Họ tên phải từ 2 đến 80 ký tự")
            String fullName,

            @NotBlank(message = "Mật khẩu không được để trống")
            @Pattern(
                    regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,100}$",
                    message = "Mật khẩu tối thiểu 8 ký tự, gồm ít nhất 1 chữ hoa, 1 chữ thường và 1 chữ số"
            )
            String password
    ) {
    }

    public record LoginRequest(
            @NotBlank(message = "Vui lòng nhập tên đăng nhập")
            String username,
            @NotBlank(message = "Vui lòng nhập mật khẩu")
            String password
    ) {
    }

    public record RefreshTokenRequest(
            @NotBlank(message = "Refresh token không được để trống")
            String refreshToken
    ) {
    }

    public record AuthResponse(
            Long userId,
            String username,
            String email,
            String fullName,
            List<String> roles,
            String accessToken,
            String refreshToken,
            String tokenType
    ) {
    }

    public record UserProfileResponse(
            Long userId,
            String username,
            String email,
            String fullName,
            List<String> roles
    ) {
    }
}
