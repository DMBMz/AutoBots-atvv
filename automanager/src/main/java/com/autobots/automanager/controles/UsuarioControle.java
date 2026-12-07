package com.autobots.automanager.controles;

import java.util.ArrayList;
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
import com.autobots.automanager.entidades.CredencialUsuarioSenha;
import com.autobots.automanager.entidades.Empresa;
import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.entidades.Veiculo;
import com.autobots.automanager.entidades.Venda;
import com.autobots.automanager.modelos.AdicionadorLinkUsuario;
import com.autobots.automanager.modelos.EmpresaSelecionador;
import com.autobots.automanager.modelos.UsuarioAtualizador;
import com.autobots.automanager.modelos.UsuarioSelecionador;
import com.autobots.automanager.repositorios.EmpresaRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import com.autobots.automanager.repositorios.VeiculoRepositorio;
import com.autobots.automanager.repositorios.VendaRepositorio;
import com.autobots.automanager.seguranca.AutorizadorRegras;

@RestController
public class UsuarioControle {

	@Autowired
	private UsuarioRepositorio repositorio;

	@Autowired
	private EmpresaRepositorio empresaRepositorio;

	@Autowired
	private VeiculoRepositorio veiculoRepositorio;

	@Autowired
	private VendaRepositorio vendaRepositorio;

	@Autowired
	private UsuarioSelecionador selecionador;

	@Autowired
	private EmpresaSelecionador empresaSelecionador;

	@Autowired
	private UsuarioAtualizador atualizador;

	@Autowired
	private AdicionadorLinkUsuario adicionadorLink;

	@Autowired
	private AutorizadorRegras autorizadorRegras;

	@Autowired
	private BCryptPasswordEncoder encoder;

	private void codificarSenhas(Usuario usuario) {
		if (usuario != null && usuario.getCredenciais() != null) {
			for (Credencial c : usuario.getCredenciais()) {
				if (c.getCriacao() == null) {
					c.setCriacao(new java.util.Date());
				}
				if (c instanceof CredencialUsuarioSenha) {
					CredencialUsuarioSenha cus = (CredencialUsuarioSenha) c;
					if (cus.getSenha() != null && !cus.getSenha().startsWith("$2a$") && !cus.getSenha().startsWith("$2b$")) {
						cus.setSenha(encoder.encode(cus.getSenha()));
					}
				}
			}
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR', 'CLIENTE')")
	@GetMapping("/usuario/{id}")
	public ResponseEntity<Usuario> obterUsuario(@PathVariable long id) {
		if (!autorizadorRegras.podeLerUsuario(id)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		List<Usuario> usuarios = repositorio.findAll();
		Usuario usuario = selecionador.selecionar(usuarios, id);
		if (usuario == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			adicionadorLink.adicionarLink(usuario);
			return new ResponseEntity<>(usuario, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@GetMapping("/usuarios")
	public ResponseEntity<List<Usuario>> obterUsuarios() {
		List<Usuario> todos = repositorio.findAll();
		List<Usuario> permitidos = new ArrayList<>();

		for (Usuario u : todos) {
			if (autorizadorRegras.podeLerUsuario(u.getId())) {
				permitidos.add(u);
			}
		}

		if (permitidos.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			adicionadorLink.adicionarLink(permitidos);
			return new ResponseEntity<>(permitidos, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@PostMapping("/usuario/cadastro")
	public ResponseEntity<?> cadastrarUsuario(@RequestBody Usuario usuario) {
		if (!autorizadorRegras.podeCadastrarUsuario(usuario)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		HttpStatus status = HttpStatus.CONFLICT;
		if (usuario.getId() == null) {
			codificarSenhas(usuario);
			repositorio.save(usuario);
			status = HttpStatus.CREATED;
		}
		return new ResponseEntity<>(status);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@PostMapping("/usuario/cadastro/{empresaId}")
	public ResponseEntity<?> cadastrarUsuarioNaEmpresa(@PathVariable long empresaId, @RequestBody Usuario usuario) {
		if (!autorizadorRegras.podeCadastrarUsuario(usuario)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Empresa empresa = empresaSelecionador.selecionar(empresaRepositorio.findAll(), empresaId);
		if (empresa == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (usuario.getId() != null) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
		codificarSenhas(usuario);
		empresa.getUsuarios().add(usuario);
		empresaRepositorio.save(empresa);
		return new ResponseEntity<>(HttpStatus.CREATED);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@PutMapping("/usuario/atualizar")
	public ResponseEntity<?> atualizarUsuario(@RequestBody Usuario atualizacao) {
		if (atualizacao.getId() == null) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		if (!autorizadorRegras.podeAtualizarUsuario(atualizacao)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Usuario usuario = repositorio.findById(atualizacao.getId()).orElse(null);
		if (usuario != null) {
			codificarSenhas(atualizacao);
			atualizador.atualizar(usuario, atualizacao);
			repositorio.save(usuario);
			return new ResponseEntity<>(HttpStatus.OK);
		} else {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}

	private void desvincularERemoverUsuario(Usuario usuario) {
		Long id = usuario.getId();
		for (Empresa empresa : empresaRepositorio.findAll()) {
			if (empresa.getUsuarios().removeIf(u -> u.getId() != null && u.getId().equals(id))) {
				empresaRepositorio.save(empresa);
			}
		}
		for (Venda venda : vendaRepositorio.findAll()) {
			boolean alterado = false;
			if (venda.getCliente() != null && id.equals(venda.getCliente().getId())) {
				venda.setCliente(null);
				alterado = true;
			}
			if (venda.getFuncionario() != null && id.equals(venda.getFuncionario().getId())) {
				venda.setFuncionario(null);
				alterado = true;
			}
			if (alterado) {
				vendaRepositorio.save(venda);
			}
		}
		for (Veiculo veiculo : veiculoRepositorio.findAll()) {
			if (veiculo.getProprietario() != null && id.equals(veiculo.getProprietario().getId())) {
				veiculo.setProprietario(null);
				veiculoRepositorio.save(veiculo);
			}
		}
		usuario.getVeiculos().clear();
		usuario.getVendas().clear();
		usuario.getMercadorias().clear();
		repositorio.save(usuario);
		repositorio.delete(usuario);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@DeleteMapping("/usuario/excluir")
	public ResponseEntity<?> excluirUsuario(@RequestBody Usuario exclusao) {
		if (exclusao.getId() == null) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		if (!autorizadorRegras.podeExcluirUsuario(exclusao.getId())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Usuario usuario = repositorio.findById(exclusao.getId()).orElse(null);
		if (usuario != null) {
			desvincularERemoverUsuario(usuario);
			return new ResponseEntity<>(HttpStatus.OK);
		}
		return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@DeleteMapping("/usuario/excluir/{id}")
	public ResponseEntity<?> excluirUsuarioPorId(@PathVariable long id) {
		if (!autorizadorRegras.podeExcluirUsuario(id)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Usuario usuario = repositorio.findById(id).orElse(null);
		if (usuario != null) {
			desvincularERemoverUsuario(usuario);
			return new ResponseEntity<>(HttpStatus.OK);
		}
		return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
	}
}
