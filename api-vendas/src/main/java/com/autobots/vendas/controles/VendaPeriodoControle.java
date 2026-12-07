package com.autobots.vendas.controles;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import com.autobots.vendas.clientes.IntegracaoVendasCliente;
import com.autobots.vendas.modelos.ModelosVendas.EmpresaDto;
import com.autobots.vendas.modelos.ModelosVendas.ItemPecaVendidaDto;
import com.autobots.vendas.modelos.ModelosVendas.ItemServicoVendidoDto;
import com.autobots.vendas.modelos.ModelosVendas.MercadoriaDto;
import com.autobots.vendas.modelos.ModelosVendas.RelatorioVendasPeriodoDto;
import com.autobots.vendas.modelos.ModelosVendas.ServicoDto;
import com.autobots.vendas.modelos.ModelosVendas.VendaDto;

@RestController
@RequestMapping("/vendas")
public class VendaPeriodoControle {

	@Autowired
	private IntegracaoVendasCliente integracaoCliente;

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@GetMapping("/empresa/{empresaId}")
	public ResponseEntity<?> listarItensVendidosPorEmpresaNoPeriodo(
			@PathVariable Long empresaId,
			@RequestParam(required = false) String inicio,
			@RequestParam(required = false) String fim,
			@RequestHeader("Authorization") String authorization) {
		LocalDate dataInicio;
		LocalDate dataFim;
		try {
			dataInicio = parseData(inicio);
			dataFim = parseData(fim);
		} catch (DateTimeParseException e) {
			return ResponseEntity.badRequest()
					.body(Map.of("erro", "Formato de data inválido. Utilize yyyy-MM-dd (ex: 2026-01-01)"));
		}

		if (dataInicio != null && dataFim != null && dataInicio.isAfter(dataFim)) {
			return ResponseEntity.badRequest()
					.body(Map.of("erro", "A data 'inicio' não pode ser posterior à data 'fim'"));
		}

		try {
			EmpresaDto empresa = integracaoCliente.buscarEmpresa(empresaId, authorization);
			if (empresa == null) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(Map.of("erro", "Empresa não encontrada", "empresaId", empresaId));
			}
			Optional<Set<Long>> catalogoIds = integracaoCliente
					.buscarIdsMercadoriasDisponiveisNoCatalogo(empresaId, authorization);
			return ResponseEntity.ok(montarRelatorio(empresa, dataInicio, dataFim, catalogoIds));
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
	public ResponseEntity<?> listarItensVendidosTodasEmpresasNoPeriodo(
			@RequestParam(required = false) String inicio,
			@RequestParam(required = false) String fim,
			@RequestHeader("Authorization") String authorization) {
		LocalDate dataInicio;
		LocalDate dataFim;
		try {
			dataInicio = parseData(inicio);
			dataFim = parseData(fim);
		} catch (DateTimeParseException e) {
			return ResponseEntity.badRequest()
					.body(Map.of("erro", "Formato de data inválido. Utilize yyyy-MM-dd (ex: 2026-01-01)"));
		}

		if (dataInicio != null && dataFim != null && dataInicio.isAfter(dataFim)) {
			return ResponseEntity.badRequest()
					.body(Map.of("erro", "A data 'inicio' não pode ser posterior à data 'fim'"));
		}

		try {
			List<EmpresaDto> empresas = integracaoCliente.buscarTodasEmpresas(authorization);
			List<RelatorioVendasPeriodoDto> relatorios = empresas.stream()
					.sorted(Comparator.comparing(EmpresaDto::getId, Comparator.nullsLast(Comparator.naturalOrder())))
					.map(emp -> {
						Optional<Set<Long>> catalogoIds = emp.getId() != null
								? integracaoCliente.buscarIdsMercadoriasDisponiveisNoCatalogo(emp.getId(), authorization)
								: Optional.empty();
						return montarRelatorio(emp, dataInicio, dataFim, catalogoIds);
					})
					.collect(Collectors.toList());
			return ResponseEntity.ok(relatorios);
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

	private LocalDate parseData(String texto) {
		if (texto == null || texto.isBlank()) {
			return null;
		}
		return LocalDate.parse(texto.trim());
	}

	private RelatorioVendasPeriodoDto montarRelatorio(
			EmpresaDto empresa,
			LocalDate inicio,
			LocalDate fim,
			Optional<Set<Long>> mercadoriasDisponiveisNoCatalogo) {

		List<ItemServicoVendidoDto> servicosVendidos = new ArrayList<>();
		List<ItemPecaVendidaDto> pecasVendidas = new ArrayList<>();
		int totalVendas = 0;
		double valorServicos = 0.0;
		double valorPecas = 0.0;

		if (empresa.getVendas() != null) {
			List<VendaDto> vendasOrdenadas = empresa.getVendas().stream()
					.filter(v -> estaNoPeriodo(v.getCadastro(), inicio, fim))
					.sorted(Comparator.comparing(VendaDto::getCadastro, Comparator.nullsLast(Comparator.naturalOrder())))
					.collect(Collectors.toList());

			totalVendas = vendasOrdenadas.size();

			for (VendaDto venda : vendasOrdenadas) {
				String clienteNome = venda.getCliente() != null ? venda.getCliente().getNome() : null;
				String funcionarioNome = venda.getFuncionario() != null ? venda.getFuncionario().getNome() : null;
				String veiculoPlaca = venda.getVeiculo() != null ? venda.getVeiculo().getPlaca() : null;

				if (venda.getServicos() != null) {
					for (ServicoDto servico : venda.getServicos()) {
						ItemServicoVendidoDto item = new ItemServicoVendidoDto();
						item.setVendaId(venda.getId());
						item.setIdentificacaoVenda(venda.getIdentificacao());
						item.setDataVenda(venda.getCadastro());
						item.setServicoId(servico.getId());
						item.setNome(servico.getNome());
						item.setDescricao(servico.getDescricao());
						item.setValor(servico.getValor());
						item.setClienteNome(clienteNome);
						item.setFuncionarioNome(funcionarioNome);
						item.setVeiculoPlaca(veiculoPlaca);
						servicosVendidos.add(item);
						valorServicos += servico.getValor();
					}
				}

				if (venda.getMercadorias() != null) {
					for (MercadoriaDto mercadoria : venda.getMercadorias()) {
						ItemPecaVendidaDto item = new ItemPecaVendidaDto();
						item.setVendaId(venda.getId());
						item.setIdentificacaoVenda(venda.getIdentificacao());
						item.setDataVenda(venda.getCadastro());
						item.setMercadoriaId(mercadoria.getId());
						item.setNome(mercadoria.getNome());
						item.setDescricao(mercadoria.getDescricao());
						item.setValor(mercadoria.getValor());
						item.setClienteNome(clienteNome);
						item.setFuncionarioNome(funcionarioNome);
						item.setVeiculoPlaca(veiculoPlaca);
						if (mercadoriasDisponiveisNoCatalogo.isPresent()) {
							item.setDisponivelNoCatalogoAtual(
									mercadoria.getId() != null && mercadoriasDisponiveisNoCatalogo.get().contains(mercadoria.getId()));
						}
						pecasVendidas.add(item);
						valorPecas += mercadoria.getValor();
					}
				}
			}
		}

		RelatorioVendasPeriodoDto relatorio = new RelatorioVendasPeriodoDto();
		relatorio.setEmpresaId(empresa.getId());
		relatorio.setRazaoSocial(empresa.getRazaoSocial());
		relatorio.setNomeFantasia(empresa.getNomeFantasia());
		relatorio.setDataInicio(inicio != null ? inicio.toString() : "sem limite inicial");
		relatorio.setDataFim(fim != null ? fim.toString() : "sem limite final");
		relatorio.setCatalogoConsultado(mercadoriasDisponiveisNoCatalogo.isPresent());
		relatorio.setTotalVendasNoPeriodo(totalVendas);
		relatorio.setTotalServicosVendidos(servicosVendidos.size());
		relatorio.setTotalPecasVendidas(pecasVendidas.size());
		relatorio.setValorTotalServicos(valorServicos);
		relatorio.setValorTotalPecas(valorPecas);
		relatorio.setValorTotalGeral(valorServicos + valorPecas);
		relatorio.setServicosVendidos(servicosVendidos);
		relatorio.setPecasVendidas(pecasVendidas);
		return relatorio;
	}

	private boolean estaNoPeriodo(Date dataVenda, LocalDate inicio, LocalDate fim) {
		if (dataVenda == null) {
			return inicio == null && fim == null;
		}
		LocalDate diaVenda = dataVenda.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		if (inicio != null && diaVenda.isBefore(inicio)) {
			return false;
		}
		if (fim != null && diaVenda.isAfter(fim)) {
			return false;
		}
		return true;
	}
}
