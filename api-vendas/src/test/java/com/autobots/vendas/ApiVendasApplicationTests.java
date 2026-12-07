package com.autobots.vendas;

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
class ApiVendasApplicationTests {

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
	@DisplayName("Deve retornar 401 sem token JWT")
	void deveBloquearSemToken() throws Exception {
		mockMvc.perform(get("/vendas/empresa/1"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("Deve retornar 400 quando data inicio for posterior a data fim")
	void deveValidarIntervaloInvalido() throws Exception {
		String tokenAdmin = gerarToken("admin", List.of("ROLE_ADMIN"));
		mockMvc.perform(get("/vendas/empresa/1")
				.param("inicio", "2026-12-01")
				.param("fim", "2026-01-01")
				.header("Authorization", tokenAdmin))
				.andExpect(status().isBadRequest());
	}

	@Test
	@DisplayName("Deve filtrar vendas por período e enriquecer peças consultando api-catalogo")
	void deveFiltrarVendasPorPeriodoEEnriquecerComCatalogo() throws Exception {
		String tokenAdmin = gerarToken("admin", List.of("ROLE_ADMIN"));

		String empresaJson = """
				{
				  "id": 1,
				  "razaoSocial": "Car service toyota ltda",
				  "nomeFantasia": "Toyota SP",
				  "vendas": [
				    {
				      "id": 1,
				      "cadastro": "2026-03-15T15:00:00.000+00:00",
				      "identificacao": "V-MARCO",
				      "cliente": {"id": 4, "nome": "Maria Leopoldina"},
				      "funcionario": {"id": 3, "nome": "Pedro Vendedor"},
				      "veiculo": {"id": 1, "placa": "ABC-0000"},
				      "servicos": [{"id": 1, "nome": "Troca de rodas", "descricao": "Troca", "valor": 50.0}],
				      "mercadorias": [{"id": 1, "nome": "Roda Liga Leve", "descricao": "Etios", "valor": 300.0}]
				    },
				    {
				      "id": 2,
				      "cadastro": "2026-11-20T15:00:00.000+00:00",
				      "identificacao": "V-NOVEMBRO",
				      "cliente": {"id": 5, "nome": "José Bonifácio"},
				      "funcionario": {"id": 3, "nome": "Pedro Vendedor"},
				      "veiculo": {"id": 2, "placa": "TOY-2026"},
				      "servicos": [{"id": 2, "nome": "Balanceamento", "descricao": "Rodas", "valor": 30.0}],
				      "mercadorias": [{"id": 2, "nome": "Óleo 5W30", "descricao": "Sintético", "valor": 65.0}]
				    }
				  ]
				}
				""";

		String catalogoMercadoriasJson = """
				[
				  {"id": 1, "nome": "Roda Liga Leve", "quantidade": 30, "valor": 300.0}
				]
				""";

		mockServer.expect(requestTo("http://localhost:8080/empresa/1"))
				.andExpect(method(HttpMethod.GET))
				.andExpect(header("Authorization", tokenAdmin))
				.andRespond(withStatus(HttpStatus.FOUND)
						.contentType(MediaType.APPLICATION_JSON)
						.body(empresaJson));

		mockServer.expect(requestTo("http://localhost:8083/catalogo/empresa/1/mercadorias"))
				.andExpect(method(HttpMethod.GET))
				.andExpect(header("Authorization", tokenAdmin))
				.andRespond(withStatus(HttpStatus.OK)
						.contentType(MediaType.APPLICATION_JSON)
						.body(catalogoMercadoriasJson));

		mockMvc.perform(get("/vendas/empresa/1")
				.param("inicio", "2026-01-01")
				.param("fim", "2026-06-30")
				.header("Authorization", tokenAdmin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalVendasNoPeriodo").value(1))
				.andExpect(jsonPath("$.totalServicosVendidos").value(1))
				.andExpect(jsonPath("$.totalPecasVendidas").value(1))
				.andExpect(jsonPath("$.valorTotalGeral").value(350.0))
				.andExpect(jsonPath("$.catalogoConsultado").value(true))
				.andExpect(jsonPath("$.pecasVendidas[0].disponivelNoCatalogoAtual").value(true));

		mockServer.verify();
	}
}
