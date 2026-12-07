package com.autobots.automanager.modelos;

import org.springframework.stereotype.Component;

import com.autobots.automanager.entidades.Empresa;

@Component
public class EmpresaAtualizador {
	private StringVerificadorNulo verificador = new StringVerificadorNulo();
	private EnderecoAtualizador enderecoAtualizador = new EnderecoAtualizador();
	private TelefoneAtualizador telefoneAtualizador = new TelefoneAtualizador();
	private UsuarioAtualizador usuarioAtualizador = new UsuarioAtualizador();
	private MercadoriaAtualizador mercadoriaAtualizador = new MercadoriaAtualizador();
	private ServicoAtualizador servicoAtualizador = new ServicoAtualizador();
	private VendaAtualizador vendaAtualizador = new VendaAtualizador();

	private void atualizarDados(Empresa empresa, Empresa atualizacao) {
		if (!verificador.verificar(atualizacao.getRazaoSocial())) {
			empresa.setRazaoSocial(atualizacao.getRazaoSocial());
		}
		if (!verificador.verificar(atualizacao.getNomeFantasia())) {
			empresa.setNomeFantasia(atualizacao.getNomeFantasia());
		}
		if (atualizacao.getCadastro() != null) {
			empresa.setCadastro(atualizacao.getCadastro());
		}
	}

	public void atualizar(Empresa empresa, Empresa atualizacao) {
		atualizarDados(empresa, atualizacao);
		if (atualizacao.getEndereco() != null) {
			if (empresa.getEndereco() == null) {
				empresa.setEndereco(atualizacao.getEndereco());
			} else {
				enderecoAtualizador.atualizar(empresa.getEndereco(), atualizacao.getEndereco());
			}
		}
		if (atualizacao.getTelefones() != null && !atualizacao.getTelefones().isEmpty()) {
			telefoneAtualizador.atualizar(empresa.getTelefones(), atualizacao.getTelefones());
		}
		if (atualizacao.getUsuarios() != null && !atualizacao.getUsuarios().isEmpty()) {
			usuarioAtualizador.atualizar(empresa.getUsuarios(), atualizacao.getUsuarios());
		}
		if (atualizacao.getMercadorias() != null && !atualizacao.getMercadorias().isEmpty()) {
			mercadoriaAtualizador.atualizar(empresa.getMercadorias(), atualizacao.getMercadorias());
		}
		if (atualizacao.getServicos() != null && !atualizacao.getServicos().isEmpty()) {
			servicoAtualizador.atualizar(empresa.getServicos(), atualizacao.getServicos());
		}
		if (atualizacao.getVendas() != null && !atualizacao.getVendas().isEmpty()) {
			vendaAtualizador.atualizar(empresa.getVendas(), atualizacao.getVendas());
		}
	}
}

