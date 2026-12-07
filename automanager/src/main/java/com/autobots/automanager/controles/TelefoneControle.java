package com.autobots.automanager.controles;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.automanager.entidades.Empresa;
import com.autobots.automanager.entidades.Telefone;
import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.modelos.AdicionadorLinkTelefone;
import com.autobots.automanager.modelos.TelefoneAtualizador;
import com.autobots.automanager.modelos.TelefoneCadastrar;
import com.autobots.automanager.modelos.TelefoneRemovedor;
import com.autobots.automanager.modelos.TelefoneSelecionador;
import com.autobots.automanager.modelos.UsuarioSelecionador;
import com.autobots.automanager.repositorios.EmpresaRepositorio;
import com.autobots.automanager.repositorios.TelefoneRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import com.autobots.automanager.seguranca.AutorizadorRegras;

@RestController
public class TelefoneControle {

	@Autowired
	private TelefoneRepositorio repositorio;

	@Autowired
	private UsuarioRepositorio usuarioRepositorio;

	@Autowired
	private EmpresaRepositorio empresaRepositorio;

	@Autowired
	private TelefoneSelecionador selecionador;

	@Autowired
	private UsuarioSelecionador usuarioSelecionador;

	@Autowired
	private TelefoneCadastrar cadastrador;

	@Autowired
	private TelefoneRemovedor removedor;

	@Autowired
	private TelefoneAtualizador atualizador;

	@Autowired
	private AdicionadorLinkTelefone adicionadorLink;

	@Autowired
	private AutorizadorRegras autorizadorRegras;

	private Usuario obterDonoTelefone(Long telefoneId) {
		if (telefoneId == null) return null;
		for (Usuario u : usuarioRepositorio.findAll()) {
			for (Telefone t : u.getTelefones()) {
				if (t.getId() != null && t.getId().equals(telefoneId)) {
					return u;
				}
			}
		}
		return null;
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR', 'CLIENTE')")
	@GetMapping("/telefone/{id}")
	public ResponseEntity<Telefone> obterTelefone(@PathVariable long id) {
		Usuario dono = obterDonoTelefone(id);
		if (dono != null && !autorizadorRegras.podeLerSubRecursoUsuario(dono.getId())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		List<Telefone> telefones = repositorio.findAll();
		Telefone telefone = selecionador.selecionar(telefones, id);
		if (telefone == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			adicionadorLink.adicionarLink(telefone);
			return new ResponseEntity<>(telefone, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/telefones")
	public ResponseEntity<List<Telefone>> obterTelefones() {
		List<Telefone> telefones = repositorio.findAll();
		if (telefones.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			adicionadorLink.adicionarLink(telefones);
			return new ResponseEntity<>(telefones, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR', 'CLIENTE')")
	@GetMapping("/telefones/{usuarioId}")
	public ResponseEntity<List<Telefone>> obterTelefonesPorUsuario(@PathVariable long usuarioId) {
		if (!autorizadorRegras.podeLerSubRecursoUsuario(usuarioId)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Usuario usuario = usuarioSelecionador.selecionar(usuarioRepositorio.findAll(), usuarioId);
		if (usuario == null || usuario.getTelefones().isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			List<Telefone> telefones = new ArrayList<>(usuario.getTelefones());
			adicionadorLink.adicionarLink(telefones);
			return new ResponseEntity<>(telefones, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@PostMapping("/telefone/cadastro/{usuarioId}")
	public ResponseEntity<?> cadastrarTelefone(@PathVariable long usuarioId, @RequestBody List<Telefone> telefones) {
		if (!autorizadorRegras.podeModificarSubRecursoUsuario(usuarioId)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Usuario usuario = usuarioSelecionador.selecionar(usuarioRepositorio.findAll(), usuarioId);
		if (usuario == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		cadastrador.cadastro(usuario, telefones);
		usuarioRepositorio.save(usuario);
		return new ResponseEntity<>(HttpStatus.CREATED);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@PutMapping("/telefone/atualizar")
	public ResponseEntity<?> atualizarTelefone(@RequestBody Telefone atualizacao) {
		HttpStatus status = HttpStatus.CONFLICT;
		if (atualizacao.getId() != null) {
			Usuario dono = obterDonoTelefone(atualizacao.getId());
			if (dono != null && !autorizadorRegras.podeModificarSubRecursoUsuario(dono.getId())) {
				return new ResponseEntity<>(HttpStatus.FORBIDDEN);
			}
			Telefone telefone = repositorio.findById(atualizacao.getId()).orElse(null);
			if (telefone != null) {
				atualizador.atualizar(telefone, atualizacao);
				repositorio.save(telefone);
				status = HttpStatus.OK;
			} else {
				status = HttpStatus.BAD_REQUEST;
			}
		} else {
			status = HttpStatus.BAD_REQUEST;
		}
		return new ResponseEntity<>(status);
	}

	private void desvincularERemoverTelefone(Telefone telefone) {
		for (Usuario usuario : usuarioRepositorio.findAll()) {
			removedor.remover(usuario, telefone);
			usuarioRepositorio.save(usuario);
		}
		for (Empresa empresa : empresaRepositorio.findAll()) {
			removedor.remover(empresa, telefone);
			empresaRepositorio.save(empresa);
		}
		repositorio.delete(telefone);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@DeleteMapping("/telefone/excluir")
	public ResponseEntity<?> excluirTelefone(@RequestBody Telefone exclusao) {
		HttpStatus status = HttpStatus.BAD_REQUEST;
		if (exclusao.getId() != null) {
			Usuario dono = obterDonoTelefone(exclusao.getId());
			if (dono != null && !autorizadorRegras.podeModificarSubRecursoUsuario(dono.getId())) {
				return new ResponseEntity<>(HttpStatus.FORBIDDEN);
			}
			Telefone telefone = repositorio.findById(exclusao.getId()).orElse(null);
			if (telefone != null) {
				desvincularERemoverTelefone(telefone);
				status = HttpStatus.OK;
			}
		}
		return new ResponseEntity<>(status);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@DeleteMapping("/telefone/excluir/{id}")
	public ResponseEntity<?> excluirTelefonePorId(@PathVariable long id) {
		HttpStatus status = HttpStatus.BAD_REQUEST;
		Usuario dono = obterDonoTelefone(id);
		if (dono != null && !autorizadorRegras.podeModificarSubRecursoUsuario(dono.getId())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Telefone telefone = repositorio.findById(id).orElse(null);
		if (telefone != null) {
			desvincularERemoverTelefone(telefone);
			status = HttpStatus.OK;
		}
		return new ResponseEntity<>(status);
	}
}
