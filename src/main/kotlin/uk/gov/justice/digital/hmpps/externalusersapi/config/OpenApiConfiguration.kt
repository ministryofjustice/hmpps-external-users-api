package uk.gov.justice.digital.hmpps.externalusersapi.config

import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import io.swagger.v3.oas.models.servers.Server
import org.springframework.boot.info.BuildProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

const val SECURITY_SCHEME_NAME = "MAINTAIN_ACCESS_ROLES"

@Configuration
class OpenApiConfiguration(buildProperties: BuildProperties) {
  private val version: String = buildProperties.version!!

  @Bean
  fun customOpenAPI(): OpenAPI = OpenAPI()
    .servers(
      listOf(
        Server().url("https://external-users-api.hmpps.service.justice.gov.uk").description("Prod"),
        Server().url("https://external-users-api-preprod.hmpps.service.justice.gov.uk").description("PreProd"),
        Server().url("https://external-users-api-dev.hmpps.service.justice.gov.uk").description("Development"),
        Server().url("http://localhost:8080").description("Local"),
      ),
    )
    .info(
      Info().title("External Users")
        .version(version)
        .description("External Users Facility")
        .contact(Contact().name("HMPPS Digital Studio").email("feedback@digital.justice.gov.uk")),
    )
    .components(
      Components().addSecuritySchemes(
        SECURITY_SCHEME_NAME,
        SecurityScheme()
          .type(SecurityScheme.Type.HTTP)
          .description("A HMPPS Auth access token (JWT). The ROLE_ authority required, e.g. ROLE_MAINTAIN_ACCESS_ROLES, ROLE_MAINTAIN_OAUTH_USERS or ROLE_AUTH_GROUP_MANAGER, is stated on each endpoint.")
          .scheme("bearer")
          .bearerFormat("JWT")
          .`in`(SecurityScheme.In.HEADER)
          .name("Authorization"),
      ),
    )
    .addSecurityItem(SecurityRequirement().addList(SECURITY_SCHEME_NAME, listOf("read")))
}
