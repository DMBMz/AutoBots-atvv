package com.autobots.automanager.modelos;

import java.util.List;

import org.springframework.stereotype.Component;

import com.autobots.automanager.entidades.Documento;
import com.autobots.automanager.entidades.Usuario;

@Component
public class DocumentoRemovedor {

	public void remover(Usuario usuario, Documento documento) {
		if (documento != null && documento.getId() != null) {
			usuario.getDocumentos().removeIf(d -> d.getId() != null && d.getId().equals(documento.getId()));
		}
	}

	public void remover(Usuario usuario, List<Documento> documentos) {
		for (Documento doc : documentos) {
			remover(usuario, doc);
		}
	}
}
