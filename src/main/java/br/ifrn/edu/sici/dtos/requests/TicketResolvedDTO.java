package br.ifrn.edu.sici.dtos.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TicketResolvedDTO(
        @NotBlank(message = "A solução é obrigatória")
        @Size(max = 300) String solution
) {
}
