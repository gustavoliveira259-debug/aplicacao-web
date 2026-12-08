package br.com.medpro.api.infra.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import br.com.medpro.api.domain.ValidacaoException;
import jakarta.persistence.EntityNotFoundException;

/**
 * Centraliza as respostas de erro da API, sem expor stack trace.
 *
 * - id inexistente ............ 404 Not Found
 * - validacao de campo ........ 400 Bad Request com a lista de campos e mensagens
 * - regra de negocio .......... 400 Bad Request com {"mensagem": "..."}
 * - falha de autenticacao ..... 401 Unauthorized
 */
@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<MensagemErro> tratarErro404(EntityNotFoundException excecao) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new MensagemErro(excecao.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> tratarErro400(MethodArgumentNotValidException excecao) {
        var erros = excecao.getFieldErrors().stream().map(ErroDeValidacao::new).toList();
        return ResponseEntity.badRequest().body(erros);
    }

    @ExceptionHandler(ValidacaoException.class)
    public ResponseEntity<MensagemErro> tratarErroRegraDeNegocio(ValidacaoException excecao) {
        return ResponseEntity.badRequest().body(new MensagemErro(excecao.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<MensagemErro> tratarErroCorpoInvalido(HttpMessageNotReadableException excecao) {
        return ResponseEntity.badRequest()
                .body(new MensagemErro("Corpo da requisicao invalido. Verifique os campos e os valores enviados."));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<MensagemErro> tratarErroCredenciaisInvalidas() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MensagemErro("Login ou senha invalidos"));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<MensagemErro> tratarErroAutenticacao() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new MensagemErro("Falha na autenticacao"));
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<MensagemErro> tratarErroAcessoNegado() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new MensagemErro("Acesso negado"));
    }

    public record MensagemErro(String mensagem) {
    }

    private record ErroDeValidacao(String campo, String mensagem) {

        ErroDeValidacao(org.springframework.validation.FieldError erro) {
            this(erro.getField(), erro.getDefaultMessage());
        }

    }

}
