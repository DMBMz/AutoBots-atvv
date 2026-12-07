package com.autobots.funcionarios.clientes;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.autobots.funcionarios.modelos.ModelosFuncionarios.EmpresaDto;

@Service
public class AutomanagerCliente {

	@Autowired
	private RestTemplate restTemplate;

	@Value("${automanager.url:http://localhost:8080}")
	private String automanagerUrl;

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
}
