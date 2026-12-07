package com.autobots.funcionarios.jwt;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

public class AnalisadorJwt {
	private final String assinatura;
	private final String jwt;

	public AnalisadorJwt(String assinatura, String jwt) {
		this.assinatura = assinatura;
		this.jwt = jwt;
	}

	public Claims obterReivindicacoes() {
		try {
			return Jwts.parser().setSigningKey(assinatura.getBytes()).parseClaimsJws(jwt).getBody();
		} catch (Exception e) {
			return null;
		}
	}

	public String obterNomeUsuario(Claims reivindicacoes) {
		if (reivindicacoes != null) {
			return reivindicacoes.getSubject();
		}
		return null;
	}

	public List<String> obterRoles(Claims reivindicacoes) {
		List<String> roles = new ArrayList<>();
		if (reivindicacoes != null && reivindicacoes.get("roles") instanceof Collection<?>) {
			for (Object role : (Collection<?>) reivindicacoes.get("roles")) {
				if (role != null) {
					roles.add(role.toString());
				}
			}
		}
		return roles;
	}
}
