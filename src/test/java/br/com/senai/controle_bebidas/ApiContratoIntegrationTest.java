package br.com.senai.controle_bebidas;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de aceitacao do contrato REST (CT01 a CT22) executados com H2 em memoria.
 * A ordem dos testes preserva o estado compartilhado necessario para os cenarios.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ApiContratoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper mapper = new ObjectMapper();

    private final LocalDate hoje = LocalDate.now();
    private final String dataOperacional = hoje.minusDays(1).toString();

    private String token;
    private long usuarioId;
    private long setorId;
    private long fornecedorId;
    private long insumoId;
    private long insumoInativoId;
    private long movEntradaId;

    // ---------- Helpers ----------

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

    private MvcResult putJson(String path, String json, String token) throws Exception {
        return executar(MockMvcRequestBuilders.put(path)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json), token);
    }

    private MvcResult getJson(String path, String token) throws Exception {
        return executar(MockMvcRequestBuilders.get(path), token);
    }

    private MvcResult deleteJson(String path, String token) throws Exception {
        return executar(MockMvcRequestBuilders.delete(path), token);
    }

    private JsonNode json(MvcResult result) throws Exception {
        return mapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    private int status(MvcResult result) {
        return result.getResponse().getStatus();
    }

    private long id(MvcResult result) throws Exception {
        return json(result).get("id").asLong();
    }

    private JsonNode buscarInsumo(long id) throws Exception {
        MvcResult result = getJson("/api/insumos/" + id, token);
        assertEquals(200, status(result));
        return json(result);
    }

    private long criarInsumo(String nome, String unidade, int estoqueMinimo, long fornecedor) throws Exception {
        String body = """
                {"nome":"%s","unidadeMedida":"%s","estoqueMinimo":%d,"fornecedorId":%d}
                """.formatted(nome, unidade, estoqueMinimo, fornecedor);
        MvcResult result = postJson("/api/insumos", body, token);
        assertEquals(201, status(result), result.getResponse().getContentAsString());
        return id(result);
    }

    private long criarMovimentacao(long insumo, String tipo, String quantidade, Long setor,
                                   String data, String lote, String validade) throws Exception {
        StringBuilder body = new StringBuilder("{")
                .append("\"insumoId\":").append(insumo)
                .append(",\"tipo\":\"").append(tipo).append("\"")
                .append(",\"quantidade\":").append(quantidade)
                .append(",\"dataMovimentacao\":\"").append(data).append("\"");
        if (setor != null) {
            body.append(",\"setorId\":").append(setor);
        }
        if (lote != null) {
            body.append(",\"lote\":\"").append(lote).append("\"");
        }
        if (validade != null) {
            body.append(",\"validade\":\"").append(validade).append("\"");
        }
        body.append("}");
        MvcResult result = postJson("/api/movimentacoes", body.toString(), token);
        assertEquals(201, status(result), result.getResponse().getContentAsString());
        return id(result);
    }

    // ---------- Autenticacao e usuarios ----------

    @Test
    @Order(1)
    void ct01CadastrarUsuarioValido() throws Exception {
        String body = """
                {"nome":"Usuario de Teste CT","login":"ct.usuario","senha":"Senha123"}
                """;
        MvcResult result = postJson("/api/usuarios", body, null);
        assertEquals(201, status(result));
        JsonNode usuario = json(result);
        usuarioId = usuario.get("id").asLong();
        assertEquals("ct.usuario", usuario.get("login").asText());
        assertTrue(usuario.get("ativo").asBoolean());
        assertFalse(usuario.has("senha"), "A resposta nunca deve expor a senha");

        // Validacao de senha minima e campo obrigatorio.
        assertEquals(400, status(postJson("/api/usuarios",
                "{\"nome\":\"Curto\",\"login\":\"ct.curto\",\"senha\":\"123\"}", null)));
        assertEquals(400, status(postJson("/api/usuarios",
                "{\"nome\":\"Sem Senha\",\"login\":\"ct.semsenha\"}", null)));
    }

    @Test
    @Order(2)
    void ct02LoginDuplicado() throws Exception {
        String body = """
                {"nome":"Outro Usuario","login":"ct.usuario","senha":"Senha123"}
                """;
        MvcResult result = postJson("/api/usuarios", body, null);
        assertEquals(409, status(result));
        assertEquals("Login já cadastrado", json(result).get("mensagem").asText());
    }

    @Test
    @Order(3)
    void ct03LoginCorreto() throws Exception {
        String body = """
                {"login":"ct.usuario","senha":"Senha123"}
                """;
        MvcResult result = postJson("/api/auth/login", body, null);
        assertEquals(200, status(result));
        JsonNode resposta = json(result);
        token = resposta.get("token").asText();
        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals("Bearer", resposta.get("tipo").asText());
        assertEquals(3600, resposta.get("expiraEm").asLong());
    }

    @Test
    @Order(4)
    void ct04LoginIncorretoOuUsuarioInativo() throws Exception {
        assertEquals(401, status(postJson("/api/auth/login",
                "{\"login\":\"ct.usuario\",\"senha\":\"SenhaErrada\"}", null)));

        // Cria um usuario, inativa e confirma que o login passa a falhar.
        MvcResult criado = postJson("/api/usuarios",
                "{\"nome\":\"Usuario Inativo CT\",\"login\":\"ct.inativo\",\"senha\":\"Senha123\"}", null);
        assertEquals(201, status(criado));
        long idInativo = id(criado);
        assertEquals(204, status(deleteJson("/api/usuarios/" + idInativo, token)));
        assertEquals(401, status(postJson("/api/auth/login",
                "{\"login\":\"ct.inativo\",\"senha\":\"Senha123\"}", null)));
    }

    @Test
    @Order(5)
    void ct05EndpointProtegidoSemToken() throws Exception {
        MvcResult result = getJson("/api/usuarios", null);
        assertEquals(401, status(result));
        assertEquals(401, json(result).get("status").asInt());
        assertEquals("Autenticação necessária", json(result).get("mensagem").asText());
    }

    // ---------- Cadastros ----------

    @Test
    @Order(6)
    void ct06CriarSetorEFornecedor() throws Exception {
        MvcResult setor = postJson("/api/setores",
                "{\"nome\":\"Envase CT\",\"descricao\":\"Setor de envase\"}", token);
        assertEquals(201, status(setor));
        setorId = id(setor);
        assertEquals(409, status(postJson("/api/setores",
                "{\"nome\":\"Envase CT\",\"descricao\":\"Duplicado\"}", token)));

        MvcResult fornecedor = postJson("/api/fornecedores",
                "{\"nome\":\"Embalagens CT Ltda\",\"cnpj\":\"12345678000190\",\"telefone\":\"71999999999\"}", token);
        assertEquals(201, status(fornecedor));
        fornecedorId = id(fornecedor);
        assertEquals("12345678000190", json(fornecedor).get("cnpj").asText());
        assertEquals(409, status(postJson("/api/fornecedores",
                "{\"nome\":\"CNPJ Duplicado\",\"cnpj\":\"12345678000190\"}", token)));
        assertEquals(400, status(postJson("/api/fornecedores",
                "{\"nome\":\"CNPJ Invalido\",\"cnpj\":\"123\"}", token)));
    }

    @Test
    @Order(7)
    void ct07CriarInsumoComSaldoZero() throws Exception {
        insumoId = criarInsumo("Garrafa PET 2L CT", "UN", 500, fornecedorId);
        JsonNode insumo = buscarInsumo(insumoId);
        assertEquals(0, insumo.get("quantidadeAtual").asInt());
        assertEquals(500, insumo.get("estoqueMinimo").asInt());
        assertEquals(fornecedorId, insumo.get("fornecedorId").asLong());
    }

    @Test
    @Order(8)
    void ct08PesquisaParcialEOrdenacao() throws Exception {
        long acucarId = criarInsumo("Acucar CT", "KG", 10, fornecedorId);
        assertTrue(acucarId > 0);

        MvcResult pesquisa = getJson("/api/insumos?nome=garrafa", token);
        assertEquals(200, status(pesquisa));
        JsonNode encontrados = json(pesquisa);
        assertEquals(1, encontrados.size());
        assertTrue(encontrados.get(0).get("nome").asText().toLowerCase().contains("garrafa"));

        MvcResult lista = getJson("/api/insumos", token);
        assertEquals(200, status(lista));
        JsonNode todos = json(lista);
        assertTrue(todos.size() >= 2);
        assertEquals("Acucar CT", todos.get(0).get("nome").asText());
    }

    // ---------- Movimentacoes ----------

    @Test
    @Order(9)
    void ct09EntradaAumentaSaldo() throws Exception {
        movEntradaId = criarMovimentacao(insumoId, "ENTRADA", "100", null, dataOperacional, "LOTE-ENTRADA", null);
        JsonNode mov = json(getJson("/api/movimentacoes/" + movEntradaId, token));
        assertEquals(0, mov.get("saldoAnterior").asInt());
        assertEquals(100, mov.get("saldoAtual").asInt());
        assertEquals(usuarioId, mov.get("usuarioId").asLong());
        assertTrue(mov.get("setorId").isNull());
        assertFalse(mov.get("dataRegistro").isNull());
        assertEquals(100, buscarInsumo(insumoId).get("quantidadeAtual").asInt());
    }

    @Test
    @Order(10)
    void ct10SaidaDiminuiSaldo() throws Exception {
        long movId = criarMovimentacao(insumoId, "SAIDA", "30", setorId, dataOperacional, null, null);
        JsonNode mov = json(getJson("/api/movimentacoes/" + movId, token));
        assertEquals(100, mov.get("saldoAnterior").asInt());
        assertEquals(70, mov.get("saldoAtual").asInt());
        assertEquals(setorId, mov.get("setorId").asLong());
        assertEquals(70, buscarInsumo(insumoId).get("quantidadeAtual").asInt());
    }

    @Test
    @Order(11)
    void ct11SaidaMaiorQueSaldo() throws Exception {
        MvcResult result = postJson("/api/movimentacoes", """
                {"insumoId":%d,"tipo":"SAIDA","quantidade":1000,"setorId":%d,"dataMovimentacao":"%s"}
                """.formatted(insumoId, setorId, dataOperacional), token);
        assertEquals(409, status(result));
        assertEquals("Quantidade solicitada superior ao estoque disponível", json(result).get("mensagem").asText());
        assertEquals(70, buscarInsumo(insumoId).get("quantidadeAtual").asInt());
    }

    @Test
    @Order(12)
    void ct12QuantidadeZeroOuNegativa() throws Exception {
        for (String quantidade : new String[]{"0", "-5"}) {
            MvcResult result = postJson("/api/movimentacoes", """
                    {"insumoId":%d,"tipo":"ENTRADA","quantidade":%s,"dataMovimentacao":"%s"}
                    """.formatted(insumoId, quantidade, dataOperacional), token);
            assertEquals(400, status(result));
            assertEquals("A quantidade deve ser maior que zero", json(result).get("mensagem").asText());
        }
    }

    @Test
    @Order(13)
    void ct13InsumoInativoEmMovimentacao() throws Exception {
        insumoInativoId = criarInsumo("Insumo Inativo CT", "UN", 5, fornecedorId);
        criarMovimentacao(insumoInativoId, "ENTRADA", "10", null, dataOperacional, null, null);
        assertEquals(204, status(deleteJson("/api/insumos/" + insumoInativoId, token)));
        assertEquals(false, buscarInsumo(insumoInativoId).get("ativo").asBoolean());

        MvcResult result = postJson("/api/movimentacoes", """
                {"insumoId":%d,"tipo":"ENTRADA","quantidade":1,"dataMovimentacao":"%s"}
                """.formatted(insumoInativoId, dataOperacional), token);
        assertEquals(409, status(result));
        assertEquals("Insumo inativo", json(result).get("mensagem").asText());
    }

    @Test
    @Order(14)
    void ct14FiltroHistorico() throws Exception {
        String path = "/api/movimentacoes?insumoId=" + insumoId
                + "&setorId=" + setorId
                + "&usuarioId=" + usuarioId
                + "&tipo=SAIDA"
                + "&dataInicio=" + hoje.minusDays(30)
                + "&dataFim=" + hoje;
        MvcResult result = getJson(path, token);
        assertEquals(200, status(result));
        JsonNode movs = json(result);
        assertEquals(1, movs.size());
        assertEquals("SAIDA", movs.get(0).get("tipo").asText());
        assertEquals(insumoId, movs.get(0).get("insumoId").asLong());
        assertEquals(setorId, movs.get(0).get("setorId").asLong());

        assertEquals(400, status(getJson("/api/movimentacoes?dataInicio=2026-12-31&dataFim=2026-01-01", token)));
    }

    @Test
    @Order(15)
    void ct15AlertasApenasAtivosNoMinimoOuAbaixo() throws Exception {
        MvcResult result = getJson("/api/alertas/estoque", token);
        assertEquals(200, status(result));
        JsonNode alertas = json(result);
        assertTrue(alertas.size() >= 2);
        assertEquals("CRITICO", alertas.get(0).get("situacao").asText());
        assertEquals("Acucar CT", alertas.get(0).get("nome").asText());

        boolean encontrouPrincipal = false;
        boolean encontrouInativo = false;
        for (JsonNode alerta : alertas) {
            if (alerta.get("insumoId").asLong() == insumoId) {
                encontrouPrincipal = true;
                assertEquals("CRITICO", alerta.get("situacao").asText());
                assertTrue(alerta.get("quantidadeAtual").asInt() <= alerta.get("estoqueMinimo").asInt());
            }
            if (alerta.get("insumoId").asLong() == insumoInativoId) {
                encontrouInativo = true;
            }
        }
        assertTrue(encontrouPrincipal);
        assertFalse(encontrouInativo, "Insumo inativo nao pode gerar alerta");
    }

    @Test
    @Order(16)
    void ct16ExclusaoComHistoricoInativaEPreserva() throws Exception {
        JsonNode insumo = buscarInsumo(insumoInativoId);
        assertFalse(insumo.get("ativo").asBoolean());
        MvcResult historico = getJson("/api/movimentacoes?insumoId=" + insumoInativoId, token);
        assertEquals(200, status(historico));
        assertEquals(1, json(historico).size());
    }

    @Test
    @Order(17)
    void ct17ReativacaoPorPut() throws Exception {
        String body = """
                {"nome":"Insumo Inativo CT","unidadeMedida":"UN","estoqueMinimo":5,"fornecedorId":%d,"ativo":true}
                """.formatted(fornecedorId);
        MvcResult result = putJson("/api/insumos/" + insumoInativoId, body, token);
        assertEquals(200, status(result));
        assertTrue(json(result).get("ativo").asBoolean());
    }

    @Test
    @Order(18)
    void ct18ListagemAtivoTodos() throws Exception {
        // Volta a inativar para validar os filtros de listagem.
        assertEquals(204, status(deleteJson("/api/insumos/" + insumoInativoId, token)));

        JsonNode ativos = json(getJson("/api/insumos", token));
        JsonNode todos = json(getJson("/api/insumos?ativo=todos", token));
        JsonNode inativos = json(getJson("/api/insumos?ativo=false", token));

        assertFalse(contemId(ativos, insumoInativoId));
        assertTrue(contemId(todos, insumoInativoId));
        assertTrue(contemId(inativos, insumoInativoId));
        assertEquals(400, status(getJson("/api/insumos?ativo=invalido", token)));
    }

    private boolean contemId(JsonNode lista, long id) {
        for (JsonNode item : lista) {
            if (item.get("id").asLong() == id) {
                return true;
            }
        }
        return false;
    }

    @Test
    @Order(19)
    void ct19FalhaNaoProduzEfeitosParciais() throws Exception {
        JsonNode antes = buscarInsumo(insumoId);
        int saldoAntes = antes.get("quantidadeAtual").asInt();
        int movsAntes = json(getJson("/api/movimentacoes?insumoId=" + insumoId, token)).size();

        MvcResult falha = postJson("/api/movimentacoes", """
                {"insumoId":%d,"tipo":"SAIDA","quantidade":100000,"setorId":%d,"dataMovimentacao":"%s"}
                """.formatted(insumoId, setorId, dataOperacional), token);
        assertEquals(409, status(falha));

        assertEquals(saldoAntes, buscarInsumo(insumoId).get("quantidadeAtual").asInt());
        assertEquals(movsAntes, json(getJson("/api/movimentacoes?insumoId=" + insumoId, token)).size());
    }

    @Test
    @Order(20)
    void ct20DuasSaidasConcorrentesNaoGeramSaldoNegativo() throws Exception {
        long insumoConcorrencia = criarInsumo("Concorrencia CT", "UN", 0, fornecedorId);
        criarMovimentacao(insumoConcorrencia, "ENTRADA", "100", null, dataOperacional, null, null);

        String corpo = """
                {"insumoId":%d,"tipo":"SAIDA","quantidade":60,"setorId":%d,"dataMovimentacao":"%s"}
                """.formatted(insumoConcorrencia, setorId, dataOperacional);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch pronto = new CountDownLatch(2);
        CountDownLatch iniciar = new CountDownLatch(1);
        Callable<Integer> tarefa = () -> {
            pronto.countDown();
            iniciar.await(5, TimeUnit.SECONDS);
            return status(postJson("/api/movimentacoes", corpo, token));
        };
        try {
            Future<Integer> primeira = pool.submit(tarefa);
            Future<Integer> segunda = pool.submit(tarefa);
            assertTrue(pronto.await(5, TimeUnit.SECONDS));
            iniciar.countDown();
            Set<Integer> statuses = new HashSet<>();
            statuses.add(primeira.get(15, TimeUnit.SECONDS));
            statuses.add(segunda.get(15, TimeUnit.SECONDS));
            assertEquals(Set.of(201, 409), statuses);
        } finally {
            pool.shutdownNow();
        }

        assertEquals(40, buscarInsumo(insumoConcorrencia).get("quantidadeAtual").asInt());
    }

    @Test
    @Order(21)
    void ct21DataOperacionalFutura() throws Exception {
        MvcResult result = postJson("/api/movimentacoes", """
                {"insumoId":%d,"tipo":"ENTRADA","quantidade":1,"dataMovimentacao":"%s"}
                """.formatted(insumoId, hoje.plusDays(1)), token);
        assertEquals(400, status(result));
        assertEquals("A data da movimentação não pode ser futura", json(result).get("mensagem").asText());
    }

    @Test
    @Order(22)
    void ct22EntradaComLoteEValidade() throws Exception {
        String validade = hoje.plusYears(1).toString();
        long movId = criarMovimentacao(insumoId, "ENTRADA", "5", null, dataOperacional, "LOTE-CT", validade);
        JsonNode mov = json(getJson("/api/movimentacoes/" + movId, token));
        assertEquals("LOTE-CT", mov.get("lote").asText());
        assertEquals(validade, mov.get("validade").asText());
    }

    @Test
    @Order(23)
    void exclusaoFisicaSemVinculosEInativacaoComVinculos() throws Exception {
        // Setor sem vinculo: exclusao definitiva.
        MvcResult setor = postJson("/api/setores",
                "{\"nome\":\"Setor Sem Vinculo CT\",\"descricao\":\"Temporario\"}", token);
        assertEquals(201, status(setor));
        long setorSemVinculo = id(setor);
        assertEquals(204, status(deleteJson("/api/setores/" + setorSemVinculo, token)));
        assertEquals(404, status(getJson("/api/setores/" + setorSemVinculo, token)));

        // Fornecedor sem vinculo: exclusao definitiva.
        MvcResult fornecedor = postJson("/api/fornecedores",
                "{\"nome\":\"Fornecedor Sem Vinculo CT\",\"cnpj\":\"98765432000199\"}", token);
        assertEquals(201, status(fornecedor));
        long fornecedorSemVinculo = id(fornecedor);
        assertEquals(204, status(deleteJson("/api/fornecedores/" + fornecedorSemVinculo, token)));
        assertEquals(404, status(getJson("/api/fornecedores/" + fornecedorSemVinculo, token)));

        // Fornecedor vinculado a insumo: inativacao logica.
        MvcResult vinculado = postJson("/api/fornecedores",
                "{\"nome\":\"Fornecedor Vinculado CT\",\"cnpj\":\"11223344000155\"}", token);
        assertEquals(201, status(vinculado));
        long fornecedorVinculado = id(vinculado);
        criarInsumo("Insumo Fornecedor Vinculado CT", "UN", 0, fornecedorVinculado);
        assertEquals(204, status(deleteJson("/api/fornecedores/" + fornecedorVinculado, token)));
        JsonNode fornecedorInativado = json(getJson("/api/fornecedores/" + fornecedorVinculado, token));
        assertFalse(fornecedorInativado.get("ativo").asBoolean());

        // Setor com historico: inativacao logica.
        assertEquals(204, status(deleteJson("/api/setores/" + setorId, token)));
        JsonNode setorInativado = json(getJson("/api/setores/" + setorId, token));
        assertFalse(setorInativado.get("ativo").asBoolean());

        // Usuario: inativacao logica, permanece consultavel por outro usuario autenticado.
        MvcResult loginAdmin = postJson("/api/auth/login",
                "{\"login\":\"admin\",\"senha\":\"admin123\"}", null);
        assertEquals(200, status(loginAdmin));
        String adminToken = json(loginAdmin).get("token").asText();
        assertEquals(204, status(deleteJson("/api/usuarios/" + usuarioId, token)));
        JsonNode usuarioInativado = json(getJson("/api/usuarios/" + usuarioId, adminToken));
        assertFalse(usuarioInativado.get("ativo").asBoolean());
        assertEquals(401, status(postJson("/api/auth/login",
                "{\"login\":\"ct.usuario\",\"senha\":\"Senha123\"}", null)));
    }
}
