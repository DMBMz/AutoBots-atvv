package com.autobots.automanager.filtros;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.autobots.automanager.jwt.ProvedorJwt;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Autenticador extends UsernamePasswordAuthenticationFilter {

	private AuthenticationManager gerenciadorAutenticacao;
	private ProvedorJwt provedorJwt;

	public Autenticador(AuthenticationManager gerenciadorAutenticacao, ProvedorJwt provedorJwt) {
		this.gerenciadorAutenticacao = gerenciadorAutenticacao;
		this.provedorJwt = provedorJwt;
	}

	@Override
	public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
			throws AuthenticationException {
		String nomeUsuario = "";
		String senha = "";
		try {
			JsonNode node = new ObjectMapper().readTree(request.getInputStream());
			if (node != null) {
				if (node.has("nomeUsuario")) {
					nomeUsuario = node.get("nomeUsuario").asText();
				} else if (node.has("username")) {
					nomeUsuario = node.get("username").asText();
				}
				if (node.has("senha")) {
					senha = node.get("senha").asText();
				} else if (node.has("password")) {
					senha = node.get("password").asText();
				}
			}
		} catch (IOException e) {
			nomeUsuario = "";
			senha = "";
		}
		UsernamePasswordAuthenticationToken dadosAutenticacao = new UsernamePasswordAuthenticationToken(
				nomeUsuario, senha, new ArrayList<>());
		return gerenciadorAutenticacao.authenticate(dadosAutenticacao);
	}

	@Override
	protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain,
			Authentication autenticacao) throws IOException, ServletException {
		UserDetails usuario = (UserDetails) autenticacao.getPrincipal();
		String nomeUsuario = usuario.getUsername();
		List<String> roles = usuario.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.collect(Collectors.toList());
		String jwt = provedorJwt.proverJwt(nomeUsuario, roles);
		response.addHeader("Authorization", "Bearer " + jwt);
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write("{\"token\": \"" + jwt + "\", \"tipo\": \"Bearer\"}");
	}

	@Override
	protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException failed) throws IOException, ServletException {
		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write("{\"status\": 401, \"erro\": \"Nao autorizado\", \"mensagem\": \"Credenciais invalidas ou usuario inativo\"}");
	}
}
