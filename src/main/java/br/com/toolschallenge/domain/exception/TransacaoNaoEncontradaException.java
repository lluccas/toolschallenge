package br.com.toolschallenge.domain.exception;

public class TransacaoNaoEncontradaException extends RuntimeException {

    public TransacaoNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}
