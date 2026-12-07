package com.autobots.automanager.controles;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.automanager.entidades.Credencial;
import com.autobots.automanager.entidades.CredencialCodigoBarra;
import com.autobots.automanager.entidades.CredencialUsuarioSenha;
import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.modelos.AdicionadorLinkCredencial;
import com.autobots.automanager.modelos.CredencialAtualizador;
import com.autobots.automanager.modelos.CredencialSelecionador;
import com.autobots.automanager.modelos.UsuarioSelecionador;
import com.autobots.automanager.repositorios.CredencialRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import com.autobots.automanager.seguranca.AutorizadorRegras;

@RestController
public class CredencialControle {

	@Autowired
	private CredencialRepositorio repositorio;

	@Autowired
	private UsuarioRepositorio usuarioRepositorio;

	@Autowired
	private CredencialSelecionador selecionador;

	@Autowired
	private UsuarioSelecionador usuarioSelecionador;

	@Autowired
	private CredencialAtualizador atualizador;

	@Autowired
	private AdicionadorLinkCredencial adicionadorLink;

	@Autowired
	private AutorizadorRegras autorizadorRegras;

	@Autowired
	private BCryptPasswordEncoder encoder;

	private void preencherDatasPadrao(Credencial credencial) {
		Date agora = new Date();
		if (credencial.getCriacao() == null) {
			credencial.setCriacao(agora);
		}
		if (credencial.getUltimoAcesso() == null) {
			credencial.setUltimoAcesso(agora);
		}
	}

