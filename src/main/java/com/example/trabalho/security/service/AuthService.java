package com.example.trabalho.security.service;

import com.example.trabalho.security.jwt.JwtService;
import com.example.trabalho.user.api.UserAuthenticationData;
import com.example.trabalho.user.api.UserAuthenticationProvider;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserAuthenticationProvider userAuthenticationProvider;

    /**
     * Autentica o usuário e retorna seu ID numérico junto com o token JWT.
     */
    public AuthResult autenticar(String email, String senha) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                email,
                                senha
                        )
                );

        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        UserAuthenticationData userData =
                userAuthenticationProvider.findByEmail(
                        userDetails.getUsername()
                ).orElseThrow(() ->
                        new IllegalStateException(
                                "Usuário autenticado não foi encontrado."
                        )
                );

        String token = jwtService.generateToken(userDetails);

        return new AuthResult(
                userData.getId(),
                token
        );
    }

    /**
     * Retorna o tempo de validade do token JWT, em milissegundos.
     */
    public long getExpiration() {
        return jwtService.getExpiration();
    }
}