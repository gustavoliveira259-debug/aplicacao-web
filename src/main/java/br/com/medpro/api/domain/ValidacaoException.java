package br.com.medpro.api.domain;

/**
 * Lancada quando uma regra de negocio e violada.
 * O TratadorDeErros converte essa excecao em 400 Bad Request
 * com o corpo {"mensagem": "..."}.
 */
public class ValidacaoException extends RuntimeException {

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }

}
