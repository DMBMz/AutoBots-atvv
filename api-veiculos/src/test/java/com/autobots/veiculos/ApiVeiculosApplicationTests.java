package com.autobots.veiculos;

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
class ApiVeiculosApplicationTests {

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
		mockMvc.perform(get("/veiculos/empresa/1"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("Deve consolidar veículos atendidos e enriquecer proprietário via api-clientes")
	void deveListarVeiculosAtendidosComEnriquecimento() throws Exception {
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
				      "identificacao": "V-01",
				      "cliente": {"id": 4, "nome": "Maria Leopoldina"},
				      "veiculo": {"id": 1, "tipo": "SUV", "modelo": "corolla-cross", "placa": "ABC-0000"}
				    },
				    {
				      "id": 2,
				      "cadastro": "2026-05-10T15:00:00.000+00:00",
				      "identificacao": "V-02",
				      "cliente": {"id": 4, "nome": "Maria Leopoldina"},
				      "veiculo": {"id": 1, "tipo": "SUV", "modelo": "corolla-cross", "placa": "ABC-0000"}
				    }
				  ]
				}
				""";

		String clientesRespostaJson = """
				{
				  "empresaId": 1,
				  "clientes": [
				    {
				      "id": 4,
				      "nome": "Maria Leopoldina",
				      "nomeSocial": "Dona Leopoldina",
				      "documentos": [{"id": 1, "tipo": "CPF", "numero": "12584698533"}]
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

		mockServer.expect(requestTo("http://localhost:8081/clientes/empresa/1"))
				.andExpect(method(HttpMethod.GET))
				.andExpect(header("Authorization", tokenAdmin))
				.andRespond(withStatus(HttpStatus.OK)
						.contentType(MediaType.APPLICATION_JSON)
						.body(clientesRespostaJson));

		mockMvc.perform(get("/veiculos/empresa/1")
				.header("Authorization", tokenAdmin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalVeiculosAtendidos").value(1))
				.andExpect(jsonPath("$.apiClientesConsultada").value(true))
				.andExpect(jsonPath("$.veiculos[0].placa").value("ABC-0000"))
				.andExpect(jsonPath("$.veiculos[0].totalAtendimentos").value(2))
				.andExpect(jsonPath("$.veiculos[0].proprietario.documentos[0].numero").value("12584698533"));

		mockServer.verify();
	}
}
