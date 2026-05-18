package com.portfolio.config;

import com.portfolio.service.integration.PropriedadesApiMembro;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(PropriedadesApiMembro.class)
public class AplicacaoConfig {
}
