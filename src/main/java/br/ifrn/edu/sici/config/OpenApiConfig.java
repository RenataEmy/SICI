package br.ifrn.edu.sici.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Pageable;

@Configuration
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
@OpenAPIDefinition(info = @Info(
        title = "SICI API",
        version = "1.0.0",
        description = "API do Sistema Integrado de Chamados Institucionais. Autentique em /auth/login e envie o token no cabeçalho Authorization: Bearer <token>. A identidade do usuário é obtida do token."
))
public class OpenApiConfig {
    static {
        SpringDocUtils.getConfig().replaceParameterObjectWithClass(Pageable.class, org.springdoc.core.converters.models.Pageable.class);
    }
}
