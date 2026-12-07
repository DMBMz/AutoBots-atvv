package com.autobots.vendas.modelos;

import java.util.Date;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

public final class ModelosVendas {
	private ModelosVendas() {
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class UsuarioResumoDto {
		private Long id;
		private String nome;
		private String nomeSocial;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class VeiculoResumoDto {
		private Long id;
		private String placa;
		private String modelo;
		private String tipo;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class ServicoDto {
		private Long id;
		private Date cadastro;
		private String nome;
		private String descricao;
		private double valor;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class MercadoriaDto {
		private Long id;
		private Date cadastro;
		private Date fabricao;
		private Date validade;
		private String nome;
		private String descricao;
		private long quantidade;
		private double valor;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class VendaDto {
		private Long id;
		private Date cadastro;
		private String identificacao;
		private UsuarioResumoDto cliente;
		private UsuarioResumoDto funcionario;
		private VeiculoResumoDto veiculo;
		private Set<ServicoDto> servicos;
		private Set<MercadoriaDto> mercadorias;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class EmpresaDto {
		private Long id;
		private String razaoSocial;
		private String nomeFantasia;
		private Set<VendaDto> vendas;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class CatalogoMercadoriaDto {
		private Long id;
		private String nome;
		private long quantidade;
		private double valor;
	}

	@Data
	public static class ItemServicoVendidoDto {
		private Long vendaId;
		private String identificacaoVenda;
		private Date dataVenda;
		private Long servicoId;
		private String nome;
		private String descricao;
		private double valor;
		private String clienteNome;
		private String funcionarioNome;
		private String veiculoPlaca;
	}

	@Data
	public static class ItemPecaVendidaDto {
		private Long vendaId;
		private String identificacaoVenda;
		private Date dataVenda;
		private Long mercadoriaId;
		private String nome;
		private String descricao;
		private double valor;
		private String clienteNome;
		private String funcionarioNome;
		private String veiculoPlaca;
		private Boolean disponivelNoCatalogoAtual;
	}

	@Data
	public static class RelatorioVendasPeriodoDto {
		private Long empresaId;
		private String razaoSocial;
		private String nomeFantasia;
		private String dataInicio;
		private String dataFim;
		private boolean catalogoConsultado;
		private int totalVendasNoPeriodo;
		private int totalServicosVendidos;
		private int totalPecasVendidas;
		private double valorTotalServicos;
		private double valorTotalPecas;
		private double valorTotalGeral;
		private List<ItemServicoVendidoDto> servicosVendidos;
		private List<ItemPecaVendidaDto> pecasVendidas;
	}
}
