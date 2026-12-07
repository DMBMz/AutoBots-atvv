package com.autobots.catalogo.controles;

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

import com.autobots.catalogo.clientes.AutomanagerCliente;
import com.autobots.catalogo.modelos.ModelosCatalogo.CatalogoEmpresaDto;
import com.autobots.catalogo.modelos.ModelosCatalogo.EmpresaDto;
import com.autobots.catalogo.modelos.ModelosCatalogo.MercadoriaDto;
import com.autobots.catalogo.modelos.ModelosCatalogo.ServicoDto;

@RestController
@RequestMapping("/catalogo")
public class CatalogoControle {

	@Autowired
	private AutomanagerCliente automanagerCliente;

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@GetMapping("/empresa/{empresaId}")
	public ResponseEntity<?> obterCatalogoPorEmpresa(
			@PathVariable Long empresaId,
			@RequestHeader("Authorization") String authorization) {
		try {
			EmpresaDto empresa = automanagerCliente.buscarEmpresa(empresaId, authorization);
			if (empresa == null) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(Map.of("erro", "Empresa não encontrada", "empresaId", empresaId));
			}
			return ResponseEntity.ok(montarCatalogo(empresa));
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
	public ResponseEntity<?> obterCatalogoTodasEmpresas(
			@RequestHeader("Authorization") String authorization) {
		try {
			List<EmpresaDto> empresas = automanagerCliente.buscarTodasEmpresas(authorization);
			List<CatalogoEmpresaDto> resultado = empresas.stream()
					.sorted(Comparator.comparing(EmpresaDto::getId, Comparator.nullsLast(Comparator.naturalOrder())))
					.map(this::montarCatalogo)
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

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@GetMapping("/empresa/{empresaId}/servicos")
	public ResponseEntity<?> listarServicosPorEmpresa(
			@PathVariable Long empresaId,
			@RequestHeader("Authorization") String authorization) {
		try {
			EmpresaDto empresa = automanagerCliente.buscarEmpresa(empresaId, authorization);
			if (empresa == null) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(Map.of("erro", "Empresa não encontrada", "empresaId", empresaId));
			}
			return ResponseEntity.ok(filtrarServicos(empresa));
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
	@GetMapping("/empresa/{empresaId}/mercadorias")
	public ResponseEntity<?> listarMercadoriasDisponiveisPorEmpresa(
			@PathVariable Long empresaId,
			@RequestHeader("Authorization") String authorization) {
		try {
			EmpresaDto empresa = automanagerCliente.buscarEmpresa(empresaId, authorization);
			if (empresa == null) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(Map.of("erro", "Empresa não encontrada", "empresaId", empresaId));
			}
			return ResponseEntity.ok(filtrarMercadoriasDisponiveis(empresa));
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

	private CatalogoEmpresaDto montarCatalogo(EmpresaDto empresa) {
		List<ServicoDto> servicos = filtrarServicos(empresa);
		List<MercadoriaDto> mercadorias = filtrarMercadoriasDisponiveis(empresa);

		CatalogoEmpresaDto dto = new CatalogoEmpresaDto();
		dto.setEmpresaId(empresa.getId());
		dto.setRazaoSocial(empresa.getRazaoSocial());
		dto.setNomeFantasia(empresa.getNomeFantasia());
		dto.setTotalServicosDisponiveis(servicos.size());
		dto.setTotalMercadoriasDisponiveis(mercadorias.size());
		dto.setServicos(servicos);
		dto.setMercadorias(mercadorias);
		return dto;
	}

	private List<ServicoDto> filtrarServicos(EmpresaDto empresa) {
		if (empresa.getServicos() == null) {
			return new ArrayList<>();
		}
		return empresa.getServicos().stream()
				.sorted(Comparator.comparing(ServicoDto::getId, Comparator.nullsLast(Comparator.naturalOrder())))
				.collect(Collectors.toList());
	}

	private List<MercadoriaDto> filtrarMercadoriasDisponiveis(EmpresaDto empresa) {
		if (empresa.getMercadorias() == null) {
			return new ArrayList<>();
		}
		return empresa.getMercadorias().stream()
				.filter(m -> m != null && m.getQuantidade() > 0)
				.sorted(Comparator.comparing(MercadoriaDto::getId, Comparator.nullsLast(Comparator.naturalOrder())))
				.collect(Collectors.toList());
	}
}
