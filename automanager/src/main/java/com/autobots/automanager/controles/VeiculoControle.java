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

import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.entidades.Veiculo;
import com.autobots.automanager.entidades.Venda;
import com.autobots.automanager.modelos.AdicionadorLinkVeiculo;
import com.autobots.automanager.modelos.UsuarioSelecionador;
import com.autobots.automanager.modelos.VeiculoAtualizador;
import com.autobots.automanager.modelos.VeiculoSelecionador;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import com.autobots.automanager.repositorios.VeiculoRepositorio;
import com.autobots.automanager.repositorios.VendaRepositorio;
import com.autobots.automanager.seguranca.AutorizadorRegras;

@RestController
public class VeiculoControle {

	@Autowired
	private VeiculoRepositorio repositorio;

	@Autowired
	private UsuarioRepositorio usuarioRepositorio;

	@Autowired
	private VendaRepositorio vendaRepositorio;

	@Autowired
	private VeiculoSelecionador selecionador;

	@Autowired
	private UsuarioSelecionador usuarioSelecionador;

	@Autowired
	private VeiculoAtualizador atualizador;

	@Autowired
	private AdicionadorLinkVeiculo adicionadorLink;

	@Autowired
	private AutorizadorRegras autorizadorRegras;

	private Usuario obterDonoVeiculo(Long veiculoId) {
		if (veiculoId == null) return null;
		Veiculo veiculo = repositorio.findById(veiculoId).orElse(null);
		if (veiculo != null && veiculo.getProprietario() != null) {
			return veiculo.getProprietario();
		}
		for (Usuario u : usuarioRepositorio.findAll()) {
			for (Veiculo v : u.getVeiculos()) {
				if (v.getId() != null && v.getId().equals(veiculoId)) {
					return u;
				}
			}
		}
		return null;
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR', 'CLIENTE')")
	@GetMapping("/veiculo/{id}")
	public ResponseEntity<Veiculo> obterVeiculo(@PathVariable long id) {
		Usuario dono = obterDonoVeiculo(id);
		if (dono != null && !autorizadorRegras.podeLerSubRecursoUsuario(dono.getId())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		List<Veiculo> veiculos = repositorio.findAll();
		Veiculo veiculo = selecionador.selecionar(veiculos, id);
		if (veiculo == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			adicionadorLink.adicionarLink(veiculo);
			return new ResponseEntity<>(veiculo, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/veiculos")
	public ResponseEntity<List<Veiculo>> obterVeiculos() {
		List<Veiculo> veiculos = repositorio.findAll();
		if (veiculos.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			adicionadorLink.adicionarLink(veiculos);
			return new ResponseEntity<>(veiculos, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR', 'CLIENTE')")
	@GetMapping("/veiculos/usuario/{usuarioId}")
	public ResponseEntity<List<Veiculo>> obterVeiculosPorUsuario(@PathVariable long usuarioId) {
		if (!autorizadorRegras.podeLerSubRecursoUsuario(usuarioId)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Usuario usuario = usuarioSelecionador.selecionar(usuarioRepositorio.findAll(), usuarioId);
		if (usuario == null || usuario.getVeiculos().isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			List<Veiculo> veiculos = new ArrayList<>(usuario.getVeiculos());
			adicionadorLink.adicionarLink(veiculos);
			return new ResponseEntity<>(veiculos, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@PostMapping("/veiculo/cadastro")
	public ResponseEntity<?> cadastrarVeiculo(@RequestBody Veiculo veiculo) {
		HttpStatus status = HttpStatus.CONFLICT;
		if (veiculo.getId() == null) {
			repositorio.save(veiculo);
			status = HttpStatus.CREATED;
		}
		return new ResponseEntity<>(status);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@PostMapping("/veiculo/cadastro/{usuarioId}")
	public ResponseEntity<?> cadastrarVeiculoParaUsuario(@PathVariable long usuarioId, @RequestBody Veiculo veiculo) {
		if (!autorizadorRegras.podeModificarSubRecursoUsuario(usuarioId)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Usuario usuario = usuarioSelecionador.selecionar(usuarioRepositorio.findAll(), usuarioId);
		if (usuario == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (veiculo.getId() != null) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
		veiculo.setProprietario(usuario);
		usuario.getVeiculos().add(veiculo);
		usuarioRepositorio.save(usuario);
		return new ResponseEntity<>(HttpStatus.CREATED);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@PutMapping("/veiculo/atualizar")
	public ResponseEntity<?> atualizarVeiculo(@RequestBody Veiculo atualizacao) {
		HttpStatus status = HttpStatus.CONFLICT;
		if (atualizacao.getId() != null) {
			Usuario dono = obterDonoVeiculo(atualizacao.getId());
			if (dono != null && !autorizadorRegras.podeModificarSubRecursoUsuario(dono.getId())) {
				return new ResponseEntity<>(HttpStatus.FORBIDDEN);
			}
			Veiculo veiculo = repositorio.findById(atualizacao.getId()).orElse(null);
			if (veiculo != null) {
				atualizador.atualizar(veiculo, atualizacao);
				repositorio.save(veiculo);
				status = HttpStatus.OK;
			} else {
				status = HttpStatus.BAD_REQUEST;
			}
		} else {
			status = HttpStatus.BAD_REQUEST;
		}
		return new ResponseEntity<>(status);
	}

	private void desvincularERemoverVeiculo(Veiculo veiculo) {
		Long id = veiculo.getId();
		for (Usuario usuario : usuarioRepositorio.findAll()) {
			if (usuario.getVeiculos().removeIf(v -> v.getId() != null && v.getId().equals(id))) {
				usuarioRepositorio.save(usuario);
			}
		}
		for (Venda venda : vendaRepositorio.findAll()) {
			if (venda.getVeiculo() != null && id.equals(venda.getVeiculo().getId())) {
				venda.setVeiculo(null);
				vendaRepositorio.save(venda);
			}
		}
		veiculo.setProprietario(null);
		veiculo.getVendas().clear();
		repositorio.save(veiculo);
		repositorio.delete(veiculo);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@DeleteMapping("/veiculo/excluir")
	public ResponseEntity<?> excluirVeiculo(@RequestBody Veiculo exclusao) {
		HttpStatus status = HttpStatus.BAD_REQUEST;
		if (exclusao.getId() != null) {
			Usuario dono = obterDonoVeiculo(exclusao.getId());
			if (dono != null && !autorizadorRegras.podeModificarSubRecursoUsuario(dono.getId())) {
				return new ResponseEntity<>(HttpStatus.FORBIDDEN);
			}
			Veiculo veiculo = repositorio.findById(exclusao.getId()).orElse(null);
			if (veiculo != null) {
				desvincularERemoverVeiculo(veiculo);
				status = HttpStatus.OK;
			}
		}
		return new ResponseEntity<>(status);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@DeleteMapping("/veiculo/excluir/{id}")
	public ResponseEntity<?> excluirVeiculoPorId(@PathVariable long id) {
		HttpStatus status = HttpStatus.BAD_REQUEST;
		Usuario dono = obterDonoVeiculo(id);
		if (dono != null && !autorizadorRegras.podeModificarSubRecursoUsuario(dono.getId())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Veiculo veiculo = repositorio.findById(id).orElse(null);
		if (veiculo != null) {
			desvincularERemoverVeiculo(veiculo);
			status = HttpStatus.OK;
		}
		return new ResponseEntity<>(status);
	}
}
