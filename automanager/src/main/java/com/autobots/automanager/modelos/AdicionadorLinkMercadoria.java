package com.autobots.automanager.modelos;

import java.util.List;

import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.stereotype.Component;

import com.autobots.automanager.controles.MercadoriaControle;
import com.autobots.automanager.entidades.Mercadoria;

@Component
public class AdicionadorLinkMercadoria implements AdicionadorLink<Mercadoria> {

	@Override
	public void adicionarLink(List<Mercadoria> lista) {
		for (Mercadoria mercadoria : lista) {
			if (mercadoria.getId() != null) {
				long id = mercadoria.getId();
				Link linkProprio = WebMvcLinkBuilder
						.linkTo(WebMvcLinkBuilder
								.methodOn(MercadoriaControle.class)
								.obterMercadoria(id))
						.withSelfRel();
				mercadoria.add(linkProprio);
			}
		}
	}

	@Override
	public void adicionarLink(Mercadoria objeto) {
		Link linkColecao = WebMvcLinkBuilder
				.linkTo(WebMvcLinkBuilder
						.methodOn(MercadoriaControle.class)
						.obterMercadorias())
				.withRel("mercadorias");
		objeto.add(linkColecao);

		if (objeto.getId() != null) {
			Link linkProprio = WebMvcLinkBuilder
					.linkTo(WebMvcLinkBuilder
							.methodOn(MercadoriaControle.class)
							.obterMercadoria(objeto.getId()))
					.withSelfRel();
			objeto.add(linkProprio);
		}
	}
}

