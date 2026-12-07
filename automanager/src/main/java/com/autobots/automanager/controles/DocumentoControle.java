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

import com.autobots.automanager.entidades.Documento;
import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.modelos.AdicionadorLinkDocumento;
import com.autobots.automanager.modelos.DocumentoAtualizador;
import com.autobots.automanager.modelos.DocumentoCadastrador;
import com.autobots.automanager.modelos.DocumentoRemovedor;
import com.autobots.automanager.modelos.DocumentoSelecionador;
import com.autobots.automanager.modelos.UsuarioSelecionador;
import com.autobots.automanager.repositorios.DocumentoRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import com.autobots.automanager.seguranca.AutorizadorRegras;

@RestController
public class DocumentoControle {

	@Autowired
	private DocumentoRepositorio repositorio;

	@Autowired
	private UsuarioRepositorio usuarioRepositorio;

	@Autowired
	private DocumentoSelecionador selecionador;

	@Autowired
	private UsuarioSelecionador usuarioSelecionador;

	@Autowired
	private DocumentoCadastrador cadastrador;

	@Autowired
	private DocumentoRemovedor removedor;

	@Autowired
	private DocumentoAtualizador atualizador;

	@Autowired
	private AdicionadorLinkDocumento adicionadorLink;

	@Autowired
	private AutorizadorRegras autorizadorRegras;

	private Usuario obterDonoDocumento(Long documentoId) {
		if (documentoId == null) return null;
		for (Usuario u : usuarioRepositorio.findAll()) {
			for (Documento d : u.getDocumentos()) {
				if (d.getId() != null && d.getId().equals(documentoId)) {
					return u;
				}
			}
		}
		return null;
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR', 'CLIENTE')")
	@GetMapping("/documento/{id}")
	public ResponseEntity<Documento> obterDocumento(@PathVariable long id) {
		Usuario dono = obterDonoDocumento(id);
		if (dono != null && !autorizadorRegras.podeLerSubRecursoUsuario(dono.getId())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		List<Documento> documentos = repositorio.findAll();
		Documento documento = selecionador.selecionar(documentos, id);
		if (documento == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			adicionadorLink.adicionarLink(documento);
			return new ResponseEntity<>(documento, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/documentos")
	public ResponseEntity<List<Documento>> obterDocumentos() {
		List<Documento> documentos = repositorio.findAll();
		if (documentos.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			adicionadorLink.adicionarLink(documentos);
			return new ResponseEntity<>(documentos, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR', 'CLIENTE')")
	@GetMapping("/documentos/{usuarioId}")
	public ResponseEntity<List<Documento>> obterDocumentosPorUsuario(@PathVariable long usuarioId) {
		if (!autorizadorRegras.podeLerSubRecursoUsuario(usuarioId)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Usuario usuario = usuarioSelecionador.selecionar(usuarioRepositorio.findAll(), usuarioId);
		if (usuario == null || usuario.getDocumentos().isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			List<Documento> documentos = new ArrayList<>(usuario.getDocumentos());
			adicionadorLink.adicionarLink(documentos);
			return new ResponseEntity<>(documentos, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@PostMapping("/documento/cadastro/{usuarioId}")
	public ResponseEntity<?> cadastrarDocumento(@PathVariable long usuarioId, @RequestBody List<Documento> documentos) {
		if (!autorizadorRegras.podeModificarSubRecursoUsuario(usuarioId)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Usuario usuario = usuarioSelecionador.selecionar(usuarioRepositorio.findAll(), usuarioId);
		if (usuario == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		cadastrador.cadastro(usuario, documentos);
		usuarioRepositorio.save(usuario);
		return new ResponseEntity<>(HttpStatus.CREATED);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@PutMapping("/documento/atualizar")
	public ResponseEntity<?> atualizarDocumento(@RequestBody Documento atualizacao) {
		HttpStatus status = HttpStatus.CONFLICT;
		if (atualizacao.getId() != null) {
			Usuario dono = obterDonoDocumento(atualizacao.getId());
			if (dono != null && !autorizadorRegras.podeModificarSubRecursoUsuario(dono.getId())) {
				return new ResponseEntity<>(HttpStatus.FORBIDDEN);
			}
			Documento documento = repositorio.findById(atualizacao.getId()).orElse(null);
			if (documento != null) {
				atualizador.atualizar(documento, atualizacao);
				repositorio.save(documento);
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
	@DeleteMapping("/documento/excluir")
	public ResponseEntity<?> excluirDocumento(@RequestBody Documento exclusao) {
		HttpStatus status = HttpStatus.BAD_REQUEST;
		if (exclusao.getId() != null) {
			Usuario dono = obterDonoDocumento(exclusao.getId());
			if (dono != null && !autorizadorRegras.podeModificarSubRecursoUsuario(dono.getId())) {
				return new ResponseEntity<>(HttpStatus.FORBIDDEN);
			}
			Documento documento = repositorio.findById(exclusao.getId()).orElse(null);
			if (documento != null) {
				List<Usuario> usuarios = usuarioRepositorio.findAll();
				for (Usuario usuario : usuarios) {
					removedor.remover(usuario, documento);
					usuarioRepositorio.save(usuario);
				}
				repositorio.delete(documento);
				status = HttpStatus.OK;
			}
		}
		return new ResponseEntity<>(status);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@DeleteMapping("/documento/excluir/{id}")
	public ResponseEntity<?> excluirDocumentoPorId(@PathVariable long id) {
		HttpStatus status = HttpStatus.BAD_REQUEST;
		Usuario dono = obterDonoDocumento(id);
		if (dono != null && !autorizadorRegras.podeModificarSubRecursoUsuario(dono.getId())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Documento documento = repositorio.findById(id).orElse(null);
		if (documento != null) {
			List<Usuario> usuarios = usuarioRepositorio.findAll();
			for (Usuario usuario : usuarios) {
				removedor.remover(usuario, documento);
				usuarioRepositorio.save(usuario);
			}
			repositorio.delete(documento);
			status = HttpStatus.OK;
		}
		return new ResponseEntity<>(status);
	}
}
