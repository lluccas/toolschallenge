package br.com.toolschallenge.application.service;

import br.com.toolschallenge.application.port.out.TransacaoRepositoryPort;
import br.com.toolschallenge.domain.enums.TipoPagamento;
import br.com.toolschallenge.domain.exception.TransacaoInvalidaException;
import br.com.toolschallenge.domain.exception.TransacaoNaoEncontradaException;
import br.com.toolschallenge.domain.model.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConsultarTransacaoServiceTest {

    @Mock
    private TransacaoRepositoryPort transacaoRepository;

    private ConsultarTransacaoService service;

    @BeforeEach
    void setUp() {
        service = new ConsultarTransacaoService(transacaoRepository);
    }

    @Test
    void deveConsultarTodasAsTransacoes() {
        Transacao transacao = criarTransacao();

        when(transacaoRepository.buscarTodas())
                .thenReturn(List.of(transacao));

        List<Transacao> resultado = service.consultarTodas();

        assertEquals(1, resultado.size());
        assertEquals("TRANS-001", resultado.get(0).getId());

        verify(transacaoRepository).buscarTodas();
    }

    @Test
    void deveConsultarTransacaoPorId() {
        Transacao transacao = criarTransacao();

        when(transacaoRepository.buscarPorId("TRANS-001"))
                .thenReturn(Optional.of(transacao));

        Transacao resultado = service.consultarPorId("TRANS-001");

        assertEquals("TRANS-001", resultado.getId());

        verify(transacaoRepository).buscarPorId("TRANS-001");
    }

    @Test
    void deveLancarExcecaoQuandoTransacaoNaoExistir() {
        when(transacaoRepository.buscarPorId("INEXISTENTE"))
                .thenReturn(Optional.empty());

        assertThrows(
                TransacaoNaoEncontradaException.class,
                () -> service.consultarPorId("INEXISTENTE")
        );
    }

    private Transacao criarTransacao() {
        Descricao descricao = new Descricao(
                new BigDecimal("100.00"),
                LocalDateTime.now(),
                "Loja Teste"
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

    @Test
    void naoDeveConsultarTransacaoComIdNulo() {
        assertThrows(
                TransacaoInvalidaException.class,
                () -> service.consultarPorId(null)
        );

        verifyNoInteractions(transacaoRepository);
    }

    @Test
    void naoDeveConsultarTransacaoComIdEmBranco() {
        assertThrows(
                TransacaoInvalidaException.class,
                () -> service.consultarPorId("   ")
        );

        verifyNoInteractions(transacaoRepository);
    }
}
