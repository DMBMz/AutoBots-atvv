package com.autobots.automanager.modelos;

import java.util.List;

import org.springframework.stereotype.Component;

import com.autobots.automanager.entidades.Credencial;

@Component
public class CredencialSelecionador {
	public Credencial selecionar(List<Credencial> credenciais, long id) {
		Credencial selecionado = null;
		for (Credencial credencial : credenciais) {
			if (credencial.getId() != null && credencial.getId() == id) {
				selecionado = credencial;
			}
		}
		return selecionado;
	}
}

