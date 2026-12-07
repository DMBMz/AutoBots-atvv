package com.autobots.automanager.modelos;

import java.util.Collection;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import com.autobots.automanager.entidades.Credencial;
import com.autobots.automanager.entidades.CredencialCodigoBarra;
import com.autobots.automanager.entidades.CredencialUsuarioSenha;

@Component
public class CredencialAtualizador {
	private StringVerificadorNulo verificador = new StringVerificadorNulo();
	private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

	public void atualizar(Credencial credencial, Credencial atualizacao) {
		if (atualizacao != null) {
			if (atualizacao.getCriacao() != null) {
				credencial.setCriacao(atualizacao.getCriacao());
			}
			if (atualizacao.getUltimoAcesso() != null) {
				credencial.setUltimoAcesso(atualizacao.getUltimoAcesso());
			}
			credencial.setInativo(atualizacao.isInativo());

			if (credencial instanceof CredencialUsuarioSenha && atualizacao instanceof CredencialUsuarioSenha) {
				CredencialUsuarioSenha destino = (CredencialUsuarioSenha) credencial;
				CredencialUsuarioSenha origem = (CredencialUsuarioSenha) atualizacao;
				if (!verificador.verificar(origem.getNomeUsuario())) {
					destino.setNomeUsuario(origem.getNomeUsuario());
				}
				if (!verificador.verificar(origem.getSenha())) {
					if (!origem.getSenha().startsWith("$2a$") && !origem.getSenha().startsWith("$2b$")) {
						destino.setSenha(encoder.encode(origem.getSenha()));
					} else {
						destino.setSenha(origem.getSenha());
					}
				}
			} else if (credencial instanceof CredencialCodigoBarra && atualizacao instanceof CredencialCodigoBarra) {
				CredencialCodigoBarra destino = (CredencialCodigoBarra) credencial;
				CredencialCodigoBarra origem = (CredencialCodigoBarra) atualizacao;
				if (origem.getCodigo() != 0) {
					destino.setCodigo(origem.getCodigo());
				}
			}
		}
	}

	public void atualizar(Collection<Credencial> credenciais, Collection<Credencial> atualizacoes) {
		for (Credencial atualizacao : atualizacoes) {
			for (Credencial credencial : credenciais) {
				if (atualizacao.getId() != null && atualizacao.getId().equals(credencial.getId())) {
					atualizar(credencial, atualizacao);
				}
			}
		}
	}
}

