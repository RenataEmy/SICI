package br.ifrn.edu.sici.mappers;

import br.ifrn.edu.sici.dtos.requests.RegisterRequestDTO;
import br.ifrn.edu.sici.dtos.responses.TokenResponseDTO;
import br.ifrn.edu.sici.models.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AuthMapper {
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "type", constant = "SOLICITANTE")
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "active", constant = "true")
    @Mapping(target = "sector", ignore = true)
    @Mapping(target = "tickets", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    User toUser(RegisterRequestDTO request);

    default TokenResponseDTO toTokenResponse(String token, long expiresIn) {
        return new TokenResponseDTO(token, "Bearer", expiresIn);
    }
}
