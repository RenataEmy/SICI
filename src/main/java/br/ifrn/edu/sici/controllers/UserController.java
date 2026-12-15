package br.ifrn.edu.sici.controllers;

import br.ifrn.edu.sici.dtos.requests.UserRequestDTO;
import br.ifrn.edu.sici.dtos.responses.UserResponseDTO;
import br.ifrn.edu.sici.filters.UserFilter;
import br.ifrn.edu.sici.enums.Status;
import br.ifrn.edu.sici.dtos.responses.TicketResponseDTO;
import br.ifrn.edu.sici.services.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import br.ifrn.edu.sici.models.User;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/usuarios")
public class UserController {

    private final UserService userService;

    //GET (lista), GET /usuarios nome, tipo, setorId
    public UserController(
            UserService userService
    ){
        this.userService = userService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<UserResponseDTO> create(@RequestBody @Valid UserRequestDTO requestDTO){
        UserResponseDTO responseDTO = userService.create(requestDTO);

        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDTO.userId())
                .toUri();

        return ResponseEntity.created(uri).body(responseDTO);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<UserResponseDTO> getId(@PathVariable Long id){
        UserResponseDTO responseDTO = userService.get(id);

        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/{id}/chamados")
    public ResponseEntity<Page<TicketResponseDTO>> tickets(
            @PathVariable Long id,
            @RequestParam(required = false) Status status,
            Pageable pageable, @AuthenticationPrincipal User principal) {
        if (principal.getType() == br.ifrn.edu.sici.enums.UserType.SOLICITANTE && !principal.getUserId().equals(id))
            throw new AccessDeniedException("Acesso não permitido aos chamados de outro solicitante");
        if (principal.getType() == br.ifrn.edu.sici.enums.UserType.TECNICO && !principal.getUserId().equals(id))
            throw new AccessDeniedException("Acesso não permitido aos chamados de outro usuário");
        return ResponseEntity.ok(userService.tickets(id, status, pageable));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Page<UserResponseDTO>> findWithFilters(
            @ModelAttribute UserFilter userFilter,
            Pageable pageable) {

        Page<UserResponseDTO> usersPage = userService.findWithFilters(userFilter, pageable);

        return ResponseEntity.ok(usersPage);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<UserResponseDTO> change(
            @PathVariable Long id,
            @RequestBody @Valid UserRequestDTO requestDTO
    ){
        UserResponseDTO responseDTO = userService.change(id, requestDTO);

        return ResponseEntity.ok(responseDTO);
    }

    @PatchMapping("/{id}/desativar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<UserResponseDTO> deactivateTechnician(@PathVariable Long id) {
        return ResponseEntity.ok(userService.deactivateTechnician(id));
    }


}
