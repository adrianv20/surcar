package com.surcar.main.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthRequest {

    @NotBlank(message = "El Correo es requerido")
    @Email(message = "El Email debe ser válido")
    private String email;

    @NotBlank(message = "La Contraseña es requerida")
    @Size(min = 6, message = "La Contraseña debe tener al menos 6 caracteres")
    private String password;
}
