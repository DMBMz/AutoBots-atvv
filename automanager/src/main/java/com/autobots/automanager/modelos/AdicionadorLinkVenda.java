package com.autobots.automanager.modelos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.stereotype.Component;

import com.autobots.automanager.controles.VendaControle;
import com.autobots.automanager.entidades.Venda;

@Component
public class AdicionadorLinkVenda implements AdicionadorLink<Venda> {

	@Autowired
	@Lazy
	private AdicionadorLinkMercadoria adicionadorLinkMercadoria;

	@Autowired
	@Lazy
	private AdicionadorLinkServico adicionadorLinkServico;

	@Override
	public void adicionarLink(List<Venda> lista) {
		for (Venda venda : lista) {
			if (venda.getId() != null) {
				long id = venda.getId();
				Link linkProprio = WebMvcLinkBuilder
						.linkTo(WebMvcLinkBuilder
								.methodOn(VendaControle.class)
								.obterVenda(id))
						.withSelfRel();
				venda.add(linkProprio);
			}
		}
	}

	@Override
	public void adicionarLink(Venda objeto) {
		Link linkColecao = WebMvcLinkBuilder
				.linkTo(WebMvcLinkBuilder
						.methodOn(VendaControle.class)
						.obterVendas())
				.withRel("vendas");
		objeto.add(linkColecao);

		if (objeto.getId() != null) {
			Link linkProprio = WebMvcLinkBuilder
					.linkTo(WebMvcLinkBuilder
							.methodOn(VendaControle.class)
							.obterVenda(objeto.getId()))
					.withSelfRel();
			objeto.add(linkProprio);
		}

		if (objeto.getMercadorias() != null && !objeto.getMercadorias().isEmpty() && adicionadorLinkMercadoria != null) {
			adicionadorLinkMercadoria.adicionarLink(objeto.getMercadorias());
		}
		if (objeto.getServicos() != null && !objeto.getServicos().isEmpty() && adicionadorLinkServico != null) {
			adicionadorLinkServico.adicionarLink(objeto.getServicos());
		}
	}
}

