package br.ifrn.edu.sici.mappers;

import br.ifrn.edu.sici.dtos.responses.TicketDetailResponseDTO;
import br.ifrn.edu.sici.models.Ticket;
import br.ifrn.edu.sici.dtos.requests.TicketRequestDTO;
import br.ifrn.edu.sici.dtos.responses.TicketResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import br.ifrn.edu.sici.dtos.responses.InteractionResponseDTO;
import java.util.List;

@Mapper(componentModel = "spring")
public interface TicketMapper {
    @Mapping(source = "tech.userId", target = "techId")
    @Mapping(source = "request.userId", target = "requestId")
    @Mapping(source = "category.categoryId", target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    @Mapping(source = "request.name", target = "requestName")
    TicketResponseDTO toResponseDTO(Ticket ticket);

    @Mapping(target = "ticketId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "openDate", ignore = true)
    @Mapping(target = "closeDate", ignore = true)
    @Mapping(target = "solution", ignore = true)
    @Mapping(target = "request", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "tech", ignore = true)
    @Mapping(target = "interactions", ignore = true)
    Ticket toEntity(TicketRequestDTO dto);

    @Mapping(target = "ticketId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "openDate", ignore = true)
    @Mapping(target = "closeDate", ignore = true)
    @Mapping(target = "solution", ignore = true)
    @Mapping(target = "request", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "tech", ignore = true)
    @Mapping(target = "interactions", ignore = true)
    void update(TicketRequestDTO dto, @MappingTarget Ticket ticket);

    @Mapping(source = "tech.userId", target = "techId")
    @Mapping(source = "request.userId", target = "requestId")
    @Mapping(source = "category.categoryId", target = "categoryId")
    @Mapping(source = "interactions", target = "interactions")
    TicketDetailResponseDTO toDetailDTO(Ticket ticket);

    @Mapping(source = "author.userId", target = "authorId")
    InteractionResponseDTO toInteractionResponse(br.ifrn.edu.sici.models.Interaction interaction);

    List<InteractionResponseDTO> toInteractionResponses(List<br.ifrn.edu.sici.models.Interaction> interactions);

}
