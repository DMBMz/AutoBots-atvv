package com.autobots.clientes.modelos;

import java.util.Date;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

public final class ModelosClientes {
	private ModelosClientes() {
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class DocumentoDto {
		private Long id;
		private String tipo;
		private Date dataEmissao;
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
		private Long id;
		private String estado;
		private String cidade;
		private String bairro;
		private String rua;
		private String numero;
		private String codigoPostal;
		private String informacoesAdicionais;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class VeiculoResumoDto {
		private Long id;
		private String tipo;
		private String modelo;
		private String placa;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class ClienteDto {
		private Long id;
		private String nome;
		private String nomeSocial;
		private Set<String> perfis;
		private Set<DocumentoDto> documentos;
		private Set<TelefoneDto> telefones;
		private Set<EmailDto> emails;
		private EnderecoDto endereco;
		private Set<VeiculoResumoDto> veiculos;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class EmpresaDto {
		private Long id;
		private String razaoSocial;
		private String nomeFantasia;
		private Date cadastro;
		private EnderecoDto endereco;
		private Set<TelefoneDto> telefones;
		private Set<ClienteDto> usuarios;
	}

	@Data
	public static class ClientesPorEmpresaDto {
		private Long empresaId;
		private String razaoSocial;
		private String nomeFantasia;
		private int totalClientes;
		private List<ClienteDto> clientes;
	}
}
