package br.ifrn.edu.sici.mappers;

import br.ifrn.edu.sici.dtos.requests.InteractionRequestDTO;
import br.ifrn.edu.sici.dtos.responses.InteractionResponseDTO;
import br.ifrn.edu.sici.models.Interaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InteractionMapper {
    @Mapping(target = "interactionId", ignore = true)
    @Mapping(target = "dateTime", ignore = true)
    @Mapping(target = "ticket", ignore = true)
    @Mapping(target = "author", ignore = true)
    Interaction toEntity(InteractionRequestDTO request);

    @Mapping(source = "author.userId", target = "authorId")
    InteractionResponseDTO toResponse(Interaction interaction);
}
