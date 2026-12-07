package com.autobots.clientes.controles;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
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

import com.autobots.clientes.clientes.AutomanagerCliente;
import com.autobots.clientes.modelos.ModelosClientes.ClienteDto;
import com.autobots.clientes.modelos.ModelosClientes.ClientesPorEmpresaDto;
import com.autobots.clientes.modelos.ModelosClientes.EmpresaDto;

@RestController
@RequestMapping("/clientes")
public class ClienteControle {

	@Autowired
	private AutomanagerCliente automanagerCliente;

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@GetMapping("/empresa/{empresaId}")
	public ResponseEntity<?> listarClientesPorEmpresa(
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
	public ResponseEntity<?> listarClientesTodasEmpresas(
			@RequestHeader("Authorization") String authorization) {
		try {
			List<EmpresaDto> empresas = automanagerCliente.buscarTodasEmpresas(authorization);
			List<ClientesPorEmpresaDto> resultado = empresas.stream()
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

	private ClientesPorEmpresaDto montarResposta(EmpresaDto empresa) {
		List<ClienteDto> clientes = new ArrayList<>();
		if (empresa.getUsuarios() != null) {
			clientes = empresa.getUsuarios().stream()
					.filter(this::ehCliente)
					.sorted(Comparator.comparing(ClienteDto::getId, Comparator.nullsLast(Comparator.naturalOrder())))
					.collect(Collectors.toList());
		}

		ClientesPorEmpresaDto dto = new ClientesPorEmpresaDto();
		dto.setEmpresaId(empresa.getId());
		dto.setRazaoSocial(empresa.getRazaoSocial());
		dto.setNomeFantasia(empresa.getNomeFantasia());
		dto.setTotalClientes(clientes.size());
		dto.setClientes(clientes);
		return dto;
	}

	private boolean ehCliente(ClienteDto usuario) {
		if (usuario == null || usuario.getPerfis() == null) {
			return false;
		}
		return usuario.getPerfis().contains("CLIENTE") || usuario.getPerfis().contains("ROLE_CLIENTE");
	}
}
