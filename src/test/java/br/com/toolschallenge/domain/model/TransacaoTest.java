package br.com.toolschallenge.domain.model;

import br.com.toolschallenge.domain.enums.TipoPagamento;
import br.com.toolschallenge.domain.exception.TransacaoInvalidaException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TransacaoTest {

    private Descricao criarDescricao() {
        return new Descricao(
                new BigDecimal("250.00"),
                LocalDateTime.now(),
                "Loja Teste"
        );
    }

    private FormaPagamento criarFormaPagamento() {
        return new FormaPagamento(
                TipoPagamento.AVISTA,
                1
        );
    }

    @Test
    void deveCriarTransacaoComDadosValidos() {
        Descricao descricao = criarDescricao();
        FormaPagamento formaPagamento = criarFormaPagamento();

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

    @Test
    void naoDeveCriarTransacaoComCartaoNulo() {
        assertThrows(
                TransacaoInvalidaException.class,
                () -> new Transacao(null, "TRANS-001",
                        criarDescricao(), criarFormaPagamento())
        );
    }

    @Test
    void naoDeveCriarTransacaoComCartaoEmBranco() {
        assertThrows(
                TransacaoInvalidaException.class,
                () -> new Transacao(" ", "TRANS-001",
                        criarDescricao(), criarFormaPagamento())
        );
    }

    @Test
    void naoDeveCriarTransacaoComIdNulo() {
        assertThrows(
                TransacaoInvalidaException.class,
                () -> new Transacao("**** **** **** 1234", null,
                        criarDescricao(), criarFormaPagamento())
        );
    }

    @Test
    void naoDeveCriarTransacaoComIdEmBranco() {
        assertThrows(
                TransacaoInvalidaException.class,
                () -> new Transacao("**** **** **** 1234", " ",
                        criarDescricao(), criarFormaPagamento())
        );
    }

    @Test
    void naoDeveCriarTransacaoComDescricaoNula() {
        assertThrows(
                TransacaoInvalidaException.class,
                () -> new Transacao("**** **** **** 1234", "TRANS-001",
                        null, criarFormaPagamento())
        );
    }

    @Test
    void naoDeveCriarTransacaoComFormaPagamentoNula() {
        assertThrows(
                TransacaoInvalidaException.class,
                () -> new Transacao("**** **** **** 1234", "TRANS-001",
                        criarDescricao(), null)
        );
    }
}