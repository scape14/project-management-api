package com.portfolio.service.integration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "api-membro")
public record PropriedadesApiMembro(String urlBase) {
}
