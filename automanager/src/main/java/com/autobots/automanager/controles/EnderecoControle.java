package com.autobots.automanager.controles;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.automanager.entidades.Empresa;
import com.autobots.automanager.entidades.Endereco;
import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.modelos.AdicionadorLinkEndereco;
import com.autobots.automanager.modelos.EnderecoAtualizador;
import com.autobots.automanager.modelos.EnderecoSelecionador;
import com.autobots.automanager.modelos.UsuarioSelecionador;
import com.autobots.automanager.repositorios.EmpresaRepositorio;
import com.autobots.automanager.repositorios.EnderecoRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import com.autobots.automanager.seguranca.AutorizadorRegras;

@RestController
public class EnderecoControle {

	@Autowired
	private EnderecoRepositorio repositorio;

	@Autowired
	private UsuarioRepositorio usuarioRepositorio;

	@Autowired
	private EmpresaRepositorio empresaRepositorio;

	@Autowired
	private EnderecoSelecionador selecionador;

	@Autowired
	private UsuarioSelecionador usuarioSelecionador;

	@Autowired
	private EnderecoAtualizador atualizador;

	@Autowired
	private AdicionadorLinkEndereco adicionadorLink;

	@Autowired
	private AutorizadorRegras autorizadorRegras;

	private Usuario obterDonoEndereco(Long enderecoId) {
		if (enderecoId == null) return null;
		for (Usuario u : usuarioRepositorio.findAll()) {
			if (u.getEndereco() != null && enderecoId.equals(u.getEndereco().getId())) {
				return u;
			}
		}
		return null;
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR', 'CLIENTE')")
	@GetMapping("/endereco/{id}")
	public ResponseEntity<Endereco> obterEndereco(@PathVariable long id) {
		Usuario dono = obterDonoEndereco(id);
		if (dono != null && !autorizadorRegras.podeLerSubRecursoUsuario(dono.getId())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		List<Endereco> enderecos = repositorio.findAll();
		Endereco endereco = selecionador.selecionar(enderecos, id);
		if (endereco == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			adicionadorLink.adicionarLink(endereco);
			return new ResponseEntity<>(endereco, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/enderecos")
	public ResponseEntity<List<Endereco>> obterEnderecos() {
		List<Endereco> enderecos = repositorio.findAll();
		if (enderecos.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			adicionadorLink.adicionarLink(enderecos);
			return new ResponseEntity<>(enderecos, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR', 'CLIENTE')")
	@GetMapping({ "/endereco/usuario/{usuarioId}", "/endereco/cliente/{usuarioId}" })
	public ResponseEntity<Endereco> obterEnderecoPorUsuario(@PathVariable long usuarioId) {
		if (!autorizadorRegras.podeLerSubRecursoUsuario(usuarioId)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Usuario usuario = usuarioSelecionador.selecionar(usuarioRepositorio.findAll(), usuarioId);
		if (usuario == null || usuario.getEndereco() == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			adicionadorLink.adicionarLink(usuario.getEndereco());
			return new ResponseEntity<>(usuario.getEndereco(), HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@PutMapping("/endereco/atualizar")
	public ResponseEntity<?> atualizarEndereco(@RequestBody Endereco atualizacao) {
		HttpStatus status = HttpStatus.CONFLICT;
		if (atualizacao.getId() != null) {
			Usuario dono = obterDonoEndereco(atualizacao.getId());
			if (dono != null && !autorizadorRegras.podeModificarSubRecursoUsuario(dono.getId())) {
				return new ResponseEntity<>(HttpStatus.FORBIDDEN);
			}
			Endereco endereco = repositorio.findById(atualizacao.getId()).orElse(null);
			if (endereco != null) {
				atualizador.atualizar(endereco, atualizacao);
				repositorio.save(endereco);
				status = HttpStatus.OK;
			} else {
				status = HttpStatus.BAD_REQUEST;
			}
		} else {
			status = HttpStatus.BAD_REQUEST;
		}
		return new ResponseEntity<>(status);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@PutMapping("/endereco/atualizar/{usuarioId}")
	public ResponseEntity<?> atualizarEnderecoUsuario(@PathVariable long usuarioId, @RequestBody Endereco atualizacao) {
		if (!autorizadorRegras.podeModificarSubRecursoUsuario(usuarioId)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Usuario usuario = usuarioSelecionador.selecionar(usuarioRepositorio.findAll(), usuarioId);
		if (usuario == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (usuario.getEndereco() == null) {
			usuario.setEndereco(atualizacao);
		} else {
			atualizador.atualizar(usuario.getEndereco(), atualizacao);
		}
		usuarioRepositorio.save(usuario);
		return new ResponseEntity<>(HttpStatus.OK);
	}

	private void desvincularERemoverEndereco(Endereco endereco) {
		Long id = endereco.getId();
		for (Usuario usuario : usuarioRepositorio.findAll()) {
			if (usuario.getEndereco() != null && id.equals(usuario.getEndereco().getId())) {
				usuario.setEndereco(null);
				usuarioRepositorio.save(usuario);
			}
		}
		for (Empresa empresa : empresaRepositorio.findAll()) {
			if (empresa.getEndereco() != null && id.equals(empresa.getEndereco().getId())) {
				empresa.setEndereco(null);
				empresaRepositorio.save(empresa);
			}
		}
		repositorio.delete(endereco);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@DeleteMapping("/endereco/excluir")
	public ResponseEntity<?> excluirEndereco(@RequestBody Endereco exclusao) {
		HttpStatus status = HttpStatus.BAD_REQUEST;
		if (exclusao.getId() != null) {
			Usuario dono = obterDonoEndereco(exclusao.getId());
			if (dono != null && !autorizadorRegras.podeModificarSubRecursoUsuario(dono.getId())) {
				return new ResponseEntity<>(HttpStatus.FORBIDDEN);
			}
			Endereco endereco = repositorio.findById(exclusao.getId()).orElse(null);
			if (endereco != null) {
				desvincularERemoverEndereco(endereco);
				status = HttpStatus.OK;
			}
		}
		return new ResponseEntity<>(status);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@DeleteMapping("/endereco/excluir/{id}")
	public ResponseEntity<?> excluirEnderecoPorId(@PathVariable long id) {
		HttpStatus status = HttpStatus.BAD_REQUEST;
		Usuario dono = obterDonoEndereco(id);
		if (dono != null && !autorizadorRegras.podeModificarSubRecursoUsuario(dono.getId())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Endereco endereco = repositorio.findById(id).orElse(null);
		if (endereco != null) {
			desvincularERemoverEndereco(endereco);
			status = HttpStatus.OK;
		}
		return new ResponseEntity<>(status);
	}
}
