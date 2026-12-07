package com.autobots.automanager.modelos;

import java.util.List;

import org.springframework.stereotype.Component;

import com.autobots.automanager.entidades.Empresa;
import com.autobots.automanager.entidades.Telefone;
import com.autobots.automanager.entidades.Usuario;

@Component
public class TelefoneRemovedor {

	public void remover(Usuario usuario, Telefone telefone) {
		if (telefone != null && telefone.getId() != null) {
			usuario.getTelefones().removeIf(t -> t.getId() != null && t.getId().equals(telefone.getId()));
		}
	}

	public void remover(Empresa empresa, Telefone telefone) {
		if (telefone != null && telefone.getId() != null) {
			empresa.getTelefones().removeIf(t -> t.getId() != null && t.getId().equals(telefone.getId()));
		}
	}

	public void remover(Usuario usuario, List<Telefone> telefones) {
		for (Telefone tel : telefones) {
			remover(usuario, tel);
		}
	}
}
