package com.corpaliv.funcionarios.dto;

import jakarta.validation.constraints.*;

public record PerfilRequest(
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank String claveActual,
        String claveNueva
) {}