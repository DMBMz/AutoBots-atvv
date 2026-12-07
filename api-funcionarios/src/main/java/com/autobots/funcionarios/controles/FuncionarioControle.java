package com.autobots.funcionarios.controles;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import com.autobots.funcionarios.clientes.AutomanagerCliente;
import com.autobots.funcionarios.modelos.ModelosFuncionarios.EmpresaDto;
import com.autobots.funcionarios.modelos.ModelosFuncionarios.FuncionarioDto;
import com.autobots.funcionarios.modelos.ModelosFuncionarios.FuncionariosPorEmpresaDto;

@RestController
@RequestMapping("/funcionarios")
public class FuncionarioControle {

	private static final Set<String> PERFIS_FUNCIONARIO = Set.of(
			"ADMINISTRADOR", "ROLE_ADMIN", "ROLE_ADMINISTRADOR",
			"GERENTE", "ROLE_GERENTE",
			"VENDEDOR", "ROLE_VENDEDOR",
			"FUNCIONARIO", "ROLE_FUNCIONARIO");

	@Autowired
	private AutomanagerCliente automanagerCliente;

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@GetMapping("/empresa/{empresaId}")
	public ResponseEntity<?> listarFuncionariosPorEmpresa(
			@PathVariable Long empresaId,
			@RequestHeader("Authorization") String authorization) {
		try {
			EmpresaDto empresa = automanagerCliente.buscarEmpresa(empresaId, authorization);
			if (empresa == null) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(Map.of("erro", "Empresa não encontrada", "empresaId", empresaId));
			}
			return ResponseEntity.ok(montarResposta(empresa));
		} catch (HttpClientErrorException.NotFound e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("erro", "Empresa não encontrada", "empresaId", empresaId));
		} catch (HttpClientErrorException e) {
			return ResponseEntity.status(e.getStatusCode())
					.body(Map.of("erro", "Falha na autorização com o automanager", "detalhe", e.getStatusText()));
		} catch (ResourceAccessException e) {
			return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
					.body(Map.of("erro", "Serviço automanager indisponível no momento"));
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@GetMapping("/empresas")
	public ResponseEntity<?> listarFuncionariosTodasEmpresas(
			@RequestHeader("Authorization") String authorization) {
		try {
			List<EmpresaDto> empresas = automanagerCliente.buscarTodasEmpresas(authorization);
			List<FuncionariosPorEmpresaDto> resultado = empresas.stream()
					.sorted(Comparator.comparing(EmpresaDto::getId, Comparator.nullsLast(Comparator.naturalOrder())))
					.map(this::montarResposta)
					.collect(Collectors.toList());
			return ResponseEntity.ok(resultado);
		} catch (HttpClientErrorException.NotFound e) {
			return ResponseEntity.ok(new ArrayList<>());
		} catch (HttpClientErrorException e) {
			return ResponseEntity.status(e.getStatusCode())
					.body(Map.of("erro", "Falha na autorização com o automanager", "detalhe", e.getStatusText()));
		} catch (ResourceAccessException e) {
			return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
					.body(Map.of("erro", "Serviço automanager indisponível no momento"));
		}
	}

	private FuncionariosPorEmpresaDto montarResposta(EmpresaDto empresa) {
		List<FuncionarioDto> funcionarios = new ArrayList<>();
		if (empresa.getUsuarios() != null) {
			funcionarios = empresa.getUsuarios().stream()
					.filter(this::ehFuncionario)
					.sorted(Comparator.comparing(FuncionarioDto::getId, Comparator.nullsLast(Comparator.naturalOrder())))
					.collect(Collectors.toList());
		}

		FuncionariosPorEmpresaDto dto = new FuncionariosPorEmpresaDto();
		dto.setEmpresaId(empresa.getId());
		dto.setRazaoSocial(empresa.getRazaoSocial());
		dto.setNomeFantasia(empresa.getNomeFantasia());
		dto.setTotalFuncionarios(funcionarios.size());
		dto.setFuncionarios(funcionarios);
		return dto;
	}

	private boolean ehFuncionario(FuncionarioDto usuario) {
		if (usuario == null || usuario.getPerfis() == null) {
			return false;
		}
		return usuario.getPerfis().stream().anyMatch(PERFIS_FUNCIONARIO::contains);
	}
}
