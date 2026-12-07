package com.autobots.automanager.controles;

import java.util.ArrayList;
import java.util.Date;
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
import com.autobots.automanager.entidades.Mercadoria;
import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.entidades.Venda;
import com.autobots.automanager.modelos.AdicionadorLinkMercadoria;
import com.autobots.automanager.modelos.EmpresaSelecionador;
import com.autobots.automanager.modelos.MercadoriaAtualizador;
import com.autobots.automanager.modelos.MercadoriaSelecionador;
import com.autobots.automanager.modelos.UsuarioSelecionador;
import com.autobots.automanager.repositorios.EmpresaRepositorio;
import com.autobots.automanager.repositorios.MercadoriaRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import com.autobots.automanager.repositorios.VendaRepositorio;
import com.autobots.automanager.seguranca.AutorizadorRegras;

@RestController
public class MercadoriaControle {

	@Autowired
	private MercadoriaRepositorio repositorio;

	@Autowired
	private EmpresaRepositorio empresaRepositorio;

	@Autowired
	private UsuarioRepositorio usuarioRepositorio;

	@Autowired
	private VendaRepositorio vendaRepositorio;

	@Autowired
	private MercadoriaSelecionador selecionador;

	@Autowired
	private EmpresaSelecionador empresaSelecionador;

	@Autowired
	private UsuarioSelecionador usuarioSelecionador;

	@Autowired
	private MercadoriaAtualizador atualizador;

	@Autowired
	private AdicionadorLinkMercadoria adicionadorLink;

	@Autowired
	private AutorizadorRegras autorizadorRegras;

