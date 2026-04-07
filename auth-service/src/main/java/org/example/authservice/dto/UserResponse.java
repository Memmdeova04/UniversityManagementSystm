package org.example.authservice.dto;

import lombok.Data;
import org.example.authservice.util.RoleType;

@Data
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private RoleType role;
    private boolean active;
    private boolean passwordResetRequired;
}
