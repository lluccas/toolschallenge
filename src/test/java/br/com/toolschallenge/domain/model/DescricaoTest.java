package br.com.toolschallenge.domain.model;

import br.com.toolschallenge.domain.enums.StatusTransacao;
import br.com.toolschallenge.domain.exception.TransacaoInvalidaException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class DescricaoTest {

    @Test
    void deveCriarDescricaoComDadosValidos() {
        Descricao descricao = new Descricao(
                new BigDecimal("100.00"),
                LocalDateTime.now(),
                "Loja Teste"
        );

        assertEquals(new BigDecimal("100.00"), descricao.getValor());
        assertEquals("Loja Teste", descricao.getEstabelecimento());
    }

    @Test
    void naoDevePermitirValorZero() {
        assertThrows(
                TransacaoInvalidaException.class,
                () -> new Descricao(
                        BigDecimal.ZERO,
                        LocalDateTime.now(),
                        "Loja Teste"
                )
        );
    }

    @Test
    void naoDevePermitirValorNegativo() {
        assertThrows(
                TransacaoInvalidaException.class,
                () -> new Descricao(
                        new BigDecimal("-10.00"),
                        LocalDateTime.now(),
                        "Loja Teste"
                )
        );
    }

    @Test
    void deveRegistrarAutorizacao() {
        Descricao descricao = criarDescricao();

        descricao.registrarAutorizacao("123456", "ABC123");

        assertEquals(StatusTransacao.AUTORIZADO, descricao.getStatus());
        assertEquals("123456", descricao.getNsu());
        assertEquals("ABC123", descricao.getCodigoAutorizacao());
    }

    @Test
    void deveNegarTransacao() {
        Descricao descricao = criarDescricao();

        descricao.negar();

        assertEquals(StatusTransacao.NEGADO, descricao.getStatus());
    }

    @Test
    void deveCancelarTransacaoAutorizada() {
        Descricao descricao = criarDescricao();
        descricao.registrarAutorizacao("123456", "ABC123");

        descricao.cancelar();

        assertEquals(StatusTransacao.CANCELADO, descricao.getStatus());
    }

    @Test
    void naoDeveCancelarTransacaoNegada() {
        Descricao descricao = criarDescricao();
        descricao.negar();

        assertThrows(
                TransacaoInvalidaException.class,
                descricao::cancelar
        );
    }

    private Descricao criarDescricao() {
        return new Descricao(
                new BigDecimal("100.00"),
                LocalDateTime.now(),
                "Loja Teste"
        );
    }
}
