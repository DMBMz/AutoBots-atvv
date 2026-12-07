package com.autobots.automanager.seguranca;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.autobots.automanager.adaptadores.UserDetailsImpl;
import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.entidades.Venda;
import com.autobots.automanager.enumeracoes.PerfilUsuario;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import com.autobots.automanager.repositorios.VendaRepositorio;

@Component("autorizadorRegras")
public class AutorizadorRegras {

	@Autowired
	private UsuarioRepositorio usuarioRepositorio;

	@Autowired
	private VendaRepositorio vendaRepositorio;

	public Authentication getAuthentication() {
		return SecurityContextHolder.getContext().getAuthentication();
	}

	public Usuario getUsuarioAutenticado() {
		return getUsuarioAutenticado(getAuthentication());
	}

	public Usuario getUsuarioAutenticado(Authentication auth) {
		if (auth != null && auth.getPrincipal() instanceof UserDetailsImpl) {
			return ((UserDetailsImpl) auth.getPrincipal()).getUsuario();
		}
		return null;
	}

	public boolean isAdmin() {
		return isAdmin(getAuthentication());
	}

	public boolean isAdmin(Authentication auth) {
		Usuario user = getUsuarioAutenticado(auth);
		return user != null && possuiPerfil(user, PerfilUsuario.ADMINISTRADOR, PerfilUsuario.ROLE_ADMIN);
	}

	public boolean isGerente() {
		return isGerente(getAuthentication());
	}

	public boolean isGerente(Authentication auth) {
		Usuario user = getUsuarioAutenticado(auth);
		return user != null && possuiPerfil(user, PerfilUsuario.GERENTE, PerfilUsuario.ROLE_GERENTE);
	}

	public boolean isVendedor() {
		return isVendedor(getAuthentication());
	}

	public boolean isVendedor(Authentication auth) {
		Usuario user = getUsuarioAutenticado(auth);
		return user != null && possuiPerfil(user, PerfilUsuario.VENDEDOR, PerfilUsuario.ROLE_VENDEDOR);
	}

	public boolean isCliente() {
		return isCliente(getAuthentication());
	}

	public boolean isCliente(Authentication auth) {
		Usuario user = getUsuarioAutenticado(auth);
		return user != null && possuiPerfil(user, PerfilUsuario.CLIENTE, PerfilUsuario.ROLE_CLIENTE);
	}

	public boolean usuarioEhAdmin(Usuario usuario) {
		return usuario != null && possuiPerfil(usuario, PerfilUsuario.ADMINISTRADOR, PerfilUsuario.ROLE_ADMIN);
	}

	public boolean usuarioEhGerente(Usuario usuario) {
		return usuario != null && possuiPerfil(usuario, PerfilUsuario.GERENTE, PerfilUsuario.ROLE_GERENTE);
	}

	public boolean usuarioEhVendedor(Usuario usuario) {
		return usuario != null && possuiPerfil(usuario, PerfilUsuario.VENDEDOR, PerfilUsuario.ROLE_VENDEDOR);
	}

	public boolean usuarioEhCliente(Usuario usuario) {
		return usuario != null && possuiPerfil(usuario, PerfilUsuario.CLIENTE, PerfilUsuario.ROLE_CLIENTE);
	}

	public boolean possuiPerfil(Usuario usuario, PerfilUsuario... perfisBuscados) {
		if (usuario == null || usuario.getPerfis() == null) {
			return false;
		}
		for (PerfilUsuario buscado : perfisBuscados) {
			if (usuario.getPerfis().contains(buscado)) {
				return true;
			}
		}
		return false;
	}

	public boolean ehMesmoUsuario(Long usuarioId) {
		return ehMesmoUsuario(getAuthentication(), usuarioId);
	}

	public boolean ehMesmoUsuario(Authentication auth, Long usuarioId) {
		Usuario aut = getUsuarioAutenticado(auth);
		return aut != null && aut.getId() != null && aut.getId().equals(usuarioId);
	}

