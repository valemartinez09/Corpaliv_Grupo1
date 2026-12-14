package com.corpaliv.funcionarios.dto;

import com.corpaliv.funcionarios.model.Funcionario;
import com.corpaliv.funcionarios.model.Rol;

public record LoginResponse(Long id, String usuario, String nombre, Rol rol) {

    public static LoginResponse desde(Funcionario f) {
        return new LoginResponse(f.getId(), f.getUsuario(), f.getNombre(), f.getRol());
    }
}