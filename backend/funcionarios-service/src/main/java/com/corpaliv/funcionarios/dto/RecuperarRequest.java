package com.corpaliv.funcionarios.dto;

import jakarta.validation.constraints.NotBlank;

public record RecuperarRequest(
        @NotBlank String usuario,
        @NotBlank String respuesta,
        @NotBlank String claveNueva
) {}