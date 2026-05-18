package com.portfolio.service.integration;

import com.portfolio.exception.NotFoundException;
import com.portfolio.model.dto.integration.MembroExternoDto;

import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
public class ClienteApiMembro {

    private final RestTemplate restTemplate;
    private final String urlBase;

    public ClienteApiMembro(RestTemplate restTemplate, PropriedadesApiMembro propriedades) {
        this.restTemplate = restTemplate;
        this.urlBase = propriedades.urlBase();
    }

    public MembroExternoDto buscarPorId(Long id) {
        try {
            return restTemplate.getForObject(urlBase + "/{id}", MembroExternoDto.class, id);
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotFoundException("Membro nao encontrado: " + id);
        }
    }
}
