package com.kurban.Security.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RoleRequest (
        @NotBlank(message = "Role name can't be blank")
        @Pattern(regexp = "^[A-Za-z_]+$", message = "Only alphabets and underscore are allowed")
        @Size(max = 15, message = "Role name can't be more than 15 characters.")
        String roleName
){
}
