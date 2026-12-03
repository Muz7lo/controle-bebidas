package br.com.senai.controle_bebidas;

import br.com.senai.controle_bebidas.model.Movimentacao;
import br.com.senai.controle_bebidas.repository.MovimentacaoRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

/**
 * CT19: uma falha ao gravar o historico deve desfazer tambem a atualizacao do saldo.
 * O teste simula uma falha no repositorio de movimentacoes dentro da transacao do servico.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class MovimentacaoRollbackIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoSpyBean
    private MovimentacaoRepository movimentacaoRepository;

    private final ObjectMapper mapper = new ObjectMapper();

    private MvcResult executar(MockHttpServletRequestBuilder builder, String token) throws Exception {
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return mockMvc.perform(builder).andReturn();
    }

    private MvcResult postJson(String path, String json, String token) throws Exception {
        return executar(MockMvcRequestBuilders.post(path)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json), token);
    }

    private MvcResult getJson(String path, String token) throws Exception {
        return executar(MockMvcRequestBuilders.get(path), token);
    }

    private JsonNode json(MvcResult result) throws Exception {
        return mapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    @Test
    void falhaAoGravarHistoricoDesfazAtualizacaoDeSaldo() throws Exception {
        String data = LocalDate.now().minusDays(1).toString();

        MvcResult usuario = postJson("/api/usuarios",
                "{\"nome\":\"Usuario Rollback\",\"login\":\"ct.rollback\",\"senha\":\"Senha123\"}", null);
        assertEquals(201, usuario.getResponse().getStatus());

        MvcResult login = postJson("/api/auth/login",
                "{\"login\":\"ct.rollback\",\"senha\":\"Senha123\"}", null);
        assertEquals(200, login.getResponse().getStatus());
        String token = json(login).get("token").asText();

        MvcResult fornecedor = postJson("/api/fornecedores",
                "{\"nome\":\"Fornecedor Rollback\",\"cnpj\":\"55667788000122\"}", token);
        assertEquals(201, fornecedor.getResponse().getStatus());
        long fornecedorId = json(fornecedor).get("id").asLong();

        MvcResult setor = postJson("/api/setores",
                "{\"nome\":\"Setor Rollback\",\"descricao\":\"Teste de rollback\"}", token);
        assertEquals(201, setor.getResponse().getStatus());
        long setorId = json(setor).get("id").asLong();

        MvcResult insumo = postJson("/api/insumos", """
                {"nome":"Insumo Rollback","unidadeMedida":"UN","estoqueMinimo":10,"fornecedorId":%d}
                """.formatted(fornecedorId), token);
        assertEquals(201, insumo.getResponse().getStatus());
        long insumoId = json(insumo).get("id").asLong();

        MvcResult entrada = postJson("/api/movimentacoes", """
                {"insumoId":%d,"tipo":"ENTRADA","quantidade":100,"dataMovimentacao":"%s"}
                """.formatted(insumoId, data), token);
        assertEquals(201, entrada.getResponse().getStatus());
        assertEquals(100, json(getJson("/api/insumos/" + insumoId, token)).get("quantidadeAtual").asInt());
        int movimentacoesAntes = json(getJson("/api/movimentacoes?insumoId=" + insumoId, token)).size();
        assertEquals(1, movimentacoesAntes);

        // Simula falha exatamente na gravacao do historico, depois da alteracao do saldo em memoria.
        doThrow(new DataIntegrityViolationException("falha simulada no historico"))
                .when(movimentacaoRepository).save(any(Movimentacao.class));

        MvcResult saida = postJson("/api/movimentacoes", """
                {"insumoId":%d,"tipo":"SAIDA","quantidade":30,"setorId":%d,"dataMovimentacao":"%s"}
                """.formatted(insumoId, setorId, data), token);
        assertEquals(409, saida.getResponse().getStatus());

        assertEquals(100, json(getJson("/api/insumos/" + insumoId, token)).get("quantidadeAtual").asInt(),
                "O saldo deve ser restaurado pelo rollback");
        assertEquals(movimentacoesAntes,
                json(getJson("/api/movimentacoes?insumoId=" + insumoId, token)).size(),
                "Nenhum historico parcial deve permanecer");
    }
}
