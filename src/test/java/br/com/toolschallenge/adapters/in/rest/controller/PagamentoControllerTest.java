
package br.com.toolschallenge.adapters.in.rest.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PagamentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveCriarPagamentoComSucesso() throws Exception {

        String json = """
                {
                    "transacao": {
                        "cartao": "4444********1234",
                        "id": "TESTE-001",
                        "descricao": {
                            "valor": "100.00",
                            "dataHora": "10/12/2026 09:00:00",
                            "estabelecimento": "Loja Teste"
                        },
                        "formaPagamento": {
                            "tipo": "AVISTA",
                            "parcelas": "1"
                        }
                    }
                }
                """;

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transacao.id").value("TESTE-001"))
                .andExpect(jsonPath("$.transacao.cartao").value("4444********1234"))
                .andExpect(jsonPath("$.transacao.descricao.valor").value("100.00"))
                .andExpect(jsonPath("$.transacao.descricao.dataHora")
                        .value("10/12/2026 09:00:00"))
                .andExpect(jsonPath("$.transacao.descricao.estabelecimento")
                        .value("Loja Teste"))
                .andExpect(jsonPath("$.transacao.descricao.status").value("AUTORIZADO"))
                .andExpect(jsonPath("$.transacao.descricao.nsu").isNotEmpty())
                .andExpect(jsonPath("$.transacao.descricao.codigoAutorizacao").isNotEmpty())
                .andExpect(jsonPath("$.transacao.formaPagamento.tipo").value("AVISTA"))
                .andExpect(jsonPath("$.transacao.formaPagamento.parcelas").value("1"));
    }

    @Test
    void deveConsultarTodosOsPagamentos() throws Exception {

        String json = """
                {
                    "transacao": {
                        "cartao": "4444********1234",
                        "id": "TESTE-002",
                        "descricao": {
                            "valor": "150.00",
                            "dataHora": "10/12/2026 09:00:00",
                            "estabelecimento": "Loja Teste"
                        },
                        "formaPagamento": {
                            "tipo": "AVISTA",
                            "parcelas": "1"
                        }
                    }
                }
                """;

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/pagamentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[?(@.transacao.id == 'TESTE-002')]").isNotEmpty())
                .andExpect(jsonPath("$[?(@.transacao.id == 'TESTE-002')].transacao.descricao.valor")
                        .value(org.hamcrest.Matchers.hasItem("150.00")))
                .andExpect(jsonPath("$[?(@.transacao.id == 'TESTE-002')].transacao.descricao.dataHora")
                        .value(org.hamcrest.Matchers.hasItem("10/12/2026 09:00:00")))
                .andExpect(jsonPath("$[?(@.transacao.id == 'TESTE-002')].transacao.formaPagamento.parcelas")
                        .value(org.hamcrest.Matchers.hasItem("1")));
    }

    @Test
    void deveConsultarPagamentoPorId() throws Exception {

        String json = """
                {
                    "transacao": {
                        "cartao": "4444********1234",
                        "id": "TESTE-003",
                        "descricao": {
                            "valor": "200.00",
                            "dataHora": "10/12/2026 09:00:00",
                            "estabelecimento": "Loja Teste"
                        },
                        "formaPagamento": {
                            "tipo": "AVISTA",
                            "parcelas": "1"
                        }
                    }
                }
                """;

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/pagamentos/TESTE-003"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transacao.id").value("TESTE-003"))
                .andExpect(jsonPath("$.transacao.descricao.status").value("AUTORIZADO"))
                .andExpect(jsonPath("$.transacao.descricao.valor").value("200.00"))
                .andExpect(jsonPath("$.transacao.descricao.dataHora")
                        .value("10/12/2026 09:00:00"))
                .andExpect(jsonPath("$.transacao.formaPagamento.parcelas").value("1"));
    }

    @Test
    void deveEstornarPagamentoPelaApi() throws Exception {

        String json = """
                {
                    "transacao": {
                        "cartao": "4444********1234",
                        "id": "TESTE-004",
                        "descricao": {
                            "valor": "300.00",
                            "dataHora": "10/12/2026 09:00:00",
                            "estabelecimento": "Loja Teste"
                        },
                        "formaPagamento": {
                            "tipo": "AVISTA",
                            "parcelas": "1"
                        }
                    }
                }
                """;

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/pagamentos/TESTE-004/estorno"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transacao.id").value("TESTE-004"))
                .andExpect(jsonPath("$.transacao.descricao.status").value("CANCELADO"))
                .andExpect(jsonPath("$.transacao.descricao.valor").value("300.00"))
                .andExpect(jsonPath("$.transacao.descricao.dataHora")
                        .value("10/12/2026 09:00:00"))
                .andExpect(jsonPath("$.transacao.formaPagamento.parcelas").value("1"));
    }

    @Test
    void naoDeveCriarPagamentoComValorZero() throws Exception {

        String json = """
                {
                    "transacao": {
                        "cartao": "4444********1234",
                        "id": "TESTE-005",
                        "descricao": {
                            "valor": "0.00",
                            "dataHora": "10/12/2026 09:00:00",
                            "estabelecimento": "Loja Teste"
                        },
                        "formaPagamento": {
                            "tipo": "AVISTA",
                            "parcelas": "1"
                        }
                    }
                }
                """;

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void naoDeveCriarPagamentoComTipoInvalido() throws Exception {

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "transacao": {
                                        "cartao": "4444********1234",
                                        "id": "TESTE-006",
                                        "descricao": {
                                            "valor": "100.00",
                                            "dataHora": "10/12/2026 09:00:00",
                                            "estabelecimento": "Loja Teste"
                                        },
                                        "formaPagamento": {
                                            "tipo": "TIPO_INVALIDO",
                                            "parcelas": "1"
                                        }
                                    }
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void naoDeveCriarPagamentoComIdDuplicado() throws Exception {

        String pagamento = """
                {
                    "transacao": {
                        "cartao": "4444********1234",
                        "id": "TESTE-007",
                        "descricao": {
                            "valor": "150.00",
                            "dataHora": "10/12/2026 09:00:00",
                            "estabelecimento": "Loja Teste"
                        },
                        "formaPagamento": {
                            "tipo": "AVISTA",
                            "parcelas": "1"
                        }
                    }
                }
                """;

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pagamento))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pagamento))
                .andExpect(status().isConflict());
    }

    @Test
    void naoDeveCriarPagamentoComCartaoInvalido() throws Exception {

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "transacao": {
                                        "cartao": "1234567890121234",
                                        "id": "TESTE-008",
                                        "descricao": {
                                            "valor": "100.00",
                                            "dataHora": "10/12/2026 09:00:00",
                                            "estabelecimento": "Loja Teste"
                                        },
                                        "formaPagamento": {
                                            "tipo": "AVISTA",
                                            "parcelas": "1"
                                        }
                                    }
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void naoDeveCriarPagamentoComParcelasZero() throws Exception {

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "transacao": {
                                        "cartao": "4444********1234",
                                        "id": "TESTE-009",
                                        "descricao": {
                                            "valor": "100.00",
                                            "dataHora": "10/12/2026 09:00:00",
                                            "estabelecimento": "Loja Teste"
                                        },
                                        "formaPagamento": {
                                            "tipo": "AVISTA",
                                            "parcelas": "0"
                                        }
                                    }
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void naoDeveEstornarPagamentoInexistente() throws Exception {

        mockMvc.perform(post("/api/pagamentos/TESTE-999/estorno"))
                .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveConsultarPagamentoInexistente() throws Exception {

        mockMvc.perform(get("/api/pagamentos/TESTE-999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveEstornarPagamentoJaCancelado() throws Exception {

        String pagamento = """
                {
                    "transacao": {
                        "cartao": "4444********1234",
                        "id": "TESTE-010",
                        "descricao": {
                            "valor": "200.00",
                            "dataHora": "10/12/2026 09:00:00",
                            "estabelecimento": "Loja Teste"
                        },
                        "formaPagamento": {
                            "tipo": "AVISTA",
                            "parcelas": "1"
                        }
                    }
                }
                """;

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pagamento))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/pagamentos/TESTE-010/estorno"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/pagamentos/TESTE-010/estorno"))
                .andExpect(status().isConflict());
    }

    @Test
    void deveAceitarTipoPagamentoComEspacosELetrasMinusculas() throws Exception {

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "transacao": {
                                        "cartao": "4444********1234",
                                        "id": "TESTE-011",
                                        "descricao": {
                                            "valor": "100.00",
                                            "dataHora": "10/12/2026 09:00:00",
                                            "estabelecimento": "Loja Teste"
                                        },
                                        "formaPagamento": {
                                            "tipo": "  parcelado loja  ",
                                            "parcelas": "3"
                                        }
                                    }
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transacao.formaPagamento.tipo")
                        .value("PARCELADO LOJA"))
                .andExpect(jsonPath("$.transacao.formaPagamento.parcelas")
                        .value("3"));
    }
}
