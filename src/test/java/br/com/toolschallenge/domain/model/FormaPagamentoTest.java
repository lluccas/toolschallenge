package br.com.toolschallenge.domain.model;

import br.com.toolschallenge.domain.enums.TipoPagamento;
import br.com.toolschallenge.domain.exception.TransacaoInvalidaException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FormaPagamentoTest {

    @Test
    void deveCriarPagamentoAvistaComUmaParcela() {
        FormaPagamento forma = new FormaPagamento(
                TipoPagamento.AVISTA,
                1
        );

        assertEquals(TipoPagamento.AVISTA, forma.getTipo());
        assertEquals(1, forma.getParcelas());
    }

    @Test
    void deveCriarPagamentoParceladoLojaComDuasParcelas() {
        FormaPagamento forma = new FormaPagamento(
                TipoPagamento.PARCELADO_LOJA,
                2
        );

        assertEquals(TipoPagamento.PARCELADO_LOJA, forma.getTipo());
        assertEquals(2, forma.getParcelas());
    }

    @Test
    void deveCriarPagamentoParceladoEmissorComDuasParcelas() {
        FormaPagamento forma = new FormaPagamento(
                TipoPagamento.PARCELADO_EMISSOR,
                2
        );

        assertEquals(TipoPagamento.PARCELADO_EMISSOR, forma.getTipo());
        assertEquals(2, forma.getParcelas());
    }

    @Test
    void naoDevePermitirTipoPagamentoNulo() {
        assertThrows(
                TransacaoInvalidaException.class,
                () -> new FormaPagamento(null, 1)
        );
    }

    @Test
    void naoDevePermitirQuantidadeDeParcelasNula() {
        assertThrows(
                TransacaoInvalidaException.class,
                () -> new FormaPagamento(TipoPagamento.AVISTA, null)
        );
    }

    @Test
    void naoDevePermitirQuantidadeDeParcelasZero() {
        assertThrows(
                TransacaoInvalidaException.class,
                () -> new FormaPagamento(TipoPagamento.AVISTA, 0)
        );
    }

    @Test
    void naoDevePermitirPagamentoAvistaComMaisDeUmaParcela() {
        assertThrows(
                TransacaoInvalidaException.class,
                () -> new FormaPagamento(TipoPagamento.AVISTA, 2)
        );
    }

    @Test
    void naoDevePermitirPagamentoParceladoComUmaParcela() {
        assertThrows(
                TransacaoInvalidaException.class,
                () -> new FormaPagamento(TipoPagamento.PARCELADO_LOJA, 1)
        );
    }

    @Test
    void naoDevePermitirQuantidadeDeParcelasNegativa() {
        assertThrows(
                TransacaoInvalidaException.class,
                () -> new FormaPagamento(TipoPagamento.PARCELADO_LOJA, -1)
        );
    }
}