package com.autobots.automanager.modelos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.stereotype.Component;

import com.autobots.automanager.controles.UsuarioControle;
import com.autobots.automanager.entidades.Usuario;

@Component
public class AdicionadorLinkUsuario implements AdicionadorLink<Usuario> {

	@Autowired
	@Lazy
	private AdicionadorLinkDocumento adicionadorLinkDocumento;

	@Autowired
	@Lazy
	private AdicionadorLinkEndereco adicionadorLinkEndereco;

	@Autowired
	@Lazy
	private AdicionadorLinkTelefone adicionadorLinkTelefone;

	@Autowired
	@Lazy
	private AdicionadorLinkEmail adicionadorLinkEmail;

	@Autowired
	@Lazy
	private AdicionadorLinkCredencial adicionadorLinkCredencial;

	@Autowired
	@Lazy
	private AdicionadorLinkMercadoria adicionadorLinkMercadoria;

	@Autowired
	@Lazy
	private AdicionadorLinkVeiculo adicionadorLinkVeiculo;

	@Autowired
	@Lazy
	private AdicionadorLinkVenda adicionadorLinkVenda;

	@Override
	public void adicionarLink(List<Usuario> lista) {
		for (Usuario usuario : lista) {
			if (usuario.getId() != null) {
				long id = usuario.getId();
				Link linkProprio = WebMvcLinkBuilder
						.linkTo(WebMvcLinkBuilder
								.methodOn(UsuarioControle.class)
								.obterUsuario(id))
						.withSelfRel();
				usuario.add(linkProprio);
			}
		}
	}

	@Override
	public void adicionarLink(Usuario objeto) {
		Link linkColecao = WebMvcLinkBuilder
				.linkTo(WebMvcLinkBuilder
						.methodOn(UsuarioControle.class)
						.obterUsuarios())
				.withRel("usuarios");
		objeto.add(linkColecao);

		if (objeto.getId() != null) {
			Link linkProprio = WebMvcLinkBuilder
					.linkTo(WebMvcLinkBuilder
							.methodOn(UsuarioControle.class)
							.obterUsuario(objeto.getId()))
					.withSelfRel();
			objeto.add(linkProprio);
		}

		if (objeto.getDocumentos() != null && !objeto.getDocumentos().isEmpty() && adicionadorLinkDocumento != null) {
			adicionadorLinkDocumento.adicionarLink(objeto.getDocumentos());
		}
		if (objeto.getEndereco() != null && adicionadorLinkEndereco != null) {
			adicionadorLinkEndereco.adicionarLink(objeto.getEndereco());
		}
		if (objeto.getTelefones() != null && !objeto.getTelefones().isEmpty() && adicionadorLinkTelefone != null) {
			adicionadorLinkTelefone.adicionarLink(objeto.getTelefones());
		}
		if (objeto.getEmails() != null && !objeto.getEmails().isEmpty() && adicionadorLinkEmail != null) {
			adicionadorLinkEmail.adicionarLink(objeto.getEmails());
		}
		if (objeto.getCredenciais() != null && !objeto.getCredenciais().isEmpty() && adicionadorLinkCredencial != null) {
			adicionadorLinkCredencial.adicionarLink(objeto.getCredenciais());
		}
		if (objeto.getMercadorias() != null && !objeto.getMercadorias().isEmpty() && adicionadorLinkMercadoria != null) {
			adicionadorLinkMercadoria.adicionarLink(objeto.getMercadorias());
		}
		if (objeto.getVeiculos() != null && !objeto.getVeiculos().isEmpty() && adicionadorLinkVeiculo != null) {
			adicionadorLinkVeiculo.adicionarLink(objeto.getVeiculos());
		}
		if (objeto.getVendas() != null && !objeto.getVendas().isEmpty() && adicionadorLinkVenda != null) {
			adicionadorLinkVenda.adicionarLink(objeto.getVendas());
		}
	}
}

