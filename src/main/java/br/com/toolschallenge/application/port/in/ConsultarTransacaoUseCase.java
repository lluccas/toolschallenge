package br.com.toolschallenge.application.port.in;

import br.com.toolschallenge.domain.model.Transacao;
import java.util.List;

public interface ConsultarTransacaoUseCase {

    List<Transacao> consultarTodas();

    Transacao consultarPorId(String id);

}