	private Usuario obterDonoCredencial(Long credencialId) {
		if (credencialId == null) return null;
		for (Usuario u : usuarioRepositorio.findAll()) {
			for (Credencial c : u.getCredenciais()) {
				if (c.getId() != null && c.getId().equals(credencialId)) {
					return u;
				}
			}
		}
		return null;
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR', 'CLIENTE')")
	@GetMapping("/credencial/{id}")
	public ResponseEntity<Credencial> obterCredencial(@PathVariable long id) {
		Usuario dono = obterDonoCredencial(id);
		if (dono != null && !autorizadorRegras.podeLerSubRecursoUsuario(dono.getId())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		List<Credencial> credenciais = repositorio.findAll();
		Credencial credencial = selecionador.selecionar(credenciais, id);
		if (credencial == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			adicionadorLink.adicionarLink(credencial);
			return new ResponseEntity<>(credencial, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/credenciais")
	public ResponseEntity<List<Credencial>> obterCredenciais() {
		List<Credencial> credenciais = repositorio.findAll();
		if (credenciais.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			adicionadorLink.adicionarLink(credenciais);
			return new ResponseEntity<>(credenciais, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR', 'CLIENTE')")
	@GetMapping("/credenciais/usuario/{usuarioId}")
	public ResponseEntity<List<Credencial>> obterCredenciaisPorUsuario(@PathVariable long usuarioId) {
		if (!autorizadorRegras.podeLerSubRecursoUsuario(usuarioId)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Usuario usuario = usuarioSelecionador.selecionar(usuarioRepositorio.findAll(), usuarioId);
		if (usuario == null || usuario.getCredenciais().isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			List<Credencial> credenciais = new ArrayList<>(usuario.getCredenciais());
			adicionadorLink.adicionarLink(credenciais);
			return new ResponseEntity<>(credenciais, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@PostMapping("/credencial/cadastro/{usuarioId}")
	public ResponseEntity<?> cadastrarCredencial(@PathVariable long usuarioId, @RequestBody Credencial credencial) {
		if (!autorizadorRegras.podeModificarSubRecursoUsuario(usuarioId)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Usuario usuario = usuarioSelecionador.selecionar(usuarioRepositorio.findAll(), usuarioId);
		if (usuario == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (credencial.getId() != null) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
		preencherDatasPadrao(credencial);
		if (credencial instanceof CredencialUsuarioSenha) {
			CredencialUsuarioSenha cus = (CredencialUsuarioSenha) credencial;
			if (cus.getSenha() != null && !cus.getSenha().startsWith("$2a$") && !cus.getSenha().startsWith("$2b$")) {
				cus.setSenha(encoder.encode(cus.getSenha()));
			}
		}
		usuario.getCredenciais().add(credencial);
		usuarioRepositorio.save(usuario);
		return new ResponseEntity<>(HttpStatus.CREATED);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@PostMapping("/credencial/cadastro/usuario-senha/{usuarioId}")
	public ResponseEntity<?> cadastrarCredencialUsuarioSenha(@PathVariable long usuarioId,
			@RequestBody CredencialUsuarioSenha credencial) {
		if (!autorizadorRegras.podeModificarSubRecursoUsuario(usuarioId)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Usuario usuario = usuarioSelecionador.selecionar(usuarioRepositorio.findAll(), usuarioId);
		if (usuario == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (credencial.getId() != null) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
		preencherDatasPadrao(credencial);
		if (credencial.getSenha() != null && !credencial.getSenha().startsWith("$2a$") && !credencial.getSenha().startsWith("$2b$")) {
			credencial.setSenha(encoder.encode(credencial.getSenha()));
		}
		usuario.getCredenciais().add(credencial);
		usuarioRepositorio.save(usuario);
		return new ResponseEntity<>(HttpStatus.CREATED);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@PostMapping("/credencial/cadastro/codigo-barra/{usuarioId}")
	public ResponseEntity<?> cadastrarCredencialCodigoBarra(@PathVariable long usuarioId,
			@RequestBody CredencialCodigoBarra credencial) {
		if (!autorizadorRegras.podeModificarSubRecursoUsuario(usuarioId)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Usuario usuario = usuarioSelecionador.selecionar(usuarioRepositorio.findAll(), usuarioId);
		if (usuario == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (credencial.getId() != null) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
		preencherDatasPadrao(credencial);
		usuario.getCredenciais().add(credencial);
		usuarioRepositorio.save(usuario);
		return new ResponseEntity<>(HttpStatus.CREATED);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@PutMapping("/credencial/atualizar")
	public ResponseEntity<?> atualizarCredencial(@RequestBody Credencial atualizacao) {
		HttpStatus status = HttpStatus.CONFLICT;
		if (atualizacao.getId() != null) {
			Usuario dono = obterDonoCredencial(atualizacao.getId());
			if (dono != null && !autorizadorRegras.podeModificarSubRecursoUsuario(dono.getId())) {
				return new ResponseEntity<>(HttpStatus.FORBIDDEN);
			}
			Credencial credencial = repositorio.findById(atualizacao.getId()).orElse(null);
			if (credencial != null) {
				atualizador.atualizar(credencial, atualizacao);
				repositorio.save(credencial);
				status = HttpStatus.OK;
			} else {
				status = HttpStatus.BAD_REQUEST;
			}
		} else {
			status = HttpStatus.BAD_REQUEST;
		}
		return new ResponseEntity<>(status);
	}

	private void desvincularERemoverCredencial(Credencial credencial) {
		Long id = credencial.getId();
		for (Usuario usuario : usuarioRepositorio.findAll()) {
			if (usuario.getCredenciais().removeIf(c -> c.getId() != null && c.getId().equals(id))) {
				usuarioRepositorio.save(usuario);
			}
		}
		repositorio.delete(credencial);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@DeleteMapping("/credencial/excluir")
	public ResponseEntity<?> excluirCredencial(@RequestBody Credencial exclusao) {
		HttpStatus status = HttpStatus.BAD_REQUEST;
		if (exclusao.getId() != null) {
			Usuario dono = obterDonoCredencial(exclusao.getId());
			if (dono != null && !autorizadorRegras.podeModificarSubRecursoUsuario(dono.getId())) {
				return new ResponseEntity<>(HttpStatus.FORBIDDEN);
			}
			Credencial credencial = repositorio.findById(exclusao.getId()).orElse(null);
			if (credencial != null) {
				desvincularERemoverCredencial(credencial);
				status = HttpStatus.OK;
			}
		}
		return new ResponseEntity<>(status);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@DeleteMapping("/credencial/excluir/{id}")
	public ResponseEntity<?> excluirCredencialPorId(@PathVariable long id) {
		HttpStatus status = HttpStatus.BAD_REQUEST;
		Usuario dono = obterDonoCredencial(id);
		if (dono != null && !autorizadorRegras.podeModificarSubRecursoUsuario(dono.getId())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Credencial credencial = repositorio.findById(id).orElse(null);
		if (credencial != null) {
			desvincularERemoverCredencial(credencial);
			status = HttpStatus.OK;
		}
		return new ResponseEntity<>(status);
	}
}
