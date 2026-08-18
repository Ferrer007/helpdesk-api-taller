package com.helpdesk.helpdesk_api.service;

import com.helpdesk.helpdesk_api.dto.AuthResponse;
import com.helpdesk.helpdesk_api.dto.LoginRequest;
import com.helpdesk.helpdesk_api.dto.RegisterRequest;
import com.helpdesk.helpdesk_api.exception.UserAlreadyExistsException;
import com.helpdesk.helpdesk_api.model.RefreshToken;
import com.helpdesk.helpdesk_api.model.Rol;
import com.helpdesk.helpdesk_api.model.Usuario;
import com.helpdesk.helpdesk_api.repository.UsuarioRepository;
import com.helpdesk.helpdesk_api.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final AuthenticationManager authenticationManager;

    public void registrar(RegisterRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("El email ya está registrado");
        }

        Usuario usuario = Usuario.builder()
                .nombre(request.getNombre())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .rol(Rol.USUARIO)
                .build();

        usuarioRepository.save(usuario);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        User userDetails = new User(
                usuario.getEmail(),
                usuario.getPassword(),
                List.of());

        String accessToken = jwtService.generateAccessToken(userDetails, usuario.getRol().name());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(usuario);

        return new AuthResponse(accessToken, refreshToken.getToken());
    }

    public AuthResponse refresh(String refreshTokenValue) {
        RefreshToken refreshToken = refreshTokenService.validateRefreshToken(refreshTokenValue);
        Usuario usuario = refreshToken.getUsuario();

        User userDetails = new User(
                usuario.getEmail(),
                usuario.getPassword(),
                List.of());

        String newAccessToken = jwtService.generateAccessToken(userDetails, usuario.getRol().name());

        return new AuthResponse(newAccessToken, refreshToken.getToken());
    }

    public void logout(String refreshTokenValue) {
        refreshTokenService.revokeToken(refreshTokenValue);
    }
}