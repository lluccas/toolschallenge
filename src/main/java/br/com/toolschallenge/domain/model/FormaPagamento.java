package br.com.toolschallenge.domain.model;

import br.com.toolschallenge.domain.enums.TipoPagamento;
import br.com.toolschallenge.domain.exception.TransacaoInvalidaException;

public class FormaPagamento {

    private final TipoPagamento tipo;
    private final Integer parcelas;

    public FormaPagamento(TipoPagamento tipo, Integer parcelas) {
        validar(tipo, parcelas);

        this.tipo = tipo;
        this.parcelas = parcelas;
    }

    private void validar(TipoPagamento tipo, Integer parcelas) {

        if (tipo == null) {
            throw new TransacaoInvalidaException(
                    "O tipo de pagamento é obrigatório."
            );
        }

        if (parcelas == null || parcelas <= 0) {
            throw new TransacaoInvalidaException(
                    "A quantidade de parcelas deve ser positiva."
            );
        }

        if (tipo == TipoPagamento.AVISTA && parcelas != 1) {
            throw new TransacaoInvalidaException(
                    "Pagamentos à vista devem possuir exatamente uma parcela."
            );
        }

        if (tipo != TipoPagamento.AVISTA && parcelas < 2) {
            throw new TransacaoInvalidaException(
                    "Pagamentos parcelados devem possuir pelo menos duas parcelas."
            );
        }
    }

    public TipoPagamento getTipo() {
        return tipo;
    }

    public Integer getParcelas() {
        return parcelas;
    }
}
