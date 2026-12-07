package com.autobots.automanager.modelos;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Component;

import com.autobots.automanager.entidades.Documento;
import com.autobots.automanager.entidades.Usuario;

@Component
public class DocumentoCadastrador {
	private StringVerificadorNulo verificadorNulo = new StringVerificadorNulo();

	public void cadastro(Usuario usuario, Documento documento) {
		if (documento != null) {
			if (documento.getTipo() != null && !verificadorNulo.verificar(documento.getNumero())) {
				Documento documentoNovo = new Documento();
				documentoNovo.setTipo(documento.getTipo());
				documentoNovo.setDataEmissao(
						documento.getDataEmissao() != null ? documento.getDataEmissao() : new Date());
				documentoNovo.setNumero(documento.getNumero());
				usuario.getDocumentos().add(documentoNovo);
			}
		}
	}

	public void cadastro(Usuario usuario, List<Documento> documentos) {
		for (Documento documento : documentos) {
			cadastro(usuario, documento);
		}
	}
}
