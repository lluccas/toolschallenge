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
                    "cartao": "**** **** **** 1234",
                    "id": "TESTE-001",
                    "valor": 100.00,
                    "estabelecimento": "Loja Teste",
                    "tipo": "AVISTA",
                    "parcelas": 1
                }
                """;

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("TESTE-001"))
                .andExpect(jsonPath("$.descricao.status").value("AUTORIZADO"))
                .andExpect(jsonPath("$.descricao.nsu").isNotEmpty())
                .andExpect(jsonPath("$.descricao.codigoAutorizacao").isNotEmpty());
    }


    @Test
    void deveConsultarTodosOsPagamentos() throws Exception {

        String json = """
            {
                "cartao": "**** **** **** 1234",
                "id": "TESTE-002",
                "valor": 150.00,
                "estabelecimento": "Loja Teste",
                "tipo": "AVISTA",
                "parcelas": 1
            }
            """;

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .get("/api/pagamentos")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[?(@.id == 'TESTE-002')]").isNotEmpty());    }


    @Test
    void deveConsultarPagamentoPorId() throws Exception {

        String json = """
            {
                "cartao": "**** **** **** 1234",
                "id": "TESTE-003",
                "valor": 200.00,
                "estabelecimento": "Loja Teste",
                "tipo": "AVISTA",
                "parcelas": 1
            }
            """;

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .get("/api/pagamentos/TESTE-003")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("TESTE-003"))
                .andExpect(jsonPath("$.descricao.status").value("AUTORIZADO"));
    }


    @Test
    void deveEstornarPagamentoPelaApi() throws Exception {

        String json = """
            {
                "cartao": "**** **** **** 1234",
                "id": "TESTE-004",
                "valor": 300.00,
                "estabelecimento": "Loja Teste",
                "tipo": "AVISTA",
                "parcelas": 1
            }
            """;

        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .post("/api/pagamentos/TESTE-004/estorno")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("TESTE-004"))
                .andExpect(jsonPath("$.descricao.status").value("CANCELADO"));
    }


    @Test
    void naoDeveCriarPagamentoComValorZero() throws Exception {

        String json = """
            {
                "cartao": "**** **** **** 1234",
                "id": "TESTE-005",
                "valor": 0,
                "estabelecimento": "Loja Teste",
                "tipo": "AVISTA",
                "parcelas": 1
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
                        "cartao": "**** **** **** 1234",
                        "id": "TESTE-006",
                        "valor": 100.00,
                        "estabelecimento": "Loja Teste",
                        "tipo": "TIPO_INVALIDO",
                        "parcelas": 1
                    }
                    """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void naoDeveCriarPagamentoComIdDuplicado() throws Exception {

        String pagamento = """
            {
                "cartao": "**** **** **** 1234",
                "id": "TESTE-007",
                "valor": 150.00,
                "estabelecimento": "Loja Teste",
                "tipo": "AVISTA",
                "parcelas": 1
            }
            """;

        // Primeira tentativa: deve criar com sucesso.
        mockMvc.perform(post("/api/pagamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pagamento))
                .andExpect(status().isCreated());

        // Segunda tentativa com o mesmo ID: deve retornar conflito.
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
                        "cartao": "1234567890121234",
                        "id": "TESTE-008",
                        "valor": 100.00,
                        "estabelecimento": "Loja Teste",
                        "tipo": "AVISTA",
                        "parcelas": 1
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
                        "cartao": "**** **** **** 1234",
                        "id": "TESTE-009",
                        "valor": 100.00,
                        "estabelecimento": "Loja Teste",
                        "tipo": "AVISTA",
                        "parcelas": 0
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
                "cartao": "**** **** **** 1234",
                "id": "TESTE-010",
                "valor": 200.00,
                "estabelecimento": "Loja Teste",
                "tipo": "AVISTA",
                "parcelas": 1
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
                        "cartao": "**** **** **** 1234",
                        "id": "TESTE-011",
                        "valor": 100.00,
                        "estabelecimento": "Loja Teste",
                        "tipo": "  parcelado loja  ",
                        "parcelas": 3
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.formaPagamento.tipo").value("PARCELADO LOJA"))
                .andExpect(jsonPath("$.formaPagamento.parcelas").value(3));
    }

}
