package com.autobots.veiculos.clientes;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.autobots.veiculos.modelos.ModelosVeiculos.ClientesPorEmpresaRespostaDto;
import com.autobots.veiculos.modelos.ModelosVeiculos.EmpresaDto;
import com.autobots.veiculos.modelos.ModelosVeiculos.ProprietarioDto;

@Service
public class IntegracaoVeiculosCliente {

	@Autowired
	private RestTemplate restTemplate;

	@Value("${automanager.url:http://localhost:8080}")
	private String automanagerUrl;

	@Value("${api.clientes.url:http://localhost:8081}")
	private String apiClientesUrl;

	public EmpresaDto buscarEmpresa(Long empresaId, String authorizationHeader) {
		HttpHeaders headers = new HttpHeaders();
		headers.set("Authorization", authorizationHeader);
		HttpEntity<Void> entity = new HttpEntity<>(headers);

		ResponseEntity<EmpresaDto> resposta = restTemplate.exchange(
				automanagerUrl + "/empresa/" + empresaId,
				HttpMethod.GET,
				entity,
				EmpresaDto.class);
		return resposta.getBody();
	}

	public List<EmpresaDto> buscarTodasEmpresas(String authorizationHeader) {
		HttpHeaders headers = new HttpHeaders();
		headers.set("Authorization", authorizationHeader);
		HttpEntity<Void> entity = new HttpEntity<>(headers);

		ResponseEntity<EmpresaDto[]> resposta = restTemplate.exchange(
				automanagerUrl + "/empresas",
				HttpMethod.GET,
				entity,
				EmpresaDto[].class);
		EmpresaDto[] corpo = resposta.getBody();
		return corpo != null ? Arrays.asList(corpo) : Collections.emptyList();
	}

	/**
	 * Comunicação inter-microsserviço: consulta o api-clientes (8081) para obter
	 * dados completos dos proprietários dos veículos atendidos na loja.
	 * Em caso de indisponibilidade, aplica fallback para os dados do cliente vindos do automanager.
	 */
	public Optional<Map<Long, ProprietarioDto>> buscarClientesEnriquecidos(Long empresaId, String authorizationHeader) {
		try {
			HttpHeaders headers = new HttpHeaders();
			headers.set("Authorization", authorizationHeader);
			HttpEntity<Void> entity = new HttpEntity<>(headers);

			ResponseEntity<ClientesPorEmpresaRespostaDto> resposta = restTemplate.exchange(
					apiClientesUrl + "/clientes/empresa/" + empresaId,
					HttpMethod.GET,
					entity,
					ClientesPorEmpresaRespostaDto.class);
			ClientesPorEmpresaRespostaDto corpo = resposta.getBody();
			Map<Long, ProprietarioDto> mapa = new HashMap<>();
			if (corpo != null && corpo.getClientes() != null) {
				for (ProprietarioDto cliente : corpo.getClientes()) {
					if (cliente != null && cliente.getId() != null) {
						mapa.put(cliente.getId(), cliente);
					}
				}
			}
			return Optional.of(mapa);
		} catch (Exception e) {
			return Optional.empty();
		}
	}
}
