package com.autobots.vendas.clientes;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.autobots.vendas.modelos.ModelosVendas.CatalogoMercadoriaDto;
import com.autobots.vendas.modelos.ModelosVendas.EmpresaDto;

@Service
public class IntegracaoVendasCliente {

	@Autowired
	private RestTemplate restTemplate;

	@Value("${automanager.url:http://localhost:8080}")
	private String automanagerUrl;

	@Value("${api.catalogo.url:http://localhost:8083}")
	private String apiCatalogoUrl;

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
	 * Comunicação inter-microsserviço: consulta o api-catalogo (8083) para verificar
	 * quais peças vendidas continuam disponíveis no estoque atual da loja.
	 * Em caso de indisponibilidade do api-catalogo, aplica fallback gracioso (Optional.empty()).
	 */
	public Optional<Set<Long>> buscarIdsMercadoriasDisponiveisNoCatalogo(Long empresaId, String authorizationHeader) {
		try {
			HttpHeaders headers = new HttpHeaders();
			headers.set("Authorization", authorizationHeader);
			HttpEntity<Void> entity = new HttpEntity<>(headers);

			ResponseEntity<CatalogoMercadoriaDto[]> resposta = restTemplate.exchange(
					apiCatalogoUrl + "/catalogo/empresa/" + empresaId + "/mercadorias",
					HttpMethod.GET,
					entity,
					CatalogoMercadoriaDto[].class);
			CatalogoMercadoriaDto[] corpo = resposta.getBody();
			Set<Long> ids = new HashSet<>();
			if (corpo != null) {
				for (CatalogoMercadoriaDto item : corpo) {
					if (item != null && item.getId() != null) {
						ids.add(item.getId());
					}
				}
			}
			return Optional.of(ids);
		} catch (Exception e) {
			return Optional.empty();
		}
	}
}
