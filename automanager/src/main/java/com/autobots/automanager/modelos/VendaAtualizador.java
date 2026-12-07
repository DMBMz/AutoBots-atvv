package com.autobots.automanager.modelos;

import java.util.Collection;

import org.springframework.stereotype.Component;

import com.autobots.automanager.entidades.Venda;

@Component
public class VendaAtualizador {
	private StringVerificadorNulo verificador = new StringVerificadorNulo();
	private MercadoriaAtualizador mercadoriaAtualizador = new MercadoriaAtualizador();
	private ServicoAtualizador servicoAtualizador = new ServicoAtualizador();

	public void atualizar(Venda venda, Venda atualizacao) {
		if (atualizacao != null) {
			if (atualizacao.getCadastro() != null) {
				venda.setCadastro(atualizacao.getCadastro());
			}
			if (!verificador.verificar(atualizacao.getIdentificacao())) {
				venda.setIdentificacao(atualizacao.getIdentificacao());
			}
			if (atualizacao.getCliente() != null) {
				venda.setCliente(atualizacao.getCliente());
			}
			if (atualizacao.getFuncionario() != null) {
				venda.setFuncionario(atualizacao.getFuncionario());
			}
			if (atualizacao.getVeiculo() != null) {
				venda.setVeiculo(atualizacao.getVeiculo());
			}
			if (atualizacao.getMercadorias() != null && !atualizacao.getMercadorias().isEmpty()) {
				mercadoriaAtualizador.atualizar(venda.getMercadorias(), atualizacao.getMercadorias());
			}
			if (atualizacao.getServicos() != null && !atualizacao.getServicos().isEmpty()) {
				servicoAtualizador.atualizar(venda.getServicos(), atualizacao.getServicos());
			}
		}
	}

	public void atualizar(Collection<Venda> vendas, Collection<Venda> atualizacoes) {
		for (Venda atualizacao : atualizacoes) {
			for (Venda venda : vendas) {
				if (atualizacao.getId() != null && atualizacao.getId().equals(venda.getId())) {
					atualizar(venda, atualizacao);
				}
			}
		}
	}
}

