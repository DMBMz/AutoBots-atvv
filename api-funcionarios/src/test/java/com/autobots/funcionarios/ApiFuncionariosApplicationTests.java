package com.autobots.funcionarios;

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
class ApiFuncionariosApplicationTests {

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
		mockMvc.perform(get("/funcionarios/empresa/1"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("Deve retornar 403 para usuário com perfil VENDEDOR")
	void deveNegarAcessoParaVendedor() throws Exception {
		String tokenVendedor = gerarToken("vendedor", List.of("ROLE_VENDEDOR"));
		mockMvc.perform(get("/funcionarios/empresa/1")
				.header("Authorization", tokenVendedor))
				.andExpect(status().isForbidden());
	}

	@Test
	@DisplayName("Deve retornar apenas funcionários (excluindo clientes) com perfis e dados completos")
	void deveListarFuncionariosPorEmpresa() throws Exception {
		String tokenGerente = gerarToken("gerente", List.of("ROLE_GERENTE"));

		String empresaJson = """
				{
				  "id": 1,
				  "razaoSocial": "Car service toyota ltda",
				  "nomeFantasia": "Toyota SP",
				  "usuarios": [
				    {
				      "id": 2,
				      "nome": "Carlos Silva",
				      "perfis": ["GERENTE"],
				      "documentos": [{"id": 1, "tipo": "CPF", "numero": "55566677788"}],
				      "telefones": [{"id": 2, "ddd": "011", "numero": "992223333"}],
				      "endereco": {"cidade": "São Paulo", "estado": "São Paulo"}
				    },
				    {
				      "id": 3,
				      "nome": "Dom Pedro Vendedor",
				      "perfis": ["VENDEDOR"]
				    },
				    {
				      "id": 4,
				      "nome": "Maria Leopoldina",
				      "perfis": ["CLIENTE"]
				    }
				  ]
				}
				""";

		mockServer.expect(requestTo("http://localhost:8080/empresa/1"))
				.andExpect(method(HttpMethod.GET))
				.andExpect(header("Authorization", tokenGerente))
				.andRespond(withStatus(HttpStatus.FOUND)
						.contentType(MediaType.APPLICATION_JSON)
						.body(empresaJson));

		mockMvc.perform(get("/funcionarios/empresa/1")
				.header("Authorization", tokenGerente))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.empresaId").value(1))
				.andExpect(jsonPath("$.totalFuncionarios").value(2))
				.andExpect(jsonPath("$.funcionarios[0].nome").value("Carlos Silva"))
				.andExpect(jsonPath("$.funcionarios[0].perfis[0]").value("GERENTE"))
				.andExpect(jsonPath("$.funcionarios[1].nome").value("Dom Pedro Vendedor"));

		mockServer.verify();
	}
}
