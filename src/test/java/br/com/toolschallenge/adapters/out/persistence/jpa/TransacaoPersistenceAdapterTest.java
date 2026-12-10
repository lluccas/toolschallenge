
package br.com.toolschallenge.adapters.out.persistence.jpa;

import br.com.toolschallenge.domain.enums.StatusTransacao;
import br.com.toolschallenge.domain.enums.TipoPagamento;
import br.com.toolschallenge.domain.exception.TransacaoInvalidaException;
import br.com.toolschallenge.domain.model.Descricao;
import br.com.toolschallenge.domain.model.FormaPagamento;
import br.com.toolschallenge.domain.model.Transacao;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class TransacaoPersistenceAdapterTest {

    @Autowired
    private TransacaoJpaRepository repository;

    @Test
    void deveSalvarEBuscarTransacao() {
        TransacaoPersistenceAdapter adapter =
                new TransacaoPersistenceAdapter(repository);

        Transacao transacao = criarTransacao();

        Transacao salva = adapter.salvar(transacao);

        assertNotNull(salva);
        assertEquals("TRANS-001", salva.getId());

        Optional<Transacao> encontrada =
                adapter.buscarPorId("TRANS-001");

        assertTrue(encontrada.isPresent());

        Transacao resultado = encontrada.get();

        assertEquals("TRANS-001", resultado.getId());
        assertEquals("**** **** **** 1234", resultado.getCartao());

        assertEquals(
                new BigDecimal("100.00"),
                resultado.getDescricao().getValor()
        );

        assertEquals(
                "Loja Teste",
                resultado.getDescricao().getEstabelecimento()
        );

        assertEquals(
                transacao.getDescricao().getDataHora(),
                resultado.getDescricao().getDataHora()
        );

        assertEquals(
                StatusTransacao.AUTORIZADO,
                resultado.getDescricao().getStatus()
        );

        assertEquals(
                "NSU123456789",
                resultado.getDescricao().getNsu()
        );

        assertEquals(
                "AUT123",
                resultado.getDescricao().getCodigoAutorizacao()
        );

        assertEquals(
                TipoPagamento.AVISTA,
                resultado.getFormaPagamento().getTipo()
        );

        assertEquals(
                1,
                resultado.getFormaPagamento().getParcelas()
        );
    }

    @Test
    void deveListarTodasAsTransacoes() {
        TransacaoPersistenceAdapter adapter =
                new TransacaoPersistenceAdapter(repository);

        adapter.salvar(criarTransacao());

        assertEquals(1, adapter.buscarTodas().size());
    }

    @Test
    void naoDeveSalvarTransacaoNula() {
        TransacaoPersistenceAdapter adapter =
                new TransacaoPersistenceAdapter(repository);

        assertThrows(
                TransacaoInvalidaException.class,
                () -> adapter.salvar(null)
        );
    }

    private Transacao criarTransacao() {
        Descricao descricao = new Descricao(
                new BigDecimal("100.00"),
                LocalDateTime.now(),
                "Loja Teste"
        );

        descricao.registrarAutorizacao(
                "NSU123456789",
                "AUT123"
        );

        FormaPagamento formaPagamento = new FormaPagamento(
                TipoPagamento.AVISTA,
                1
        );

        return new Transacao(
                "**** **** **** 1234",
                "TRANS-001",
                descricao,
                formaPagamento
        );
    }
}
