package com.helpdesk.helpdesk_api.service;

import com.helpdesk.helpdesk_api.exception.InvalidRefreshTokenException;
import com.helpdesk.helpdesk_api.model.RefreshToken;
import com.helpdesk.helpdesk_api.model.Usuario;
import com.helpdesk.helpdesk_api.repository.RefreshTokenRepository;
import com.helpdesk.helpdesk_api.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;

    @Value("${app.jwt.refresh-expiration-ms}")
    private long refreshExpirationMs;

    public RefreshToken createRefreshToken(Usuario usuario) {
        RefreshToken refreshToken = RefreshToken.builder()
                .token(jwtService.generateRefreshTokenValue())
                .usuario(usuario)
                .expiraEn(LocalDateTime.now().plusSeconds(refreshExpirationMs / 1000))
                .revocado(false)
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken validateRefreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new InvalidRefreshTokenException("Refresh token inválido"));

        if (refreshToken.getRevocado()) {
            throw new InvalidRefreshTokenException("Refresh token revocado");
        }

        if (refreshToken.getExpiraEn().isBefore(LocalDateTime.now())) {
            throw new InvalidRefreshTokenException("Refresh token expirado");
        }

        return refreshToken;
    }

    public void revokeToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new InvalidRefreshTokenException("Refresh token inválido"));
        refreshToken.setRevocado(true);
        refreshTokenRepository.save(refreshToken);
    }
}
