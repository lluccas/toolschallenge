package br.com.toolschallenge.domain.model;

public class Transacao {

    private String cartao;
    private String id;
    private Descricao descricao;
    private FormaPagamento formaPagamento;

    public Transacao(
            String cartao,
            String id,
            Descricao descricao,
            FormaPagamento formaPagamento) {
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
