package br.com.toolschallenge.domain.model;

import br.com.toolschallenge.domain.enums.StatusTransacao;
import br.com.toolschallenge.domain.exception.TransacaoInvalidaException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Descricao {

    private BigDecimal valor;
    private LocalDateTime dataHora;
    private String estabelecimento;
    private String nsu;
    private String codigoAutorizacao;
    private StatusTransacao status;

    public Descricao(
            BigDecimal valor,
            LocalDateTime dataHora,
            String estabelecimento) {

        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new TransacaoInvalidaException(
                    "O valor da transação deve ser maior que zero."
            );
        }

        if (dataHora == null) {
            throw new TransacaoInvalidaException(
                    "A data e hora da transação são obrigatórias."
            );
        }

        if (estabelecimento == null || estabelecimento.isBlank()) {
            throw new TransacaoInvalidaException(
                    "O estabelecimento é obrigatório."
            );
        }

        this.valor = valor;
        this.dataHora = dataHora;
        this.estabelecimento = estabelecimento;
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

    public void registrarAutorizacao(String nsu, String codigoAutorizacao) {

        if (nsu == null || nsu.isBlank()) {
            throw new TransacaoInvalidaException(
                    "O NSU da autorização é obrigatório."
            );
        }

        if (codigoAutorizacao == null || codigoAutorizacao.isBlank()) {
            throw new TransacaoInvalidaException(
                    "O código de autorização é obrigatório."
            );
        }

        this.nsu = nsu;
        this.codigoAutorizacao = codigoAutorizacao;
        this.status = StatusTransacao.AUTORIZADO;
    }

    public void negar() {
        this.status = StatusTransacao.NEGADO;
    }

    public void cancelar() {
        if (status != StatusTransacao.AUTORIZADO) {
            throw new TransacaoInvalidaException(
                    "Somente transações autorizadas podem ser estornadas."
            );
        }

        this.status = StatusTransacao.CANCELADO;
    }

    public void restaurarEstado(
            StatusTransacao status,
            String nsu,
            String codigoAutorizacao) {

        if (status == null) {
            throw new TransacaoInvalidaException(
                    "O status da transação é obrigatório."
            );
        }

        this.nsu = nsu;
        this.codigoAutorizacao = codigoAutorizacao;
        this.status = status;
    }
}