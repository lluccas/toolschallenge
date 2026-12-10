
package br.com.toolschallenge.adapters.in.rest.controller;

import br.com.toolschallenge.adapters.in.rest.dto.PagamentoMapper;
import br.com.toolschallenge.adapters.in.rest.dto.PagamentoRequestDTO;
import br.com.toolschallenge.adapters.in.rest.dto.PagamentoResponseDTO;
import br.com.toolschallenge.application.port.in.ConsultarTransacaoUseCase;
import br.com.toolschallenge.application.port.in.EstornarPagamentoUseCase;
import br.com.toolschallenge.application.port.in.RealizarPagamentoUseCase;
import br.com.toolschallenge.domain.model.Transacao;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pagamentos")
public class PagamentoController {

    private final RealizarPagamentoUseCase realizarPagamento;
    private final ConsultarTransacaoUseCase consultarTransacao;
    private final EstornarPagamentoUseCase estornarPagamento;

    public PagamentoController(
            RealizarPagamentoUseCase realizarPagamento,
            ConsultarTransacaoUseCase consultarTransacao,
            EstornarPagamentoUseCase estornarPagamento
    ) {
        this.realizarPagamento = realizarPagamento;
        this.consultarTransacao = consultarTransacao;
        this.estornarPagamento = estornarPagamento;
    }

    /**
     * Realiza um novo pagamento.
     *
     * @param request dados do pagamento
     * @return pagamento criado
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PagamentoResponseDTO realizar(
            @Valid @RequestBody PagamentoRequestDTO request
    ) {

        Transacao transacao = PagamentoMapper.toDomain(request);

        Transacao transacaoCriada = realizarPagamento.realizar(transacao);

        return PagamentoMapper.toResponse(transacaoCriada);
    }

    /**
     * Consulta todas as transações.
     *
     * @return lista de pagamentos
     */
    @GetMapping
    public List<PagamentoResponseDTO> consultarTodas() {

        return consultarTransacao.consultarTodas()
                .stream()
                .map(PagamentoMapper::toResponse)
                .toList();
    }

    /**
     * Consulta uma transação pelo identificador.
     *
     * @param id identificador da transação
     * @return pagamento encontrado
     */
    @GetMapping("/{id}")
    public PagamentoResponseDTO consultarPorId(
            @PathVariable String id
    ) {

        Transacao transacao = consultarTransacao.consultarPorId(id);

        return PagamentoMapper.toResponse(transacao);
    }

    /**
     * Realiza o estorno de uma transação autorizada.
     *
     * @param id identificador da transação
     * @return pagamento após o estorno
     */
    @PostMapping("/{id}/estorno")
    public PagamentoResponseDTO estornar(
            @PathVariable String id
    ) {

        Transacao transacao = estornarPagamento.estornar(id);

        return PagamentoMapper.toResponse(transacao);
    }
}
