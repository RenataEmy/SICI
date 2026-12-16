package br.ifrn.edu.sici.controllers;

import br.ifrn.edu.sici.dtos.requests.LoginRequestDTO;
import br.ifrn.edu.sici.dtos.requests.RegisterRequestDTO;
import br.ifrn.edu.sici.dtos.responses.TokenResponseDTO;
import br.ifrn.edu.sici.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação", description = "Cadastro de solicitantes e obtenção de token JWT")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/registrar")
    @Operation(summary = "Registrar solicitante", description = "Cria uma conta pública com perfil SOLICITANTE. O registro não aceita perfil informado pelo cliente.")
    public ResponseEntity<Void> register(@RequestBody @Valid RegisterRequestDTO data) {
        authService.register(data);
        return ResponseEntity.status(201).build();
    }

    @PostMapping("/login")
    @Operation(summary = "Autenticar e obter token JWT", description = "Valida e-mail e senha e retorna um token Bearer para as rotas protegidas.")
    public ResponseEntity<TokenResponseDTO> login(@RequestBody @Valid LoginRequestDTO data) {
        return ResponseEntity.ok(authService.login(data));
    }
}
