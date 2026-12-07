package com.autobots.automanager.modelos;

import java.util.List;

import org.springframework.stereotype.Component;

import com.autobots.automanager.entidades.Telefone;
import com.autobots.automanager.entidades.Usuario;

@Component
public class TelefoneCadastrar {
	private StringVerificadorNulo verificadorNulo = new StringVerificadorNulo();

	public void cadastro(Usuario usuario, Telefone telefone) {
		if (telefone != null) {
			if (!verificadorNulo.verificar(telefone.getDdd()) && !verificadorNulo.verificar(telefone.getNumero())) {
				Telefone telefoneNovo = new Telefone();
				telefoneNovo.setDdd(telefone.getDdd());
				telefoneNovo.setNumero(telefone.getNumero());
				usuario.getTelefones().add(telefoneNovo);
			}
		}
	}

	public void cadastro(Usuario usuario, List<Telefone> telefones) {
		for (Telefone telefone : telefones) {
			cadastro(usuario, telefone);
		}
	}
}
