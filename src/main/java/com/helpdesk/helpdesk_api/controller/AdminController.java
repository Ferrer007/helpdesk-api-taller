package com.helpdesk.helpdesk_api.controller;

import com.helpdesk.helpdesk_api.model.Rol;
import com.helpdesk.helpdesk_api.model.Usuario;
import com.helpdesk.helpdesk_api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UsuarioRepository usuarioRepository;

    @PostMapping("/soporte")
    public ResponseEntity<Map<String, String>> ascenderASoporte(@RequestBody Map<String, String> body) {
        String email = body.get("email");

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        usuario.setRol(Rol.SOPORTE);
        usuarioRepository.save(usuario);

        return ResponseEntity.ok(Map.of("message", "Usuario ascendido a SOPORTE exitosamente"));
    }
}