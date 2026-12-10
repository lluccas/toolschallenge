package br.com.toolschallenge.domain.model;

import br.com.toolschallenge.domain.enums.TipoPagamento;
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
    void deveCriarPagamentoParceladoComDuasParcelas() {
        FormaPagamento forma = new FormaPagamento(
                TipoPagamento.PARCELADO_LOJA,
                2
        );

        assertEquals(TipoPagamento.PARCELADO_LOJA, forma.getTipo());
        assertEquals(2, forma.getParcelas());
    }

    @Test
    void naoDevePermitirPagamentoAvistaComMaisDeUmaParcela() {
        assertThrows(
                RuntimeException.class,
                () -> new FormaPagamento(TipoPagamento.AVISTA, 2)
        );
    }

    @Test
    void naoDevePermitirPagamentoParceladoComUmaParcela() {
        assertThrows(
                RuntimeException.class,
                () -> new FormaPagamento(TipoPagamento.PARCELADO_LOJA, 1)
        );
    }
}
