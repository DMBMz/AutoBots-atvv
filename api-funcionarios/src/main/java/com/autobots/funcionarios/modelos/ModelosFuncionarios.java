package com.autobots.funcionarios.modelos;

import java.util.Date;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

public final class ModelosFuncionarios {
	private ModelosFuncionarios() {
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
	public static class FuncionarioDto {
		private Long id;
		private String nome;
		private String nomeSocial;
		private Set<String> perfis;
		private Set<DocumentoDto> documentos;
		private Set<TelefoneDto> telefones;
		private Set<EmailDto> emails;
		private EnderecoDto endereco;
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
		private Set<FuncionarioDto> usuarios;
	}

	@Data
	public static class FuncionariosPorEmpresaDto {
		private Long empresaId;
		private String razaoSocial;
		private String nomeFantasia;
		private int totalFuncionarios;
		private List<FuncionarioDto> funcionarios;
	}
}
