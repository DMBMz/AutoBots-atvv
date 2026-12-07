package com.autobots.automanager.filtros;

public class AnalisadorCabecalho {
	private String cabecalho;

	public AnalisadorCabecalho(String cabecalho) {
		this.cabecalho = cabecalho;
	}

	public String obterJwt() {
		if (cabecalho != null) {
			String[] partes = cabecalho.split(" ");
			if (partes.length >= 2) {
				return partes[1];
			}
		}
		return "";
	}
}
