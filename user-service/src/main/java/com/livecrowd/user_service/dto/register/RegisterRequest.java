package com.livecrowd.user_service.dto.register;

import com.livecrowd.user_service.validation.ValidationGroups;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class RegisterRequest {

    @NotBlank(message = "Username is required", groups = ValidationGroups.BasicChecks.class)
    @Size(min = 4, max = 20, message = "Username must be between 4 and 20 characters", groups = ValidationGroups.AdvancedChecks.class)
    @Pattern(regexp = "^[a-zA-Z0-9_.-]+$", message = "Username can contain letters, numbers, underscores, dots, and hyphens only", groups = ValidationGroups.AdvancedChecks.class)
    private String username;

    @NotBlank(message = "Email is required", groups = ValidationGroups.BasicChecks.class)
    @Email(message = "Email must be a valid email address", groups = ValidationGroups.BasicChecks.class)
    private String email;

    @NotBlank(message = "Password is required", groups = ValidationGroups.BasicChecks.class)
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters", groups = ValidationGroups.AdvancedChecks.class)
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character", groups = ValidationGroups.AdvancedChecks.class)
    private String password;

    @Size(max = 50, message = "First name must be at most 50 characters")
    private String firstName;

    @Size(max = 50, message = "Last name must be at most 50 characters")
    private String lastName;

    @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Phone number must be valid and contain only digits, optionally starting with +")
    private String phoneNumber;

    private List<@NotBlank(message = "Role cannot be blank") String> roles;
}