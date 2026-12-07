package com.autobots.funcionarios.jwt;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import lombok.Data;

@Data
@Component
public class ProvedorJwt {
	@Value("${jwt.secret:VKF.x8zKYvfnK%G(F[B/}")
	private String assinatura;

	public boolean validarJwt(String jwt) {
		AnalisadorJwt analisador = new AnalisadorJwt(assinatura, jwt);
		ValidadorJwt validador = new ValidadorJwt();
		return validador.validar(analisador.obterReivindicacoes());
	}

	public String obterNomeUsuario(String jwt) {
		AnalisadorJwt analisador = new AnalisadorJwt(assinatura, jwt);
		Claims claims = analisador.obterReivindicacoes();
		return analisador.obterNomeUsuario(claims);
	}

	public List<String> obterRoles(String jwt) {
		AnalisadorJwt analisador = new AnalisadorJwt(assinatura, jwt);
		Claims claims = analisador.obterReivindicacoes();
		return analisador.obterRoles(claims);
	}
}
