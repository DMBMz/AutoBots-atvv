package com.autobots.veiculos.controles;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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

import com.autobots.veiculos.clientes.IntegracaoVeiculosCliente;
import com.autobots.veiculos.modelos.ModelosVeiculos.AtendimentoResumoDto;
import com.autobots.veiculos.modelos.ModelosVeiculos.EmpresaDto;
import com.autobots.veiculos.modelos.ModelosVeiculos.ProprietarioDto;
import com.autobots.veiculos.modelos.ModelosVeiculos.VeiculoAtendidoDto;
import com.autobots.veiculos.modelos.ModelosVeiculos.VeiculoDto;
import com.autobots.veiculos.modelos.ModelosVeiculos.VeiculosPorEmpresaDto;
import com.autobots.veiculos.modelos.ModelosVeiculos.VendaDto;

@RestController
@RequestMapping("/veiculos")
public class VeiculoAtendidoControle {

	@Autowired
	private IntegracaoVeiculosCliente integracaoCliente;

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@GetMapping("/empresa/{empresaId}")
	public ResponseEntity<?> listarVeiculosAtendidosPorEmpresa(
			@PathVariable Long empresaId,
			@RequestHeader("Authorization") String authorization) {
		try {
			EmpresaDto empresa = integracaoCliente.buscarEmpresa(empresaId, authorization);
			if (empresa == null) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(Map.of("erro", "Empresa não encontrada", "empresaId", empresaId));
			}
			Optional<Map<Long, ProprietarioDto>> clientesMap =
					integracaoCliente.buscarClientesEnriquecidos(empresaId, authorization);
			return ResponseEntity.ok(montarResposta(empresa, clientesMap));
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
	public ResponseEntity<?> listarVeiculosAtendidosTodasEmpresas(
			@RequestHeader("Authorization") String authorization) {
		try {
			List<EmpresaDto> empresas = integracaoCliente.buscarTodasEmpresas(authorization);
			List<VeiculosPorEmpresaDto> resultado = empresas.stream()
					.sorted(Comparator.comparing(EmpresaDto::getId, Comparator.nullsLast(Comparator.naturalOrder())))
					.map(emp -> {
						Optional<Map<Long, ProprietarioDto>> clientesMap = emp.getId() != null
								? integracaoCliente.buscarClientesEnriquecidos(emp.getId(), authorization)
								: Optional.empty();
						return montarResposta(emp, clientesMap);
					})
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

	private VeiculosPorEmpresaDto montarResposta(
			EmpresaDto empresa,
			Optional<Map<Long, ProprietarioDto>> clientesEnriquecidos) {

		Map<String, VeiculoAtendidoDto> porChave = new LinkedHashMap<>();

		if (empresa.getVendas() != null) {
			List<VendaDto> vendasOrdenadas = empresa.getVendas().stream()
					.sorted(Comparator.comparing(VendaDto::getCadastro, Comparator.nullsLast(Comparator.naturalOrder())))
					.collect(Collectors.toList());

			for (VendaDto venda : vendasOrdenadas) {
				VeiculoDto veiculo = venda.getVeiculo();
				if (veiculo == null) {
					continue;
				}
				String chave = veiculo.getId() != null
						? "ID-" + veiculo.getId()
						: "PLACA-" + (veiculo.getPlaca() != null ? veiculo.getPlaca() : venda.getId());

				VeiculoAtendidoDto atendido = porChave.computeIfAbsent(chave, k -> {
					VeiculoAtendidoDto dto = new VeiculoAtendidoDto();
					dto.setVeiculoId(veiculo.getId());
					dto.setTipo(veiculo.getTipo());
					dto.setModelo(veiculo.getModelo());
					dto.setPlaca(veiculo.getPlaca());
					dto.setAtendimentos(new ArrayList<>());
					return dto;
				});

				if (venda.getCliente() != null) {
					ProprietarioDto proprietario = venda.getCliente();
					if (clientesEnriquecidos.isPresent()
							&& proprietario.getId() != null
							&& clientesEnriquecidos.get().containsKey(proprietario.getId())) {
						proprietario = clientesEnriquecidos.get().get(proprietario.getId());
					}
					atendido.setProprietario(proprietario);
				}

				AtendimentoResumoDto resumo = new AtendimentoResumoDto();
				resumo.setVendaId(venda.getId());
				resumo.setIdentificacaoVenda(venda.getIdentificacao());
				resumo.setDataAtendimento(venda.getCadastro());
				atendido.getAtendimentos().add(resumo);
				atendido.setTotalAtendimentos(atendido.getAtendimentos().size());
			}
		}

		List<VeiculoAtendidoDto> lista = new ArrayList<>(porChave.values());
		lista.sort(Comparator.comparing(VeiculoAtendidoDto::getVeiculoId, Comparator.nullsLast(Comparator.naturalOrder())));

		VeiculosPorEmpresaDto resposta = new VeiculosPorEmpresaDto();
		resposta.setEmpresaId(empresa.getId());
		resposta.setRazaoSocial(empresa.getRazaoSocial());
		resposta.setNomeFantasia(empresa.getNomeFantasia());
		resposta.setApiClientesConsultada(clientesEnriquecidos.isPresent());
		resposta.setTotalVeiculosAtendidos(lista.size());
		resposta.setVeiculos(lista);
		return resposta;
	}
}
