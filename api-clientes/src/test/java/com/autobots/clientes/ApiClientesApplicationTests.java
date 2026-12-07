package com.autobots.clientes;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@SpringBootTest
@AutoConfigureMockMvc
class ApiClientesApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private RestTemplate restTemplate;

	@Value("${jwt.secret}")
	private String jwtSecret;

	private MockRestServiceServer mockServer;

	private String gerarToken(String usuario, List<String> roles) {
		return "Bearer " + Jwts.builder()
				.setSubject(usuario)
				.claim("roles", roles)
				.setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + 3600_000))
				.signWith(SignatureAlgorithm.HS512, jwtSecret.getBytes())
				.compact();
	}

	@BeforeEach
	void setup() {
		mockServer = MockRestServiceServer.createServer(restTemplate);
	}

	@Test
	@DisplayName("Deve retornar 401 quando não enviar token JWT")
	void deveBloquearSemToken() throws Exception {
		mockMvc.perform(get("/clientes/empresa/1"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("Deve retornar 403 quando usuário tiver apenas perfil CLIENTE")
	void deveNegarAcessoParaCliente() throws Exception {
		String tokenCliente = gerarToken("cliente", List.of("ROLE_CLIENTE", "CLIENTE"));
		mockMvc.perform(get("/clientes/empresa/1")
				.header("Authorization", tokenCliente))
				.andExpect(status().isForbidden());
	}

	@Test
	@DisplayName("Deve retornar apenas clientes completos da empresa consultando o automanager")
	void deveListarClientesCompletosPorEmpresa() throws Exception {
		String tokenAdmin = gerarToken("admin", List.of("ROLE_ADMIN", "ROLE_ADMINISTRADOR"));

		String empresaJson = """
				{
				  "id": 1,
				  "razaoSocial": "Car service toyota ltda",
				  "nomeFantasia": "Toyota SP",
				  "usuarios": [
				    {
				      "id": 1,
				      "nome": "Admin",
				      "perfis": ["ADMINISTRADOR"]
				    },
				    {
				      "id": 4,
				      "nome": "Maria Leopoldina",
				      "nomeSocial": "Dona Leopoldina",
				      "perfis": ["CLIENTE"],
				      "documentos": [{"id": 10, "tipo": "CPF", "numero": "12584698533"}],
				      "telefones": [{"id": 11, "ddd": "012", "numero": "997778888"}],
				      "emails": [{"id": 12, "endereco": "cliente@toyota.com"}],
				      "endereco": {"cidade": "São José dos Campos", "estado": "São Paulo"}
				    }
				  ]
				}
				""";

		mockServer.expect(requestTo("http://localhost:8080/empresa/1"))
				.andExpect(method(HttpMethod.GET))
				.andExpect(header("Authorization", tokenAdmin))
				.andRespond(withStatus(HttpStatus.FOUND)
						.contentType(MediaType.APPLICATION_JSON)
						.body(empresaJson));

		mockMvc.perform(get("/clientes/empresa/1")
				.header("Authorization", tokenAdmin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.empresaId").value(1))
				.andExpect(jsonPath("$.totalClientes").value(1))
				.andExpect(jsonPath("$.clientes[0].nome").value("Maria Leopoldina"))
				.andExpect(jsonPath("$.clientes[0].documentos[0].numero").value("12584698533"))
				.andExpect(jsonPath("$.clientes[0].telefones[0].ddd").value("012"))
				.andExpect(jsonPath("$.clientes[0].endereco.cidade").value("São José dos Campos"));

		mockServer.verify();
	}

	@Test
	@DisplayName("Deve retornar 404 quando empresa não existir no automanager")
	void deveRetornarNotFoundParaEmpresaInexistente() throws Exception {
		String tokenGerente = gerarToken("gerente", List.of("ROLE_GERENTE"));

		mockServer.expect(requestTo("http://localhost:8080/empresa/999"))
				.andExpect(method(HttpMethod.GET))
				.andRespond(withStatus(HttpStatus.NOT_FOUND));

		mockMvc.perform(get("/clientes/empresa/999")
				.header("Authorization", tokenGerente))
				.andExpect(status().isNotFound());

		mockServer.verify();
	}
}
