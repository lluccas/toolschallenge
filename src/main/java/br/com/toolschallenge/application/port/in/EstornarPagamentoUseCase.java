package br.com.toolschallenge.application.port.in;

import br.com.toolschallenge.domain.model.Transacao;

public interface EstornarPagamentoUseCase {

    Transacao estornar(String id);

}
