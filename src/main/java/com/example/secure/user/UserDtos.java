package com.example.secure.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

public final class UserDtos {
    private UserDtos() {}

    public record UserView(
        Long id,
        String username,
        boolean enabled,
        boolean locked,
        Set<String> roles,
        Long employeeId,
        String employeeCode,
        String employeeName) {}

    public record CreateUser(
        @NotNull Long employeeId,
        @NotBlank @Size(max = 128) String password,
        @NotEmpty Set<@NotBlank String> roles) {}

    public record SetRoles(@NotEmpty Set<@NotBlank String> roles) {}

    public record SetEnabled(boolean enabled) {}

    public record ResetPassword(@NotBlank @Size(max = 128) String password) {}

    /** Partial update used by the admin edit-user form. */
    public record UpdateUser(
        Long employeeId,
        Set<@NotBlank String> roles,
        Boolean enabled,
        @Size(max = 128) String password) {}
}
