package com.autobots.automanager.modelos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.stereotype.Component;

import com.autobots.automanager.controles.EmpresaControle;
import com.autobots.automanager.entidades.Empresa;

@Component
public class AdicionadorLinkEmpresa implements AdicionadorLink<Empresa> {

	@Autowired
	@Lazy
	private AdicionadorLinkEndereco adicionadorLinkEndereco;

	@Autowired
	@Lazy
	private AdicionadorLinkTelefone adicionadorLinkTelefone;

	@Autowired
	@Lazy
	private AdicionadorLinkUsuario adicionadorLinkUsuario;

	@Autowired
	@Lazy
	private AdicionadorLinkMercadoria adicionadorLinkMercadoria;

	@Autowired
	@Lazy
	private AdicionadorLinkServico adicionadorLinkServico;

	@Autowired
	@Lazy
	private AdicionadorLinkVenda adicionadorLinkVenda;

	@Override
	public void adicionarLink(List<Empresa> lista) {
		for (Empresa empresa : lista) {
			if (empresa.getId() != null) {
				long id = empresa.getId();
				Link linkProprio = WebMvcLinkBuilder
						.linkTo(WebMvcLinkBuilder
								.methodOn(EmpresaControle.class)
								.obterEmpresa(id))
						.withSelfRel();
				empresa.add(linkProprio);
			}
		}
	}

	@Override
	public void adicionarLink(Empresa objeto) {
		Link linkColecao = WebMvcLinkBuilder
				.linkTo(WebMvcLinkBuilder
						.methodOn(EmpresaControle.class)
						.obterEmpresas())
				.withRel("empresas");
		objeto.add(linkColecao);

		if (objeto.getId() != null) {
			Link linkProprio = WebMvcLinkBuilder
					.linkTo(WebMvcLinkBuilder
							.methodOn(EmpresaControle.class)
							.obterEmpresa(objeto.getId()))
					.withSelfRel();
			objeto.add(linkProprio);
		}

		if (objeto.getEndereco() != null && adicionadorLinkEndereco != null) {
			adicionadorLinkEndereco.adicionarLink(objeto.getEndereco());
		}
		if (objeto.getTelefones() != null && !objeto.getTelefones().isEmpty() && adicionadorLinkTelefone != null) {
			adicionadorLinkTelefone.adicionarLink(objeto.getTelefones());
		}
		if (objeto.getUsuarios() != null && !objeto.getUsuarios().isEmpty() && adicionadorLinkUsuario != null) {
			adicionadorLinkUsuario.adicionarLink(objeto.getUsuarios());
		}
		if (objeto.getMercadorias() != null && !objeto.getMercadorias().isEmpty() && adicionadorLinkMercadoria != null) {
			adicionadorLinkMercadoria.adicionarLink(objeto.getMercadorias());
		}
		if (objeto.getServicos() != null && !objeto.getServicos().isEmpty() && adicionadorLinkServico != null) {
			adicionadorLinkServico.adicionarLink(objeto.getServicos());
		}
		if (objeto.getVendas() != null && !objeto.getVendas().isEmpty() && adicionadorLinkVenda != null) {
			adicionadorLinkVenda.adicionarLink(objeto.getVendas());
		}
	}
}

