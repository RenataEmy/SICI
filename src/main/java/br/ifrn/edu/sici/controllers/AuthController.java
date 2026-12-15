package br.ifrn.edu.sici.controllers;

import br.ifrn.edu.sici.dtos.requests.LoginRequestDTO;
import br.ifrn.edu.sici.dtos.requests.RegisterRequestDTO;
import br.ifrn.edu.sici.dtos.responses.TokenResponseDTO;
import br.ifrn.edu.sici.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/registrar")
    public ResponseEntity<Void> register(@RequestBody @Valid RegisterRequestDTO data) {
        authService.register(data);
        return ResponseEntity.status(201).build();
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(@RequestBody @Valid LoginRequestDTO data) {
        return ResponseEntity.ok(authService.login(data));
    }
}
