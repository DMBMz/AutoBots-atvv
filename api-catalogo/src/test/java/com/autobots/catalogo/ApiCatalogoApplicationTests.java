package com.autobots.catalogo;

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
class ApiCatalogoApplicationTests {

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
		mockMvc.perform(get("/catalogo/empresa/1"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("Deve retornar serviços e apenas mercadorias disponíveis (quantidade > 0)")
	void deveListarCatalogoDisponivelPorEmpresa() throws Exception {
		String tokenAdmin = gerarToken("admin", List.of("ROLE_ADMIN"));

		String empresaJson = """
				{
				  "id": 1,
				  "razaoSocial": "Car service toyota ltda",
				  "nomeFantasia": "Toyota SP",
				  "servicos": [
				    {"id": 1, "cadastro": "2026-01-05T15:00:00.000+00:00", "nome": "Alinhamento", "descricao": "Alinhamento 3D", "valor": 50.0}
				  ],
				  "mercadorias": [
				    {"id": 1, "cadastro": "2026-01-15T15:00:00.000+00:00", "nome": "Óleo 5W30", "descricao": "Sintético", "quantidade": 50, "valor": 65.0},
				    {"id": 2, "cadastro": "2026-01-20T15:00:00.000+00:00", "nome": "Filtro Esgotado", "descricao": "Sem estoque", "quantidade": 0, "valor": 120.0}
				  ]
				}
				""";

		mockServer.expect(requestTo("http://localhost:8080/empresa/1"))
				.andExpect(method(HttpMethod.GET))
				.andExpect(header("Authorization", tokenAdmin))
				.andRespond(withStatus(HttpStatus.FOUND)
						.contentType(MediaType.APPLICATION_JSON)
						.body(empresaJson));

		mockMvc.perform(get("/catalogo/empresa/1")
				.header("Authorization", tokenAdmin))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalServicosDisponiveis").value(1))
				.andExpect(jsonPath("$.totalMercadoriasDisponiveis").value(1))
				.andExpect(jsonPath("$.servicos[0].nome").value("Alinhamento"))
				.andExpect(jsonPath("$.mercadorias[0].nome").value("Óleo 5W30"))
				.andExpect(jsonPath("$.mercadorias[0].quantidade").value(50));

		mockServer.verify();
	}
}
