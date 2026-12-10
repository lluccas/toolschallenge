package br.com.toolschallenge.domain.model;

import br.com.toolschallenge.domain.exception.TransacaoInvalidaException;

public class Transacao {

    private final String cartao;
    private final String id;
    private final Descricao descricao;
    private final FormaPagamento formaPagamento;

    public Transacao(
            String cartao,
            String id,
            Descricao descricao,
            FormaPagamento formaPagamento) {

        if (cartao == null || cartao.isBlank()) {
            throw new TransacaoInvalidaException(
                    "O cartão é obrigatório."
            );
        }

        if (id == null || id.isBlank()) {
            throw new TransacaoInvalidaException(
                    "O ID da transação é obrigatório."
            );
        }

        if (descricao == null) {
            throw new TransacaoInvalidaException(
                    "A descrição da transação é obrigatória."
            );
        }

        if (formaPagamento == null) {
            throw new TransacaoInvalidaException(
                    "A forma de pagamento é obrigatória."
            );
        }

        this.cartao = cartao;
        this.id = id;
        this.descricao = descricao;
        this.formaPagamento = formaPagamento;
    }

    public String getCartao() {
        return cartao;
    }

    public String getId() {
        return id;
    }

    public Descricao getDescricao() {
        return descricao;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }
}