	private void preencherDatasPadrao(Mercadoria mercadoria) {
		Date agora = new Date();
		if (mercadoria.getCadastro() == null) {
			mercadoria.setCadastro(agora);
		}
		if (mercadoria.getFabricao() == null) {
			mercadoria.setFabricao(agora);
		}
		if (mercadoria.getValidade() == null) {
			mercadoria.setValidade(agora);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@GetMapping("/mercadoria/{id}")
	public ResponseEntity<Mercadoria> obterMercadoria(@PathVariable long id) {
		if (!autorizadorRegras.podeLerServicosEMercadorias()) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		List<Mercadoria> mercadorias = repositorio.findAll();
		Mercadoria mercadoria = selecionador.selecionar(mercadorias, id);
		if (mercadoria == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			adicionadorLink.adicionarLink(mercadoria);
			return new ResponseEntity<>(mercadoria, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@GetMapping("/mercadorias")
	public ResponseEntity<List<Mercadoria>> obterMercadorias() {
		if (!autorizadorRegras.podeLerServicosEMercadorias()) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		List<Mercadoria> mercadorias = repositorio.findAll();
		if (mercadorias.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			adicionadorLink.adicionarLink(mercadorias);
			return new ResponseEntity<>(mercadorias, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@GetMapping("/mercadorias/usuario/{usuarioId}")
	public ResponseEntity<List<Mercadoria>> obterMercadoriasPorUsuario(@PathVariable long usuarioId) {
		if (!autorizadorRegras.podeLerServicosEMercadorias()) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Usuario usuario = usuarioSelecionador.selecionar(usuarioRepositorio.findAll(), usuarioId);
		if (usuario == null || usuario.getMercadorias().isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			List<Mercadoria> mercadorias = new ArrayList<>(usuario.getMercadorias());
			adicionadorLink.adicionarLink(mercadorias);
			return new ResponseEntity<>(mercadorias, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@PostMapping("/mercadoria/cadastro")
	public ResponseEntity<?> cadastrarMercadoria(@RequestBody Mercadoria mercadoria) {
		if (!autorizadorRegras.podeModificarServicosEMercadorias()) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		HttpStatus status = HttpStatus.CONFLICT;
		if (mercadoria.getId() == null) {
			preencherDatasPadrao(mercadoria);
			repositorio.save(mercadoria);
			status = HttpStatus.CREATED;
		}
		return new ResponseEntity<>(status);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@PostMapping("/mercadoria/cadastro/empresa/{empresaId}")
	public ResponseEntity<?> cadastrarMercadoriaEmpresa(@PathVariable long empresaId,
			@RequestBody Mercadoria mercadoria) {
		if (!autorizadorRegras.podeModificarServicosEMercadorias()) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Empresa empresa = empresaSelecionador.selecionar(empresaRepositorio.findAll(), empresaId);
		if (empresa == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (mercadoria.getId() != null) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
		preencherDatasPadrao(mercadoria);
		empresa.getMercadorias().add(mercadoria);
		empresaRepositorio.save(empresa);
		return new ResponseEntity<>(HttpStatus.CREATED);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@PostMapping("/mercadoria/cadastro/usuario/{usuarioId}/empresa/{empresaId}")
	public ResponseEntity<?> cadastrarMercadoriaUsuarioEmpresa(@PathVariable long usuarioId,
			@PathVariable long empresaId, @RequestBody Mercadoria mercadoria) {
		if (!autorizadorRegras.podeModificarServicosEMercadorias()) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Empresa empresa = empresaSelecionador.selecionar(empresaRepositorio.findAll(), empresaId);
		Usuario usuario = usuarioSelecionador.selecionar(usuarioRepositorio.findAll(), usuarioId);
		if (empresa == null || usuario == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (mercadoria.getId() != null) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
		preencherDatasPadrao(mercadoria);
		usuario.getMercadorias().add(mercadoria);
		empresa.getMercadorias().add(mercadoria);
		usuarioRepositorio.save(usuario);
		empresaRepositorio.save(empresa);
		return new ResponseEntity<>(HttpStatus.CREATED);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@PutMapping("/mercadoria/atualizar")
	public ResponseEntity<?> atualizarMercadoria(@RequestBody Mercadoria atualizacao) {
		if (!autorizadorRegras.podeModificarServicosEMercadorias()) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		HttpStatus status = HttpStatus.CONFLICT;
		if (atualizacao.getId() != null) {
			Mercadoria mercadoria = repositorio.findById(atualizacao.getId()).orElse(null);
			if (mercadoria != null) {
				atualizador.atualizar(mercadoria, atualizacao);
				repositorio.save(mercadoria);
				status = HttpStatus.OK;
			} else {
				status = HttpStatus.BAD_REQUEST;
			}
		} else {
			status = HttpStatus.BAD_REQUEST;
		}
		return new ResponseEntity<>(status);
	}

	private void desvincularERemoverMercadoria(Mercadoria mercadoria) {
		Long id = mercadoria.getId();
		for (Empresa empresa : empresaRepositorio.findAll()) {
			if (empresa.getMercadorias().removeIf(m -> m.getId() != null && m.getId().equals(id))) {
				empresaRepositorio.save(empresa);
			}
		}
		for (Usuario usuario : usuarioRepositorio.findAll()) {
			if (usuario.getMercadorias().removeIf(m -> m.getId() != null && m.getId().equals(id))) {
				usuarioRepositorio.save(usuario);
			}
		}
		for (Venda venda : vendaRepositorio.findAll()) {
			if (venda.getMercadorias().removeIf(m -> m.getId() != null && m.getId().equals(id))) {
				vendaRepositorio.save(venda);
			}
		}
		repositorio.delete(mercadoria);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@DeleteMapping("/mercadoria/excluir")
	public ResponseEntity<?> excluirMercadoria(@RequestBody Mercadoria exclusao) {
		if (!autorizadorRegras.podeModificarServicosEMercadorias()) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		HttpStatus status = HttpStatus.BAD_REQUEST;
		if (exclusao.getId() != null) {
			Mercadoria mercadoria = repositorio.findById(exclusao.getId()).orElse(null);
			if (mercadoria != null) {
				desvincularERemoverMercadoria(mercadoria);
				status = HttpStatus.OK;
			}
		}
		return new ResponseEntity<>(status);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@DeleteMapping("/mercadoria/excluir/{id}")
	public ResponseEntity<?> excluirMercadoriaPorId(@PathVariable long id) {
		if (!autorizadorRegras.podeModificarServicosEMercadorias()) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		HttpStatus status = HttpStatus.BAD_REQUEST;
		Mercadoria mercadoria = repositorio.findById(id).orElse(null);
		if (mercadoria != null) {
			desvincularERemoverMercadoria(mercadoria);
			status = HttpStatus.OK;
		}
		return new ResponseEntity<>(status);
	}
}
