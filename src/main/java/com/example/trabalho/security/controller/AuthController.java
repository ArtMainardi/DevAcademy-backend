package com.example.trabalho.security.controller;

import com.example.trabalho.security.dto.AuthResponseDTO;
import com.example.trabalho.security.dto.LoginRequestDTO;
import com.example.trabalho.security.service.AuthResult;
import com.example.trabalho.security.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO request) {

        AuthResult authResult = authService.autenticar(
                request.getEmail(),
                request.getSenha()
        );

        AuthResponseDTO response = new AuthResponseDTO(
                authResult.userId(),
                "Autenticação realizada com sucesso!",
                authResult.token(),
                "Bearer",
                authService.getExpiration()
        );

        return ResponseEntity.ok(response);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> handleAuthenticationException(
            AuthenticationException exception) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "Email ou senha inválidos."
        );

        problem.setTitle("Falha na autenticação");

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(problem);
    }
}