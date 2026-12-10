
package br.com.toolschallenge.application.service;

import br.com.toolschallenge.application.port.out.PaymentGatewayPort;
import br.com.toolschallenge.application.port.out.TransacaoRepositoryPort;
import br.com.toolschallenge.domain.enums.StatusTransacao;
import br.com.toolschallenge.domain.enums.TipoPagamento;
import br.com.toolschallenge.domain.exception.TransacaoInvalidaException;
import br.com.toolschallenge.domain.model.Descricao;
import br.com.toolschallenge.domain.model.FormaPagamento;
import br.com.toolschallenge.domain.model.Transacao;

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
class RealizarPagamentoServiceTest {

    @Mock
    private TransacaoRepositoryPort transacaoRepository;

    @Mock
    private PaymentGatewayPort paymentGateway;

    private RealizarPagamentoService service;

    @BeforeEach
    void setUp() {
        service = new RealizarPagamentoService(
                transacaoRepository,
                paymentGateway
        );
    }

    @Test
    void deveAutorizarESalvarPagamento() {
        Transacao transacao = criarTransacao();

        when(transacaoRepository.buscarPorId("TRANS-001"))
                .thenReturn(Optional.empty());

        when(paymentGateway.autorizar(transacao))
                .thenAnswer(invocation -> {
                    Transacao pagamento = invocation.getArgument(0);
                    pagamento.getDescricao().registrarAutorizacao(
                            "123456",
                            "ABC123"
                    );
                    return pagamento;
                });

        when(transacaoRepository.salvar(transacao))
                .thenReturn(transacao);

        Transacao resultado = service.realizar(transacao);

        assertEquals(
                StatusTransacao.AUTORIZADO,
                resultado.getDescricao().getStatus()
        );

        verify(paymentGateway).autorizar(transacao);
        verify(transacaoRepository).salvar(transacao);
    }

    @Test
    void naoDevePermitirIdDuplicado() {
        Transacao transacao = criarTransacao();

        when(transacaoRepository.buscarPorId("TRANS-001"))
                .thenReturn(Optional.of(transacao));

        assertThrows(
                TransacaoInvalidaException.class,
                () -> service.realizar(transacao)
        );

        verify(paymentGateway, never()).autorizar(any());
        verify(transacaoRepository, never()).salvar(any());
    }

    @Test
    void naoDeveRealizarPagamentoComTransacaoNula() {
        assertThrows(
                TransacaoInvalidaException.class,
                () -> service.realizar(null)
        );

        verifyNoInteractions(transacaoRepository, paymentGateway);
    }

    @Test
    void naoDeveSalvarPagamentoQuandoGatewayFalhar() {
        Transacao transacao = criarTransacao();

        when(transacaoRepository.buscarPorId("TRANS-001"))
                .thenReturn(Optional.empty());

        when(paymentGateway.autorizar(transacao))
                .thenThrow(new RuntimeException("Falha no gateway"));

        assertThrows(
                RuntimeException.class,
                () -> service.realizar(transacao)
        );

        verify(paymentGateway).autorizar(transacao);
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
}
