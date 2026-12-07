package com.autobots.catalogo.modelos;

import java.util.Date;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

public final class ModelosCatalogo {
	private ModelosCatalogo() {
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
	public static class EmpresaDto {
		private Long id;
		private String razaoSocial;
		private String nomeFantasia;
		private Date cadastro;
		private Set<ServicoDto> servicos;
		private Set<MercadoriaDto> mercadorias;
	}

	@Data
	public static class CatalogoEmpresaDto {
		private Long empresaId;
		private String razaoSocial;
		private String nomeFantasia;
		private int totalServicosDisponiveis;
		private int totalMercadoriasDisponiveis;
		private List<ServicoDto> servicos;
		private List<MercadoriaDto> mercadorias;
	}
}
