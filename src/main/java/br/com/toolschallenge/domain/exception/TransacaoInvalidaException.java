package br.com.toolschallenge.domain.exception;

public class TransacaoInvalidaException extends RuntimeException {

    public TransacaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
