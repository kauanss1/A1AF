package com.a1acarwash.dto;

import com.a1acarwash.domain.PerfilUsuario;

public record LoginResponse(String token, PerfilUsuario perfil, String nome, Long id) {
}