	/*
	 * Regras de Usuário:
	 * - Administrador: Todas as operações de CRUD na aplicação, incluindo adicionar ou remover administradores.
	 * - Gerente: Todas as operações de CRUD sobre usuários gerente, vendedor e cliente (NÃO administrador).
	 * - Vendedor: Todas as operações de CRUD sobre usuários cliente, e leitura do próprio perfil.
	 * - Cliente: Leitura do seu próprio cadastro.
	 */

	public boolean podeLerUsuario(Long usuarioId) {
		return podeLerUsuario(getAuthentication(), usuarioId);
	}

	public boolean podeLerUsuario(Authentication auth, Long usuarioId) {
		if (isAdmin(auth)) {
			return true;
		}
		if (isGerente(auth)) {
			Usuario alvo = buscarUsuario(usuarioId);
			return alvo != null && !usuarioEhAdmin(alvo);
		}
		if (isVendedor(auth)) {
			if (ehMesmoUsuario(auth, usuarioId)) {
				return true;
			}
			Usuario alvo = buscarUsuario(usuarioId);
			return alvo != null && usuarioEhCliente(alvo);
		}
		if (isCliente(auth)) {
			return ehMesmoUsuario(auth, usuarioId);
		}
		return false;
	}

	public boolean podeCadastrarUsuario(Usuario novoUsuario) {
		return podeCadastrarUsuario(getAuthentication(), novoUsuario);
	}

	public boolean podeCadastrarUsuario(Authentication auth, Usuario novoUsuario) {
		if (novoUsuario == null) {
			return false;
		}
		boolean contemAdmin = usuarioEhAdmin(novoUsuario);

		if (isAdmin(auth)) {
			return true;
		}
		if (isGerente(auth)) {
			return !contemAdmin;
		}
		if (isVendedor(auth)) {
			return usuarioEhCliente(novoUsuario) && !contemAdmin && !usuarioEhGerente(novoUsuario) && !usuarioEhVendedor(novoUsuario);
		}
		return false;
	}

	public boolean podeAtualizarUsuario(Usuario atualizacao) {
		return podeAtualizarUsuario(getAuthentication(), atualizacao);
	}

	public boolean podeAtualizarUsuario(Authentication auth, Usuario atualizacao) {
		if (atualizacao == null || atualizacao.getId() == null) {
			return false;
		}
		Usuario existente = buscarUsuario(atualizacao.getId());
		if (existente == null) {
			return false;
		}

		if (isAdmin(auth)) {
			return true;
		}
		if (isGerente(auth)) {
			if (usuarioEhAdmin(existente)) {
				return false;
			}
			if (atualizacao.getPerfis() != null && usuarioEhAdmin(atualizacao)) {
				return false;
			}
			return true;
		}
		if (isVendedor(auth)) {
			if (usuarioEhCliente(existente)) {
				if (atualizacao.getPerfis() != null) {
					for (PerfilUsuario p : atualizacao.getPerfis()) {
						if (p != PerfilUsuario.CLIENTE && p != PerfilUsuario.ROLE_CLIENTE) {
							return false;
						}
					}
				}
				return true;
			}
			return false;
		}
		return false;
	}

	public boolean podeExcluirUsuario(Long usuarioId) {
		return podeExcluirUsuario(getAuthentication(), usuarioId);
	}

	public boolean podeExcluirUsuario(Authentication auth, Long usuarioId) {
		Usuario alvo = buscarUsuario(usuarioId);
		if (alvo == null) {
			return false;
		}
		if (isAdmin(auth)) {
			return true;
		}
		if (isGerente(auth)) {
			return !usuarioEhAdmin(alvo);
		}
		if (isVendedor(auth)) {
			return usuarioEhCliente(alvo);
		}
		return false;
	}

	/*
	 * Regras de Serviços e Mercadorias:
	 * - Administrador & Gerente: CRUD completo sobre serviços e mercadorias.
	 * - Vendedor: Ler informações sobre serviços e mercadorias.
	 * - Cliente: Não tem permissão.
	 */

	public boolean podeLerServicosEMercadorias() {
		return podeLerServicosEMercadorias(getAuthentication());
	}

