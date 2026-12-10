
package br.com.toolschallenge.adapters.out.persistence.jpa;

import br.com.toolschallenge.domain.enums.StatusTransacao;
import br.com.toolschallenge.domain.enums.TipoPagamento;
import br.com.toolschallenge.domain.model.Descricao;
import br.com.toolschallenge.domain.model.FormaPagamento;
import br.com.toolschallenge.domain.model.Transacao;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transacoes")
public class TransacaoJpaEntity {

    @Id
    @Column(nullable = false, unique = true, length = 100)
    private String id;

    @Column(nullable = false, length = 19)
    private String cartao;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    @Column(nullable = false, length = 150)
    private String estabelecimento;

    @Column(length = 12)
    private String nsu;

    @Column(length = 6)
    private String codigoAutorizacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusTransacao status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoPagamento tipo;

    @Column(nullable = false)
    private Integer parcelas;

    /**
     * Construtor utilizado pelo JPA.
     */
    protected TransacaoJpaEntity() {
    }

    /**
     * Converte uma transação do domínio para uma entidade JPA.
     */
    public TransacaoJpaEntity(Transacao transacao) {

        this.id = transacao.getId();
        this.cartao = transacao.getCartao();
        this.valor = transacao.getDescricao().getValor();
        this.dataHora = transacao.getDescricao().getDataHora();
        this.estabelecimento = transacao.getDescricao().getEstabelecimento();
        this.nsu = transacao.getDescricao().getNsu();
        this.codigoAutorizacao = transacao.getDescricao().getCodigoAutorizacao();
        this.status = transacao.getDescricao().getStatus();
        this.tipo = transacao.getFormaPagamento().getTipo();
        this.parcelas = transacao.getFormaPagamento().getParcelas();
    }

    /**
     * Reconstrói uma transação do domínio a partir da entidade persistida.
     */
    public Transacao toDomain() {

        Descricao descricao = new Descricao(
                valor,
                dataHora,
                estabelecimento
        );

        descricao.restaurarEstado(
                status,
                nsu,
                codigoAutorizacao
        );

        FormaPagamento formaPagamento = new FormaPagamento(
                tipo,
                parcelas
        );

        return new Transacao(
                cartao,
                id,
                descricao,
                formaPagamento
        );
    }

    public String getId() {
        return id;
    }

    public String getCartao() {
        return cartao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public String getEstabelecimento() {
        return estabelecimento;
    }

    public String getNsu() {
        return nsu;
    }

    public String getCodigoAutorizacao() {
        return codigoAutorizacao;
    }

    public StatusTransacao getStatus() {
        return status;
    }

    public TipoPagamento getTipo() {
        return tipo;
    }

    public Integer getParcelas() {
        return parcelas;
    }
}
