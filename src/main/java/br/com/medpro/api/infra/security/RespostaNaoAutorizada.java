package br.com.medpro.api.infra.security;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import jakarta.servlet.http.HttpServletResponse;

/**
 * Escreve respostas 401 em JSON. Necessario porque o filtro de seguranca e o
 * entry point do Spring Security rodam antes do DispatcherServlet e, portanto,
 * fora do alcance do TratadorDeErros.
 */
final class RespostaNaoAutorizada {

    private RespostaNaoAutorizada() {
    }

    static void escrever(HttpServletResponse response, String mensagem) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"mensagem\":\"" + mensagem + "\"}");
    }

}
