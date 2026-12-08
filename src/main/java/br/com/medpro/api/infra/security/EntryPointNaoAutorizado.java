package br.com.medpro.api.infra.security;

import java.io.IOException;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Requisicao sem token (ou com token que nao autenticou ninguem) recebe
 * 401 Unauthorized, e nao o 403 que o Spring Security devolveria por padrao.
 */
@Component
public class EntryPointNaoAutorizado implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        RespostaNaoAutorizada.escrever(response, "Token JWT ausente ou invalido");
    }

}
