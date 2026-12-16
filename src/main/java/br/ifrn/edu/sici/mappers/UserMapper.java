package br.ifrn.edu.sici.mappers;


import br.ifrn.edu.sici.dtos.requests.UserRequestDTO;
import br.ifrn.edu.sici.dtos.requests.UserCreateRequestDTO;
import br.ifrn.edu.sici.dtos.responses.UserResponseDTO;
import br.ifrn.edu.sici.models.User;
import br.ifrn.edu.sici.models.Ticket;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "sector", ignore = true)
    @Mapping(target = "tickets", ignore = true)
    @Mapping(target = "type", expression = "java(data.type() != null ? br.ifrn.edu.sici.enums.UserType.valueOf(data.type().trim().toUpperCase(java.util.Locale.ROOT)) : null)")
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "active", constant = "true")
    @Mapping(target = "authorities", ignore = true)
    User toEntity(UserCreateRequestDTO data);

    @Mapping(target = "sector", ignore = true)
    @Mapping(target = "tickets", ignore = true)
    @Mapping(target = "type", expression = "java(data.type() != null ? br.ifrn.edu.sici.enums.UserType.valueOf(data.type().toUpperCase()) : null)")
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "active", constant = "true")
    @Mapping(target = "authorities", ignore = true)
    User toEntity(UserRequestDTO data);

    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "tickets", ignore = true)
    @Mapping(target = "type", ignore = true)
    @Mapping(target = "sector", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    void updateAdministrativeFields(UserRequestDTO data, @MappingTarget User user);

    @Mapping(source = "sector.sectorId", target = "sectorId")
    @Mapping(source = "tickets", target = "ticketsId", qualifiedByName = "ticketIds")
    UserResponseDTO toResponse(User user);

    @Named("ticketIds")
    default List<Long> ticketIds(List<Ticket> tickets) {
        return tickets == null ? List.of() : tickets.stream().map(Ticket::getTicketId).toList();
    }
}
