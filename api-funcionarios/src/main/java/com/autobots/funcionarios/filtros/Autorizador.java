package com.autobots.funcionarios.filtros;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import com.autobots.funcionarios.jwt.ProvedorJwt;

public class Autorizador extends BasicAuthenticationFilter {

	private final ProvedorJwt provedorJwt;

	public Autorizador(AuthenticationManager gerenciadorAutenticacao, ProvedorJwt provedorJwt) {
		super(gerenciadorAutenticacao);
		this.provedorJwt = provedorJwt;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		String cabecalho = request.getHeader("Authorization");
		ValidadorCabecalho validador = new ValidadorCabecalho(cabecalho);
		if (validador.validar()) {
			String jwt = new AnalisadorCabecalho(cabecalho).obterJwt();
			if (provedorJwt.validarJwt(jwt)) {
				String nomeUsuario = provedorJwt.obterNomeUsuario(jwt);
				List<SimpleGrantedAuthority> autoridades = provedorJwt.obterRoles(jwt).stream()
						.map(SimpleGrantedAuthority::new)
						.collect(Collectors.toList());
				UsernamePasswordAuthenticationToken autenticacao =
						new UsernamePasswordAuthenticationToken(nomeUsuario, null, autoridades);
				SecurityContextHolder.getContext().setAuthentication(autenticacao);
			}
		}
		chain.doFilter(request, response);
	}
}
