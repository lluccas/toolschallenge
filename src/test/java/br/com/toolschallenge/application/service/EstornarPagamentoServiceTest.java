package br.com.toolschallenge.application.service;

import br.com.toolschallenge.application.port.out.TransacaoRepositoryPort;
import br.com.toolschallenge.domain.enums.StatusTransacao;
import br.com.toolschallenge.domain.enums.TipoPagamento;
import br.com.toolschallenge.domain.exception.TransacaoNaoEncontradaException;
import br.com.toolschallenge.domain.exception.TransacaoInvalidaException;
import br.com.toolschallenge.domain.model.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EstornarPagamentoServiceTest {

    @Mock
    private TransacaoRepositoryPort transacaoRepository;

    private EstornarPagamentoService service;

    @BeforeEach
    void setUp() {
        service = new EstornarPagamentoService(transacaoRepository);
    }

    @Test
    void deveEstornarTransacaoAutorizada() {
        Transacao transacao = criarTransacao();
        transacao.getDescricao().registrarAutorizacao("123456", "ABC123");

        when(transacaoRepository.buscarPorId("TRANS-001"))
                .thenReturn(Optional.of(transacao));

        when(transacaoRepository.salvar(transacao))
                .thenReturn(transacao);

        Transacao resultado = service.estornar("TRANS-001");

        assertEquals(
                StatusTransacao.CANCELADO,
                resultado.getDescricao().getStatus()
        );

        verify(transacaoRepository).salvar(transacao);
    }

    @Test
    void naoDeveEstornarTransacaoNegada() {
        Transacao transacao = criarTransacao();
        transacao.getDescricao().negar();

        when(transacaoRepository.buscarPorId("TRANS-001"))
                .thenReturn(Optional.of(transacao));

        assertThrows(
                TransacaoInvalidaException.class,
                () -> service.estornar("TRANS-001")
        );

        verify(transacaoRepository, never()).salvar(any());
    }

    @Test
    void deveLancarExcecaoQuandoTransacaoNaoExistir() {
        when(transacaoRepository.buscarPorId("INEXISTENTE"))
                .thenReturn(Optional.empty());

        assertThrows(
                TransacaoNaoEncontradaException.class,
                () -> service.estornar("INEXISTENTE")
        );

        verify(transacaoRepository, never()).salvar(any());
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
    void naoDeveEstornarTransacaoComIdNulo() {
        assertThrows(
                TransacaoInvalidaException.class,
                () -> service.estornar(null)
        );

        verifyNoInteractions(transacaoRepository);
    }

    @Test
    void naoDeveEstornarTransacaoComIdEmBranco() {
        assertThrows(
                TransacaoInvalidaException.class,
                () -> service.estornar("   ")
        );

        verifyNoInteractions(transacaoRepository);
    }

    @Test
    void naoDeveEstornarTransacaoJaCancelada() {
        Transacao transacao = criarTransacao();
        transacao.getDescricao().registrarAutorizacao("123456", "ABC123");
        transacao.getDescricao().cancelar();

        when(transacaoRepository.buscarPorId("TRANS-001"))
                .thenReturn(Optional.of(transacao));

        assertThrows(
                TransacaoInvalidaException.class,
                () -> service.estornar("TRANS-001")
        );

        verify(transacaoRepository, never()).salvar(any());
    }
}
