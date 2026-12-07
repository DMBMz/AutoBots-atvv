package com.autobots.automanager.jwt;

import java.util.Collection;
import java.util.Collections;
import java.util.Date;

import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

public class GeradorJwt {
	private String assinatura;
	private Date expiracao;

	public GeradorJwt(String assinatura, long duracao) {
		this.assinatura = assinatura;
		this.expiracao = new Date(System.currentTimeMillis() + duracao);
	}

	public String gerarJwt(String nomeUsuario) {
		return gerarJwt(nomeUsuario, Collections.emptyList());
	}

	public String gerarJwt(String nomeUsuario, Collection<String> roles) {
		JwtBuilder builder = Jwts.builder()
				.setSubject(nomeUsuario)
				.setIssuedAt(new Date())
				.setExpiration(this.expiracao);
		if (roles != null && !roles.isEmpty()) {
			builder.claim("roles", roles);
		}
		return builder
				.signWith(SignatureAlgorithm.HS512, this.assinatura.getBytes())
				.compact();
	}
}
