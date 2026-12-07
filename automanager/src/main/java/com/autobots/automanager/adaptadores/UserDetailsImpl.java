package com.autobots.automanager.adaptadores;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.autobots.automanager.entidades.CredencialUsuarioSenha;
import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.enumeracoes.PerfilUsuario;

@SuppressWarnings("serial")
public class UserDetailsImpl implements UserDetails {

	private Usuario usuario;
	private CredencialUsuarioSenha credencial;

	public UserDetailsImpl(Usuario usuario, CredencialUsuarioSenha credencial) {
		this.usuario = usuario;
		this.credencial = credencial;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public CredencialUsuarioSenha getCredencial() {
		return credencial;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		Set<SimpleGrantedAuthority> autoridades = new HashSet<>();
		if (usuario != null && usuario.getPerfis() != null) {
			for (PerfilUsuario perfil : usuario.getPerfis()) {
				String nome = perfil.name();
				if (nome.startsWith("ROLE_")) {
					autoridades.add(new SimpleGrantedAuthority(nome));
					autoridades.add(new SimpleGrantedAuthority(nome.substring(5)));
					if (nome.equals("ROLE_ADMIN")) {
						autoridades.add(new SimpleGrantedAuthority("ROLE_ADMINISTRADOR"));
						autoridades.add(new SimpleGrantedAuthority("ADMINISTRADOR"));
					}
				} else {
					autoridades.add(new SimpleGrantedAuthority(nome));
					autoridades.add(new SimpleGrantedAuthority("ROLE_" + nome));
					if (nome.equals("ADMINISTRADOR")) {
						autoridades.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
						autoridades.add(new SimpleGrantedAuthority("ADMIN"));
					}
				}
			}
		}
		return autoridades;
	}

	@Override
	public String getPassword() {
		return credencial != null ? credencial.getSenha() : "";
	}

	@Override
	public String getUsername() {
		return credencial != null ? credencial.getNomeUsuario() : "";
	}

	@Override
	public boolean isAccountNonExpired() {
		return credencial != null ? !credencial.isInativo() : false;
	}

	@Override
	public boolean isAccountNonLocked() {
		return credencial != null ? !credencial.isInativo() : false;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return credencial != null ? !credencial.isInativo() : false;
	}

	@Override
	public boolean isEnabled() {
		return credencial != null ? !credencial.isInativo() : false;
	}
}
