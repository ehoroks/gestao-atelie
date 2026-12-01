package br.com.atelie.encomenda;

import br.com.atelie.cliente.Cliente;
import br.com.atelie.cliente.ClienteRepository;
import br.com.atelie.infra.teste.IntegrationTestBase;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Exige Docker/Testcontainers; prova que a edicao persiste no Postgres. */
class EncomendaEdicaoControllerIT extends IntegrationTestBase {
    @Autowired ClienteRepository clientes;
    @Autowired EncomendaRepository encomendas;

    private Long criar(Long clienteId) throws Exception {
        String resposta = mockMvc.perform(post("/api/encomendas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"clienteId":%d,"descricao":"Vestido simples","valor":100.00,
                     "dataPrevistaEntrega":"%s"}
                    """.formatted(clienteId, LocalDate.now().plusDays(10))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(resposta, "$.id")).longValue();
    }

    private String atualizacao(Long clienteId, String previsao) {
        return """
                {"clienteId":%d,"descricao":"Vestido floral ajustado",
                 "valor":180.50,"dataPrevistaEntrega":"%s",
                 "observacoes":"Ajustar barra antes da entrega"}
                """.formatted(clienteId, previsao);
    }

    @Test void salvaEdicaoEAtualizaRelacionamentoComCliente() throws Exception {
        Cliente anterior = clientes.saveAndFlush(new Cliente("Cliente anterior", "85911111111", null));
        Cliente nova = clientes.saveAndFlush(new Cliente("Cliente nova", "85922222222", null));
        Long id = criar(anterior.getId());
        String novaPrevisao = LocalDate.now().plusDays(15).toString();

        mockMvc.perform(put("/api/encomendas/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(atualizacao(nova.getId(), novaPrevisao)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteId").value(nova.getId().intValue()))
                .andExpect(jsonPath("$.descricao").value("Vestido floral ajustado"))
                .andExpect(jsonPath("$.valor").value(180.50))
                .andExpect(jsonPath("$.dataPrevistaEntrega").value(novaPrevisao));

        mockMvc.perform(get("/api/encomendas/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteNome").value("Cliente nova"))
                .andExpect(jsonPath("$.observacoes").value("Ajustar barra antes da entrega"));
        assertThat(encomendas.findById(id).orElseThrow().getCliente().getId())
                .isEqualTo(nova.getId());
    }

    @Test void naoPermiteEditarEncomendaCancelada() throws Exception {
        Cliente cliente = clientes.saveAndFlush(new Cliente("Cliente teste", "85933333333", null));
        Long id = criar(cliente.getId());
        mockMvc.perform(patch("/api/encomendas/{id}/situacao", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"situacao\":\"CANCELADA\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/encomendas/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(atualizacao(cliente.getId(), LocalDate.now().plusDays(20).toString())))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test void rejeitaPrevisaoAnteriorAoPedido() throws Exception {
        Cliente cliente = clientes.saveAndFlush(new Cliente("Cliente data", "85944444444", null));
        Long id = criar(cliente.getId());
        mockMvc.perform(put("/api/encomendas/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(atualizacao(cliente.getId(), LocalDate.now().minusDays(3).toString())))
                .andExpect(status().isUnprocessableEntity());
    }
}
