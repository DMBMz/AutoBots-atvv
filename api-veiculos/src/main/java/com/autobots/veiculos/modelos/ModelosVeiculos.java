package com.autobots.veiculos.modelos;

import java.util.Date;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

public final class ModelosVeiculos {
	private ModelosVeiculos() {
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class DocumentoDto {
		private Long id;
		private String tipo;
		private String numero;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class TelefoneDto {
		private Long id;
		private String ddd;
		private String numero;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class EmailDto {
		private Long id;
		private String endereco;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class EnderecoDto {
		private String estado;
		private String cidade;
		private String bairro;
		private String rua;
		private String numero;
		private String codigoPostal;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class ProprietarioDto {
		private Long id;
		private String nome;
		private String nomeSocial;
		private Set<DocumentoDto> documentos;
		private Set<TelefoneDto> telefones;
		private Set<EmailDto> emails;
		private EnderecoDto endereco;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class VeiculoDto {
		private Long id;
		private String tipo;
		private String modelo;
		private String placa;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class VendaDto {
		private Long id;
		private Date cadastro;
		private String identificacao;
		private ProprietarioDto cliente;
		private VeiculoDto veiculo;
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
	public static class ClientesPorEmpresaRespostaDto {
		private Long empresaId;
		private List<ProprietarioDto> clientes;
	}

	@Data
	public static class AtendimentoResumoDto {
		private Long vendaId;
		private String identificacaoVenda;
		private Date dataAtendimento;
	}

	@Data
	public static class VeiculoAtendidoDto {
		private Long veiculoId;
		private String tipo;
		private String modelo;
		private String placa;
		private ProprietarioDto proprietario;
		private int totalAtendimentos;
		private List<AtendimentoResumoDto> atendimentos;
	}

	@Data
	public static class VeiculosPorEmpresaDto {
		private Long empresaId;
		private String razaoSocial;
		private String nomeFantasia;
		private boolean apiClientesConsultada;
		private int totalVeiculosAtendidos;
		private List<VeiculoAtendidoDto> veiculos;
	}
}
