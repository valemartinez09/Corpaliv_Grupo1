package com.corpaliv.funcionarios.config;


import com.corpaliv.funcionarios.model.Funcionario;
import com.corpaliv.funcionarios.repository.FuncionarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import com.corpaliv.funcionarios.dto.*;
import com.corpaliv.funcionarios.model.Rol;
@Component
public class DatosIniciales implements CommandLineRunner {

    private final FuncionarioRepository repositorio;
    private final PasswordEncoder encoder;

    public DatosIniciales(FuncionarioRepository repositorio, PasswordEncoder encoder) {
        this.repositorio = repositorio;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        crear("admin", "Administrador Demo", "admin2026", Rol.ADMINISTRADOR);
        crear("funcionario", "Funcionario Demo", "alba2026", Rol.FUNCIONARIO);
    }

    private void crear(String usuario, String nombre, String clave, Rol rol) {
        if (repositorio.existsByUsuario(usuario)) return;
        Funcionario f = new Funcionario();
        f.setUsuario(usuario);
        f.setNombre(nombre);
        f.setClaveHash(encoder.encode(clave));
        f.setRol(rol);
        f.setActivo(true);
        repositorio.save(f);
    }
}