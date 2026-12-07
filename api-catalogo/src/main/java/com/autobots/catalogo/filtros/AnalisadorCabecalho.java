package com.autobots.catalogo.filtros;

public class AnalisadorCabecalho {
	private final String cabecalho;

	public AnalisadorCabecalho(String cabecalho) {
		this.cabecalho = cabecalho;
	}

	public String obterJwt() {
		return cabecalho.substring(7).trim();
	}
}
