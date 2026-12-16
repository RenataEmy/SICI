package br.ifrn.edu.sici.controllers;

import br.ifrn.edu.sici.dtos.requests.InteractionRequestDTO;
import br.ifrn.edu.sici.dtos.requests.TicketRequestDTO;
import br.ifrn.edu.sici.dtos.requests.TicketResolvedDTO;
import br.ifrn.edu.sici.dtos.responses.InteractionResponseDTO;
import br.ifrn.edu.sici.dtos.responses.TicketDetailResponseDTO;
import br.ifrn.edu.sici.dtos.responses.TicketResponseDTO;
import br.ifrn.edu.sici.filters.TicketFilter;
import br.ifrn.edu.sici.services.TicketService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import br.ifrn.edu.sici.models.User;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/chamados")
@SecurityRequirement(name = "bearerAuth")
public class TicketController {
    private final TicketService ticketService;

    public TicketController(TicketService ticketService){
        this.ticketService = ticketService;
    }

    @PostMapping
    @PreAuthorize("hasRole('SOLICITANTE')")
    public ResponseEntity<TicketResponseDTO> create(@RequestBody @Valid TicketRequestDTO requestDto, @AuthenticationPrincipal User principal) {
        TicketResponseDTO responseDto = ticketService.create(requestDto, principal.getUserId());

        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDto.ticketId())
                .toUri();

        return ResponseEntity.created(uri).body(responseDto);
    }

    @GetMapping
    public ResponseEntity<Page<TicketResponseDTO>> list(
            @ModelAttribute TicketFilter filter,
            Pageable pageable, @AuthenticationPrincipal User principal) {

        Page<TicketResponseDTO> page = ticketService.listFor(principal, filter, pageable);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketDetailResponseDTO> getId(@PathVariable Long id, @AuthenticationPrincipal User principal) {
        TicketDetailResponseDTO responseDto = ticketService.getFor(id, principal);
        return ResponseEntity.ok(responseDto);
    }

    @PatchMapping("/{id}/assumir")
    @PreAuthorize("hasRole('TECNICO')")
    public ResponseEntity<TicketResponseDTO> take(
            @PathVariable Long id,
            @AuthenticationPrincipal User principal
    ){
        TicketResponseDTO responseDTO = ticketService.take(id, principal.getUserId());

        return ResponseEntity.ok(responseDTO);
    }

    @PatchMapping("/{id}/resolver")
    @PreAuthorize("hasRole('TECNICO')")
    public ResponseEntity<TicketResponseDTO> resolve(
            @PathVariable Long id,
            @RequestBody @Valid TicketResolvedDTO requestDto, @AuthenticationPrincipal User principal) {

        TicketResponseDTO responseDto = ticketService.resolve(id, requestDto, principal.getUserId());
        return ResponseEntity.ok(responseDto);
    }

    @PatchMapping("/{id}/cancelar")
    @PreAuthorize("hasRole('SOLICITANTE')")
    public ResponseEntity<String> cancel(
            @PathVariable Long id,
            @AuthenticationPrincipal User principal
    ) {
        String message = ticketService.cancel(id, principal.getUserId());
        return ResponseEntity.ok(message);
    }

    @PostMapping("/{id}/interacoes")
    @PreAuthorize("hasAnyRole('SOLICITANTE', 'TECNICO')")
    public ResponseEntity<InteractionResponseDTO> interaction(
            @PathVariable Long id,
            @RequestBody @Valid InteractionRequestDTO requestDTO, @AuthenticationPrincipal User principal
            ){

        InteractionResponseDTO responseDTO = ticketService.interactions(id, requestDTO, principal.getUserId());

        URI uri = ServletUriComponentsBuilder.fromCurrentRequest().build().toUri();
        return ResponseEntity.created(uri).body(responseDTO);
    }

}
