package com.corpaliv.funcionarios.dto;

import com.corpaliv.funcionarios.model.Rol;
import jakarta.validation.constraints.*;

public record RegistroUsuarioRequest(
        @NotBlank @Size(min = 3, max = 40) @Pattern(regexp = "^[A-Za-z0-9._-]+$") String usuario,
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank String clave,
        @NotNull Rol rol,
        @NotBlank String respuesta
) {}