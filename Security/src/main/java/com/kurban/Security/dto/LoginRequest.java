package com.kurban.Security.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank
        @Size(max = 30,message = "username can't be blank or longer than 30 characters.")
        String username,
        @NotBlank
        @Size(min = 8,max = 20,message = "password must be 8 to 20 characters long.")
        String password
) {
}