	public boolean podeLerServicosEMercadorias(Authentication auth) {
		return isAdmin(auth) || isGerente(auth) || isVendedor(auth);
	}

	public boolean podeModificarServicosEMercadorias() {
		return podeModificarServicosEMercadorias(getAuthentication());
	}

	public boolean podeModificarServicosEMercadorias(Authentication auth) {
		return isAdmin(auth) || isGerente(auth);
	}

	/*
	 * Regras de Vendas:
	 * - Administrador & Gerente: CRUD completo sobre vendas.
	 * - Vendedor: Criar vendas feitas por si mesmo e ler suas informações.
	 * - Cliente: Ler informações de vendas das quais foi consumidor.
	 */

	public boolean podeLerVenda(Long vendaId) {
		return podeLerVenda(getAuthentication(), vendaId);
	}

	public boolean podeLerVenda(Authentication auth, Long vendaId) {
		if (isAdmin(auth) || isGerente(auth)) {
			return true;
		}
		Venda venda = buscarVenda(vendaId);
		if (venda == null) {
			return false;
		}
		Usuario aut = getUsuarioAutenticado(auth);
		if (aut == null || aut.getId() == null) {
			return false;
		}
		if (isVendedor(auth)) {
			return venda.getFuncionario() != null && aut.getId().equals(venda.getFuncionario().getId());
		}
		if (isCliente(auth)) {
			return venda.getCliente() != null && aut.getId().equals(venda.getCliente().getId());
		}
		return false;
	}

	public boolean podeCadastrarVenda(Venda venda) {
		return podeCadastrarVenda(getAuthentication(), venda);
	}

	public boolean podeCadastrarVenda(Authentication auth, Venda venda) {
		if (isAdmin(auth) || isGerente(auth)) {
			return true;
		}
		if (isVendedor(auth)) {
			Usuario aut = getUsuarioAutenticado(auth);
			if (venda.getFuncionario() == null) {
				venda.setFuncionario(aut);
				return true;
			}
			return aut != null && aut.getId().equals(venda.getFuncionario().getId());
		}
		return false;
	}

	public boolean podeModificarVenda(Long vendaId) {
		return podeModificarVenda(getAuthentication(), vendaId);
	}

	public boolean podeModificarVenda(Authentication auth, Long vendaId) {
		return isAdmin(auth) || isGerente(auth);
	}

	/*
	 * Sub-recursos de Usuário:
	 */

	public boolean podeLerSubRecursoUsuario(Long usuarioId) {
		return podeLerSubRecursoUsuario(getAuthentication(), usuarioId);
	}

	public boolean podeLerSubRecursoUsuario(Authentication auth, Long usuarioId) {
		return podeLerUsuario(auth, usuarioId);
	}

	public boolean podeModificarSubRecursoUsuario(Long usuarioId) {
		return podeModificarSubRecursoUsuario(getAuthentication(), usuarioId);
	}

	public boolean podeModificarSubRecursoUsuario(Authentication auth, Long usuarioId) {
		if (isAdmin(auth)) {
			return true;
		}
		Usuario alvo = buscarUsuario(usuarioId);
		if (alvo == null) {
			return false;
		}
		if (isGerente(auth)) {
			return !usuarioEhAdmin(alvo);
		}
		if (isVendedor(auth)) {
			return usuarioEhCliente(alvo);
		}
		return false;
	}

	public boolean podeModificarEmpresa() {
		return podeModificarEmpresa(getAuthentication());
	}

	public boolean podeModificarEmpresa(Authentication auth) {
		return isAdmin(auth);
	}

	public boolean podeLerEmpresa() {
		return podeLerEmpresa(getAuthentication());
	}

	public boolean podeLerEmpresa(Authentication auth) {
		return isAdmin(auth) || isGerente(auth);
	}

	private Usuario buscarUsuario(Long id) {
		if (id == null) return null;
		return usuarioRepositorio.findById(id).orElse(null);
	}

	private Venda buscarVenda(Long id) {
		if (id == null) return null;
		return vendaRepositorio.findById(id).orElse(null);
	}
}
