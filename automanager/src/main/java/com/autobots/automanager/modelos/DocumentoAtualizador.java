package com.autobots.automanager.modelos;

import java.util.Collection;
import java.util.Date;

import org.springframework.stereotype.Component;

import com.autobots.automanager.entidades.Documento;

@Component
public class DocumentoAtualizador {
	private StringVerificadorNulo verificador = new StringVerificadorNulo();

	public void atualizar(Documento documento, Documento atualizacao) {
		if (atualizacao != null) {
			if (atualizacao.getTipo() != null) {
				documento.setTipo(atualizacao.getTipo());
			}
			if (atualizacao.getDataEmissao() != null) {
				documento.setDataEmissao(atualizacao.getDataEmissao());
			} else if (documento.getDataEmissao() == null) {
				documento.setDataEmissao(new Date());
			}
			if (!verificador.verificar(atualizacao.getNumero())) {
				documento.setNumero(atualizacao.getNumero());
			}
		}
	}

	public void atualizar(Collection<Documento> documentos, Collection<Documento> atualizacoes) {
		for (Documento atualizacao : atualizacoes) {
			for (Documento documento : documentos) {
				if (atualizacao.getId() != null && atualizacao.getId().equals(documento.getId())) {
					atualizar(documento, atualizacao);
				}
			}
		}
	}
}
