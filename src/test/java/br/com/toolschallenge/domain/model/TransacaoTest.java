package br.com.toolschallenge.domain.model;

import br.com.toolschallenge.domain.enums.TipoPagamento;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TransacaoTest {

    @Test
    void deveCriarTransacaoComDadosValidos() {
        Descricao descricao = new Descricao(
                new BigDecimal("250.00"),
                LocalDateTime.now(),
                "Loja Teste"
        );

        FormaPagamento formaPagamento = new FormaPagamento(
                TipoPagamento.AVISTA,
                1
        );

        Transacao transacao = new Transacao(
                "**** **** **** 1234",
                "TRANS-001",
                descricao,
                formaPagamento
        );

        assertEquals("**** **** **** 1234", transacao.getCartao());
        assertEquals("TRANS-001", transacao.getId());
        assertEquals(descricao, transacao.getDescricao());
        assertEquals(formaPagamento, transacao.getFormaPagamento());
    }
}
