package br.com.toolschallenge.adapters.out.legacy;

import br.com.toolschallenge.domain.enums.StatusTransacao;
import br.com.toolschallenge.domain.enums.TipoPagamento;
import br.com.toolschallenge.domain.exception.TransacaoInvalidaException;
import br.com.toolschallenge.domain.model.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class LegacyPaymentAdapterTest {

    @Test
    void deveAutorizarTransacaoEGerarCodigos() {
        LegacyPaymentAdapter adapter = new LegacyPaymentAdapter();

        Descricao descricao = new Descricao(
                new BigDecimal("100.00"),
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

        Transacao resultado = adapter.autorizar(transacao);

        assertEquals(
                StatusTransacao.AUTORIZADO,
                resultado.getDescricao().getStatus()
        );

        assertNotNull(resultado.getDescricao().getNsu());
        assertNotNull(resultado.getDescricao().getCodigoAutorizacao());

        assertEquals(12, resultado.getDescricao().getNsu().length());
        assertEquals(6, resultado.getDescricao().getCodigoAutorizacao().length());
    }


    @Test
    void naoDeveAutorizarTransacaoNula() {
        LegacyPaymentAdapter adapter = new LegacyPaymentAdapter();

        assertThrows(
                TransacaoInvalidaException.class,
                () -> adapter.autorizar(null)
        );
    }

}
