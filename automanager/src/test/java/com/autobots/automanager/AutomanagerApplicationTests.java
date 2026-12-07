package com.autobots.automanager;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class AutomanagerApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	private String tokenAdmin;
	private String tokenGerente;
	private String tokenVendedor;
	private String tokenCliente;

	private String obterToken(String usuario, String senha) throws Exception {
		String credenciaisJson = "{\"nomeUsuario\":\"" + usuario + "\",\"senha\":\"" + senha + "\"}";
		MvcResult resultado = mockMvc.perform(post("/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(credenciaisJson))
				.andExpect(status().isOk())
				.andReturn();

		String authHeader = resultado.getResponse().getHeader("Authorization");
		if (authHeader != null && authHeader.startsWith("Bearer ")) {
			return authHeader;
		}

		String responseBody = resultado.getResponse().getContentAsString();
		JsonNode node = new ObjectMapper().readTree(responseBody);
		return "Bearer " + node.get("token").asText();
	}

	@BeforeEach
	void setUp() throws Exception {
		tokenAdmin = obterToken("admin", "123456");
		tokenGerente = obterToken("gerente", "123456");
		tokenVendedor = obterToken("vendedor", "123456");
		tokenCliente = obterToken("cliente", "123456");
	}

	@Test
	@DisplayName("Contexto deve carregar com sucesso")
	void contextLoads() {
	}

	// ==========================================
	// 1. TESTES DE AUTENTICAÇÃO (JWT & LOGIN)
	// ==========================================

	@Test
	@DisplayName("Deve autenticar com sucesso e retornar token JWT nos headers e corpo")
	void testLoginSucesso() throws Exception {
		String loginJson = "{\"nomeUsuario\":\"admin\",\"senha\":\"123456\"}";
		mockMvc.perform(post("/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginJson))
				.andExpect(status().isOk())
				.andExpect(header().exists("Authorization"))
				.andExpect(jsonPath("$.token").exists())
				.andExpect(jsonPath("$.tipo").value("Bearer"));
	}

	@Test
	@DisplayName("Deve rejeitar autenticação com credenciais inválidas (401)")
	void testLoginCredenciaisInvalidas() throws Exception {
		String loginInvalido = "{\"nomeUsuario\":\"admin\",\"senha\":\"senha_errada\"}";
		mockMvc.perform(post("/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginInvalido))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("Deve bloquear requisição não autenticada sem token JWT (403/401)")
	void testBloqueioSemToken() throws Exception {
		mockMvc.perform(get("/usuarios"))
				.andExpect(status().isForbidden());
	}

	// ==========================================
	// 2. TESTES DE AUTORIZAÇÃO: ADMINISTRADOR
	// ==========================================

	@Test
	@DisplayName("Administrador deve conseguir listar todas as empresas e usuários")
	void testAdminListagens() throws Exception {
		mockMvc.perform(get("/empresas")
				.header("Authorization", tokenAdmin))
				.andExpect(status().isFound())
				.andExpect(jsonPath("$").isArray());

		mockMvc.perform(get("/usuarios")
				.header("Authorization", tokenAdmin))
				.andExpect(status().isFound())
				.andExpect(jsonPath("$").isArray());
	}

	@Test
	@DisplayName("Administrador deve conseguir cadastrar novo usuário administrador")
	void testAdminCadastrarAdmin() throws Exception {
		String novoAdmin = "{" +
				"\"nome\":\"Novo Diretor\"," +
				"\"perfis\":[\"ADMINISTRADOR\"]," +
				"\"credenciais\":[{\"nomeUsuario\":\"novoadmin\",\"senha\":\"123456\",\"inativo\":false}]" +
				"}";

		mockMvc.perform(post("/usuario/cadastro")
				.header("Authorization", tokenAdmin)
				.contentType(MediaType.APPLICATION_JSON)
				.content(novoAdmin))
				.andExpect(status().isCreated());
	}

	// ==========================================
	// 3. TESTES DE AUTORIZAÇÃO: GERENTE
	// ==========================================

	@Test
	@DisplayName("Gerente NÃO deve ter permissão para cadastrar usuário com perfil Administrador (403)")
	void testGerenteNaoPodeCadastrarAdmin() throws Exception {
		String tentativaAdmin = "{" +
				"\"nome\":\"Tentativa Admin\"," +
				"\"perfis\":[\"ADMINISTRADOR\"]," +
				"\"credenciais\":[{\"nomeUsuario\":\"admin_fake\",\"senha\":\"123456\",\"inativo\":false}]" +
				"}";

		mockMvc.perform(post("/usuario/cadastro")
				.header("Authorization", tokenGerente)
				.contentType(MediaType.APPLICATION_JSON)
				.content(tentativaAdmin))
				.andExpect(status().isForbidden());
	}

	@Test
	@DisplayName("Gerente deve conseguir operações de CRUD sobre serviços")
	void testGerenteCrudServico() throws Exception {
		String novoServico = "{\"nome\":\"Troca de filtro de ar\",\"valor\":45.0,\"descricao\":\"Troca do filtro de ar da cabine\"}";

		mockMvc.perform(post("/servico/cadastro")
				.header("Authorization", tokenGerente)
				.contentType(MediaType.APPLICATION_JSON)
				.content(novoServico))
				.andExpect(status().isCreated());

		mockMvc.perform(get("/servicos")
				.header("Authorization", tokenGerente))
				.andExpect(status().isFound())
				.andExpect(jsonPath("$").isArray());
	}

	// ==========================================
	// 4. TESTES DE AUTORIZAÇÃO: VENDEDOR
	// ==========================================

	@Test
	@DisplayName("Vendedor deve conseguir ler serviços e mercadorias")
	void testVendedorLeituraServicosEMercadorias() throws Exception {
		mockMvc.perform(get("/servicos")
				.header("Authorization", tokenVendedor))
				.andExpect(status().isFound())
				.andExpect(jsonPath("$").isArray());

		mockMvc.perform(get("/mercadorias")
				.header("Authorization", tokenVendedor))
				.andExpect(status().isFound())
				.andExpect(jsonPath("$").isArray());
	}

	@Test
	@DisplayName("Vendedor NÃO deve ter permissão para criar serviços ou mercadorias (403)")
	void testVendedorNaoPodeCriarServico() throws Exception {
		String servico = "{\"nome\":\"Servico Invalido\",\"valor\":100.0,\"descricao\":\"Teste\"}";

		mockMvc.perform(post("/servico/cadastro")
				.header("Authorization", tokenVendedor)
				.contentType(MediaType.APPLICATION_JSON)
				.content(servico))
				.andExpect(status().isForbidden());
	}

	@Test
	@DisplayName("Vendedor deve conseguir cadastrar novo cliente")
	void testVendedorCadastrarCliente() throws Exception {
		String novoCliente = "{" +
				"\"nome\":\"Cliente do Vendedor\"," +
				"\"perfis\":[\"CLIENTE\"]," +
				"\"credenciais\":[{\"nomeUsuario\":\"clientenovo\",\"senha\":\"123456\",\"inativo\":false}]" +
				"}";

		mockMvc.perform(post("/usuario/cadastro")
				.header("Authorization", tokenVendedor)
				.contentType(MediaType.APPLICATION_JSON)
				.content(novoCliente))
				.andExpect(status().isCreated());
	}

	// ==========================================
	// 5. TESTES DE AUTORIZAÇÃO: CLIENTE
	// ==========================================

	@Test
	@DisplayName("Cliente NÃO deve ter acesso direto à lista de serviços ou mercadorias (403)")
	void testClienteSemAcessoServicos() throws Exception {
		mockMvc.perform(get("/servicos")
				.header("Authorization", tokenCliente))
				.andExpect(status().isForbidden());

		mockMvc.perform(get("/mercadorias")
				.header("Authorization", tokenCliente))
				.andExpect(status().isForbidden());
	}

	@Test
	@DisplayName("Cliente deve conseguir ler suas próprias vendas")
	void testClienteLeituraSuasVendas() throws Exception {
		mockMvc.perform(get("/vendas")
				.header("Authorization", tokenCliente))
				.andExpect(status().isFound())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$[0].links[?(@.rel == 'self')]").exists());
	}

	// ==========================================
	// 6. HATEOAS & CONSULTAS DETALHADAS
	// ==========================================

	@Test
	@DisplayName("Deve obter uma empresa por ID com links HATEOAS (com token Admin)")
	void testObterEmpresaPorIdComHateoas() throws Exception {
		mockMvc.perform(get("/empresa/1")
				.header("Authorization", tokenAdmin))
				.andExpect(status().isFound())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$._links.empresas.href").exists())
				.andExpect(jsonPath("$._links.self.href").exists());
	}

	@Test
	@DisplayName("Deve retornar NOT_FOUND para usuário inexistente")
	void testUsuarioNaoEncontrado() throws Exception {
		mockMvc.perform(get("/usuario/9999")
				.header("Authorization", tokenAdmin))
				.andExpect(status().isNotFound());
	}
}
