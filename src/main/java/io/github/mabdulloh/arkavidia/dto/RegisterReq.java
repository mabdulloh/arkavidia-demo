package io.github.mabdulloh.arkavidia.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegisterReq(
        @NotBlank(message = "Email wajib diisi")
        @Email(message = "Format email tidak valid")
        String email
) {}
